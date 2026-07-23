package dev.craftforge.vaultcrates.gui;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.crate.CrateReward;
import dev.craftforge.vaultcrates.util.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public final class CrateAnimation {

    private static final int INVENTORY_SIZE = 27;
    private static final int[] SPIN_ROW_SLOTS = {10, 11, 12, 13, 14, 15, 16};
    private static final int CENTER_SLOT = 13;
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final VaultCrates plugin;
    private final Player player;
    private final Crate crate;
    private final CrateReward decidedReward;
    private final int spinDurationTicks;
    private final Messages messages;

    public CrateAnimation(
            final VaultCrates plugin,
            final Player player,
            final Crate crate,
            final CrateReward decidedReward,
            final Messages messages) {
        this.plugin = plugin;
        this.player = player;
        this.crate = crate;
        this.decidedReward = decidedReward;
        this.spinDurationTicks = plugin.getConfig().getInt("spin-duration-ticks", 100);
        this.messages = messages;
    }

    public void start() {
        final CrateHolder holder = new CrateHolder(crate, decidedReward);
        final Inventory inv = Bukkit.createInventory(holder, INVENTORY_SIZE, crate.getDisplayName());
        holder.setInventory(inv);

        fillBorders(inv);

        final List<CrateReward> rewards = crate.getRewards();
        final long[] tick = {0};
        final int[] rewardIndex = {0};

        final BukkitTask[] taskRef = new BukkitTask[1];
        taskRef[0] = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                taskRef[0].cancel();
                holder.ensureRewardGranted(plugin, player);
                return;
            }

            final Inventory currentInv = player.getOpenInventory().getTopInventory();
            if (!(currentInv.getHolder() instanceof CrateHolder)) {
                taskRef[0].cancel();
                holder.ensureRewardGranted(plugin, player);
                return;
            }

            final long elapsed = tick[0]++;
            final long remaining = spinDurationTicks - elapsed;
            final boolean isFinishing = remaining <= 0;

            if (isFinishing) {
                taskRef[0].cancel();
                landOnReward(inv, holder);
                return;
            }

            final int delay = computeTickDelay(elapsed, spinDurationTicks);
            if (elapsed % Math.max(1, delay) == 0) {
                scrollRewards(inv, rewards, rewardIndex);
                playTickSound(remaining);
            }

        }, 0L, 1L);

        player.openInventory(inv);
    }

    private void scrollRewards(final Inventory inv, final List<CrateReward> rewards, final int[] index) {
        for (int i = 0; i < SPIN_ROW_SLOTS.length; i++) {
            final int rewardIdx = (index[0] + i) % rewards.size();
            final CrateReward reward = rewards.get(rewardIdx);
            final ItemStack display = reward.getDisplayItem().clone();
            final ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                final List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
                lore.add(Component.empty());
                lore.add(reward.getRarityLabel());
                meta.lore(lore);
                display.setItemMeta(meta);
            }
            inv.setItem(SPIN_ROW_SLOTS[i], display);
        }
        index[0]++;
    }

    private void landOnReward(final Inventory inv, final CrateHolder holder) {
        final ItemStack winDisplay = decidedReward.getDisplayItem().clone();
        final ItemMeta meta = winDisplay.getItemMeta();
        if (meta != null) {
            final List<Component> lore = new ArrayList<>();
            lore.add(decidedReward.getRarityLabel());
            lore.add(Component.empty());
            lore.add(Component.text("YOU WIN!", NamedTextColor.GOLD));
            meta.lore(lore);
            winDisplay.setItemMeta(meta);
        }

        for (final int slot : SPIN_ROW_SLOTS) {
            inv.setItem(slot, createGlass(Material.GRAY_STAINED_GLASS_PANE, Component.empty()));
        }
        inv.setItem(CENTER_SLOT, winDisplay);

        holder.ensureRewardGranted(plugin, player);

        messages.sendWinMessage(player, decidedReward, crate);

        if (decidedReward.isBroadcast()) {
            messages.broadcastWin(player, decidedReward, crate);
        }

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                final Inventory currentInv = player.getOpenInventory().getTopInventory();
                if (currentInv.getHolder() instanceof CrateHolder) {
                    player.closeInventory();
                }
            }
        }, 60L);
    }

    private void playTickSound(final long remaining) {
        final float pitch = remaining > spinDurationTicks / 2L ? 0.8f : 1.2f + (float)(spinDurationTicks - remaining) / spinDurationTicks;
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.5f, Math.min(pitch, 2.0f));
    }

    private int computeTickDelay(final long elapsed, final int total) {
        final double progress = (double) elapsed / total;
        if (progress < 0.5) return 1;
        if (progress < 0.7) return 2;
        if (progress < 0.85) return 3;
        return 5;
    }

    private void fillBorders(final Inventory inv) {
        final ItemStack pane = createGlass(Material.BLACK_STAINED_GLASS_PANE, Component.empty());
        final ItemStack highlightPane = createGlass(Material.YELLOW_STAINED_GLASS_PANE, Component.empty());

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            inv.setItem(i, pane);
        }

        for (final int slot : SPIN_ROW_SLOTS) {
            inv.setItem(slot, null);
        }

        inv.setItem(4, createTitle());

        inv.setItem(9, highlightPane);
        inv.setItem(17, highlightPane);
    }

    private ItemStack createGlass(final Material material, final Component name) {
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTitle() {
        final ItemStack item = new ItemStack(Material.NETHER_STAR);
        final ItemMeta meta = item.getItemMeta();
        meta.displayName(crate.getDisplayName());
        meta.lore(List.of(Component.text("Good luck!", NamedTextColor.GRAY)));
        item.setItemMeta(meta);
        return item;
    }
}
