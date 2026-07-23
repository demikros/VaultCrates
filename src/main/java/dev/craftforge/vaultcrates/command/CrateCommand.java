package dev.craftforge.vaultcrates.command;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.crate.CrateManager;
import dev.craftforge.vaultcrates.crate.CrateReward;
import dev.craftforge.vaultcrates.key.KeyFactory;
import dev.craftforge.vaultcrates.util.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class CrateCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final VaultCrates plugin;
    private final CrateManager crateManager;
    private final KeyFactory keyFactory;
    private final Messages messages;

    public CrateCommand(final VaultCrates plugin, final CrateManager crateManager, final KeyFactory keyFactory) {
        this.plugin = plugin;
        this.crateManager = crateManager;
        this.keyFactory = keyFactory;
        this.messages = new Messages(plugin);
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "give" -> handleGive(sender, args);
            case "preview" -> handlePreview(sender, args);
            case "list" -> handleList(sender);
            case "reload" -> handleReload(sender);
            default -> {
                sendHelp(sender);
                yield true;
            }
        };
    }

    private boolean handleGive(final CommandSender sender, final String[] args) {
        if (!sender.hasPermission("vaultcrates.admin")) {
            messages.send(sender, "no-permission");
            return true;
        }

        if (args.length < 4) {
            messages.send(sender, "usage-give");
            return true;
        }

        final Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            messages.send(sender, "player-not-found",
                    Placeholder.unparsed("player", args[1]));
            return true;
        }

        final Optional<Crate> crateOpt = crateManager.getCrate(args[2]);
        if (crateOpt.isEmpty()) {
            messages.send(sender, "crate-not-found",
                    Placeholder.unparsed("crate", args[2]));
            return true;
        }

        final int amount;
        try {
            amount = Integer.parseInt(args[3]);
            if (amount <= 0) throw new NumberFormatException();
        } catch (final NumberFormatException e) {
            messages.send(sender, "invalid-amount");
            return true;
        }

        final Crate crate = crateOpt.get();
        final ItemStack key = keyFactory.create(crate, amount);
        final var overflow = target.getInventory().addItem(key);
        overflow.values().forEach(stack -> target.getWorld().dropItemNaturally(target.getLocation(), stack));

        messages.send(sender, "keys-given",
                Placeholder.unparsed("player", target.getName()),
                Placeholder.unparsed("crate", crate.getId()),
                Placeholder.unparsed("amount", String.valueOf(amount))
        );

        messages.send(target, "keys-received",
                Placeholder.unparsed("crate", crate.getId()),
                Placeholder.unparsed("amount", String.valueOf(amount))
        );

        return true;
    }

    private boolean handlePreview(final CommandSender sender, final String[] args) {
        if (args.length < 2) {
            messages.send(sender, "usage-preview");
            return true;
        }

        final Optional<Crate> crateOpt = crateManager.getCrate(args[1]);
        if (crateOpt.isEmpty()) {
            messages.send(sender, "crate-not-found",
                    Placeholder.unparsed("crate", args[1]));
            return true;
        }

        final Crate crate = crateOpt.get();

        if (!(sender instanceof Player player)) {
            printConsolePreview(sender, crate);
            return true;
        }

        openPreviewGui(player, crate);
        return true;
    }

    private void openPreviewGui(final Player player, final Crate crate) {
        final List<CrateReward> rewards = crate.getRewards();
        final int size = Math.min(54, ((rewards.size() / 9) + 1) * 9);
        final Inventory preview = Bukkit.createInventory(null, size, crate.getDisplayName());

        for (int i = 0; i < rewards.size() && i < size; i++) {
            final CrateReward reward = rewards.get(i);
            final double percent = crate.percentageOf(reward);
            final ItemStack display = reward.getDisplayItem().clone();
            final ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                final List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
                lore.add(Component.empty());
                lore.add(reward.getRarityLabel());
                lore.add(Component.text(String.format("Chance: %.2f%%", percent), NamedTextColor.GRAY));
                meta.lore(lore);
                display.setItemMeta(meta);
            }
            preview.setItem(i, display);
        }

        player.openInventory(preview);
    }

    private void printConsolePreview(final CommandSender sender, final Crate crate) {
        sender.sendMessage(Component.text("=== " + crate.getId() + " Rewards ===", NamedTextColor.GOLD));
        for (final CrateReward reward : crate.getRewards()) {
            final double percent = crate.percentageOf(reward);
            sender.sendMessage(Component.text(
                    String.format("  %s - %.2f%%", reward.getId(), percent),
                    NamedTextColor.YELLOW
            ));
        }
    }

    private boolean handleList(final CommandSender sender) {
        sender.sendMessage(Component.text("=== VaultCrates ===", NamedTextColor.GOLD));
        if (crateManager.all().isEmpty()) {
            sender.sendMessage(Component.text("No crates loaded.", NamedTextColor.RED));
            return true;
        }
        for (final Crate crate : crateManager.all()) {
            sender.sendMessage(Component.text("  - " + crate.getId() + " (", NamedTextColor.YELLOW)
                    .append(crate.getDisplayName())
                    .append(Component.text(") rewards: " + crate.getRewards().size(), NamedTextColor.YELLOW)));
        }
        return true;
    }

    private boolean handleReload(final CommandSender sender) {
        if (!sender.hasPermission("vaultcrates.admin")) {
            messages.send(sender, "no-permission");
            return true;
        }

        plugin.reloadConfig();
        crateManager.reload();
        messages.send(sender, "config-reloaded");
        return true;
    }

    private void sendHelp(final CommandSender sender) {
        sender.sendMessage(Component.text("=== VaultCrates ===", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/vc give <player> <crate> <amount>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/vc preview <crate>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/vc list", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/vc reload", NamedTextColor.YELLOW));
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (args.length == 1) {
            return filterMatching(List.of("give", "preview", "list", "reload"), args[0]);
        }

        if (args.length == 2) {
            return switch (args[0].toLowerCase()) {
                case "give" -> filterMatching(
                        Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()),
                        args[1]
                );
                case "preview" -> filterMatching(new ArrayList<>(crateManager.allIds()), args[1]);
                default -> List.of();
            };
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return filterMatching(new ArrayList<>(crateManager.allIds()), args[2]);
        }

        if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            return filterMatching(List.of("1", "5", "10", "64"), args[3]);
        }

        return List.of();
    }

    private List<String> filterMatching(final List<String> options, final String input) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(input.toLowerCase()))
                .collect(Collectors.toList());
    }
}
