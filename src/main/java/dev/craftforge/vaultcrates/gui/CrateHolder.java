package dev.craftforge.vaultcrates.gui;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.crate.CrateReward;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.concurrent.atomic.AtomicBoolean;

public final class CrateHolder implements InventoryHolder {

    private final Crate crate;
    private final CrateReward decidedReward;
    private final AtomicBoolean rewardGranted = new AtomicBoolean(false);
    private Inventory inventory;

    public CrateHolder(final Crate crate, final CrateReward decidedReward) {
        this.crate = crate;
        this.decidedReward = decidedReward;
    }

    public void ensureRewardGranted(final VaultCrates plugin, final Player player) {
        if (rewardGranted.compareAndSet(false, true)) {
            decidedReward.give(plugin, player);
        }
    }

    public boolean hasGrantedReward() {
        return rewardGranted.get();
    }

    public Crate getCrate() {
        return crate;
    }

    public CrateReward getDecidedReward() {
        return decidedReward;
    }

    public void setInventory(final Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
