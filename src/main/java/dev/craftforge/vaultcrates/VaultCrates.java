package dev.craftforge.vaultcrates;

import dev.craftforge.vaultcrates.command.CrateCommand;
import dev.craftforge.vaultcrates.crate.CrateManager;
import dev.craftforge.vaultcrates.gui.CrateHolder;
import dev.craftforge.vaultcrates.key.KeyFactory;
import dev.craftforge.vaultcrates.listener.CrateOpenListener;
import dev.craftforge.vaultcrates.listener.SpinProtectionListener;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public final class VaultCrates extends JavaPlugin {

    private CrateManager crateManager;
    private KeyFactory keyFactory;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        crateManager = new CrateManager(this);
        crateManager.reload();

        keyFactory = new KeyFactory(this);

        getServer().getPluginManager().registerEvents(new CrateOpenListener(this, crateManager, keyFactory), this);
        getServer().getPluginManager().registerEvents(new SpinProtectionListener(this), this);

        final CrateCommand crateCommand = new CrateCommand(this, crateManager, keyFactory);
        final var command = getCommand("vaultcrates");
        if (command != null) {
            command.setExecutor(crateCommand);
            command.setTabCompleter(crateCommand);
        }
    }

    @Override
    public void onDisable() {
        for (final Player player : Bukkit.getOnlinePlayers()) {
            final Inventory open = player.getOpenInventory().getTopInventory();
            if (open.getHolder() instanceof CrateHolder holder) {
                holder.ensureRewardGranted(this, player);
                player.closeInventory();
            }
        }
    }

    public CrateManager getCrateManager() {
        return crateManager;
    }

    public KeyFactory getKeyFactory() {
        return keyFactory;
    }
}
