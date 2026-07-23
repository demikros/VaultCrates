package dev.craftforge.vaultcrates.util;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.crate.CrateReward;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class Messages {

    private final VaultCrates plugin;
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    public Messages(final VaultCrates plugin) {
        this.plugin = plugin;
    }

    public void send(final CommandSender sender, final String key, final TagResolver... resolvers) {
        final String raw = plugin.getConfig().getString("messages." + key, "<red>Missing message: " + key);
        sender.sendMessage(MINI.deserialize(raw, resolvers));
    }

    public void sendWinMessage(final Player player, final CrateReward reward, final Crate crate) {
        final String raw = plugin.getConfig().getString("messages.reward-won", "<green>You won: <reward>!");
        final Component rewardName = reward.getDisplayItem().getItemMeta() != null
                && reward.getDisplayItem().getItemMeta().displayName() != null
                ? reward.getDisplayItem().getItemMeta().displayName()
                : Component.text(reward.getId());

        player.sendMessage(MINI.deserialize(raw,
                Placeholder.component("reward", rewardName),
                Placeholder.component("crate", crate.getDisplayName())
        ));
    }

    public void broadcastWin(final Player player, final CrateReward reward, final Crate crate) {
        final String raw = plugin.getConfig().getString("messages.broadcast-win",
                "<yellow><player></yellow> won <reward> from <crate>!");
        final Component rewardName = reward.getDisplayItem().getItemMeta() != null
                && reward.getDisplayItem().getItemMeta().displayName() != null
                ? reward.getDisplayItem().getItemMeta().displayName()
                : Component.text(reward.getId());

        final Component message = MINI.deserialize(raw,
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("reward", rewardName),
                Placeholder.component("crate", crate.getDisplayName())
        );

        Bukkit.broadcast(message);
    }

    public Component parse(final String key, final TagResolver... resolvers) {
        final String raw = plugin.getConfig().getString("messages." + key, "<red>Missing: " + key);
        return MINI.deserialize(raw, resolvers);
    }
}
