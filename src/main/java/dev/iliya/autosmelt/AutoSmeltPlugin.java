package dev.iliya.autosmelt;

import java.util.Locale;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class AutoSmeltPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        validateConfig();
        getLogger().info("AutoSmelt enabled.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!getConfig().getBoolean("enabled", true)) {
            return;
        }

        if (getConfig().getStringList("disabled-worlds").contains(event.getBlock().getWorld().getName())) {
            return;
        }

        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        String bypassPermission = getConfig().getString("bypass-permission", "autosmelt.bypass");
        if (bypassPermission != null && !bypassPermission.isBlank() && player.hasPermission(bypassPermission)) {
            return;
        }

        String resultName = getConfig().getString("smelt." + event.getBlock().getType().name());
        if (resultName == null) {
            return;
        }

        Material result = Material.matchMaterial(resultName);
        if (result == null || !result.isItem()) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();

        // A tool that is not strong enough for the block (for example a bare hand on iron ore)
        // should not give the smelted drop.
        if (!event.getBlock().isPreferredTool(tool)) {
            return;
        }

        // Silk Touch should keep dropping the block itself.
        if (tool.containsEnchantment(Enchantment.SILK_TOUCH)) {
            return;
        }

        event.setDropItems(false);
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), new ItemStack(result));

        if (getConfig().getBoolean("notify-player", true)) {
            String itemName = result.name().toLowerCase(Locale.ROOT).replace('_', ' ');
            player.sendActionBar(Component.text("Smelted " + itemName, NamedTextColor.GOLD));
        }
    }

    private void validateConfig() {
        ConfigurationSection section = getConfig().getConfigurationSection("smelt");
        if (section == null) {
            getLogger().warning("No 'smelt' section found in config.yml.");
            return;
        }

        for (String blockName : section.getKeys(false)) {
            String resultName = section.getString(blockName);

            if (Material.matchMaterial(blockName) == null) {
                getLogger().warning("Unknown block in config.yml: " + blockName);
                continue;
            }

            Material result = resultName == null ? null : Material.matchMaterial(resultName);
            if (result == null || !result.isItem()) {
                getLogger().warning("Unknown item for " + blockName + " in config.yml: " + resultName);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            validateConfig();
            sender.sendMessage(Component.text("AutoSmelt configuration reloaded.", NamedTextColor.GREEN));
            return true;
        }

        sender.sendMessage(Component.text("Usage: /" + label + " reload", NamedTextColor.YELLOW));
        return true;
    }
}
