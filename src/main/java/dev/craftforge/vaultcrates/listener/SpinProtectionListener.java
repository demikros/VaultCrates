package dev.craftforge.vaultcrates.listener;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.gui.CrateHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public final class SpinProtectionListener implements Listener {

    private final VaultCrates plugin;

    public SpinProtectionListener(final VaultCrates plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onInventoryClick(final InventoryClickEvent event) {
        final Inventory top = event.getView().getTopInventory();
        if (top.getHolder() instanceof CrateHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClose(final InventoryCloseEvent event) {
        final Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof CrateHolder holder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;
        holder.ensureRewardGranted(plugin, player);
    }
}
