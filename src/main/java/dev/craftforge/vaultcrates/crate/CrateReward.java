package dev.craftforge.vaultcrates.crate;

import dev.craftforge.vaultcrates.VaultCrates;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class CrateReward {

    private final String id;
    private final ItemStack displayItem;
    private final double weight;
    private final Component rarityLabel;
    private final List<String> commands;
    private final boolean broadcast;

    public CrateReward(
            final String id,
            final ItemStack displayItem,
            final double weight,
            final Component rarityLabel,
            final List<String> commands,
            final boolean broadcast) {
        this.id = id;
        this.displayItem = displayItem;
        this.weight = weight;
        this.rarityLabel = rarityLabel;
        this.commands = commands;
        this.broadcast = broadcast;
    }

    public void give(final VaultCrates plugin, final Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            final ItemStack reward = displayItem.clone();
            final var overflow = player.getInventory().addItem(reward);
            overflow.values().forEach(stack -> player.getWorld().dropItemNaturally(player.getLocation(), stack));

            for (final String raw : commands) {
                final String resolved = raw.replace("<player>", player.getName());
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), resolved);
            }
        });
    }

    public String getId() {
        return id;
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    public double getWeight() {
        return weight;
    }

    public Component getRarityLabel() {
        return rarityLabel;
    }

    public List<String> getCommands() {
        return commands;
    }

    public boolean isBroadcast() {
        return broadcast;
    }
}
