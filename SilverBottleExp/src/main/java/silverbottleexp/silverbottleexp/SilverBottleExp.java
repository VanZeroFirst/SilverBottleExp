package silverbottleexp.silverbottleexp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class SilverBottleExp extends JavaPlugin implements Listener {

    private NamespacedKey expKey;

    @Override
    public void onEnable() {
        expKey = new NamespacedKey(this, "stored_exp");
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SilverBottleExp enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SilverBottleExp disabled.");
    }

    // Utility to get total EXP of player
    private int getTotalExp(Player player) {
        int level = player.getLevel();
        float progress = player.getExp();

        int expForLevel = getExpAtLevel(level);
        int total = expForLevel + Math.round(progress * getExpToNext(level));
        return total;
    }

    private int getExpAtLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    private int getExpToNext(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }

    private void setTotalExp(Player player, int exp) {
        player.setExp(0);
        player.setLevel(0);
        player.giveExp(exp);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (command.getName().equalsIgnoreCase("bottlelevel")) {
            int totalExp = getTotalExp(player);
            if (totalExp <= 0) {
                player.sendMessage(ChatColor.RED + "У тебя нет опыта!");
                return true;
            }

            ItemStack bottle = new ItemStack(Material.EXPERIENCE_BOTTLE);
            ItemMeta meta = bottle.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "Бутылка опыта: " + totalExp);

            PersistentDataContainer data = meta.getPersistentDataContainer();
            data.set(expKey, PersistentDataType.INTEGER, totalExp);

            bottle.setItemMeta(meta);

            player.getInventory().addItem(bottle);
            setTotalExp(player, 0);
            player.sendMessage(ChatColor.YELLOW + "Опыт перенесён в бутылку!");
            return true;
        }
        return false;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getItem() == null) return;
        ItemStack item = event.getItem();

        if (item.getType() == Material.EXPERIENCE_BOTTLE && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            PersistentDataContainer data = meta.getPersistentDataContainer();

            if (data.has(expKey, PersistentDataType.INTEGER)) {
                int storedExp = data.get(expKey, PersistentDataType.INTEGER);
                Player player = event.getPlayer();
                int currentExp = getTotalExp(player);

                setTotalExp(player, currentExp + storedExp);
                player.sendMessage(ChatColor.GREEN + "Ты получил " + storedExp + " опыта!");

                item.setAmount(item.getAmount() - 1);
            }
        }
    }
}