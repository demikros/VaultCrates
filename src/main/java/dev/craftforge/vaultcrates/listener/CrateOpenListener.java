package dev.craftforge.vaultcrates.listener;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.crate.CrateManager;
import dev.craftforge.vaultcrates.crate.CrateReward;
import dev.craftforge.vaultcrates.gui.CrateAnimation;
import dev.craftforge.vaultcrates.key.KeyFactory;
import dev.craftforge.vaultcrates.util.Messages;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public final class CrateOpenListener implements Listener {

    private final VaultCrates plugin;
    private final CrateManager crateManager;
    private final KeyFactory keyFactory;
    private final Messages messages;

    public CrateOpenListener(
            final VaultCrates plugin,
            final CrateManager crateManager,
            final KeyFactory keyFactory) {
        this.plugin = plugin;
        this.crateManager = crateManager;
        this.keyFactory = keyFactory;
        this.messages = new Messages(plugin);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(final PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        final Player player = event.getPlayer();
        final ItemStack hand = player.getInventory().getItemInMainHand();

        if (!keyFactory.isKey(hand)) return;

        final Optional<String> crateIdOpt = keyFactory.crateIdOf(hand);
        if (crateIdOpt.isEmpty()) return;

        final Optional<Crate> crateOpt = crateManager.getCrate(crateIdOpt.get());
        if (crateOpt.isEmpty()) return;

        event.setCancelled(true);

        final Crate crate = crateOpt.get();

        if (!player.hasPermission("vaultcrates.open")) {
            messages.send(player, "no-permission");
            return;
        }

        if (!keyFactory.consumeOne(player, crate)) {
            messages.send(player, "no-key");
            return;
        }

        final CrateReward decidedReward = crate.roll();
        new CrateAnimation(plugin, player, crate, decidedReward, messages).start();
    }
}
