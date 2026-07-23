package dev.craftforge.vaultcrates.key;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.crate.Crate;
import dev.craftforge.vaultcrates.item.ItemBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class KeyFactory {

    private final NamespacedKey crateIdKey;
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    public KeyFactory(final VaultCrates plugin) {
        this.crateIdKey = new NamespacedKey(plugin, "crate_id");
    }

    public ItemStack create(final Crate crate, final int amount) {
        final List<Component> lore = new ArrayList<>();
        for (final String rawLine : crate.getKeyLore()) {
            lore.add(MINI.deserialize(rawLine));
        }

        return new ItemBuilder(crate.getKeyMaterial())
                .name(MINI.deserialize(crate.getKeyDisplayName()))
                .lore(lore)
                .amount(amount)
                .glow()
                .pdcString(crateIdKey, crate.getId())
                .build();
    }

    public boolean isKey(final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(crateIdKey, PersistentDataType.STRING);
    }

    public Optional<String> crateIdOf(final ItemStack item) {
        if (!isKey(item)) return Optional.empty();
        return Optional.ofNullable(
                item.getItemMeta().getPersistentDataContainer().get(crateIdKey, PersistentDataType.STRING)
        );
    }

    public boolean consumeOne(final Player player, final Crate crate) {
        final var inventory = player.getInventory();
        final ItemStack inHand = inventory.getItemInMainHand();

        if (matchesCrate(inHand, crate.getId())) {
            if (inHand.getAmount() > 1) {
                inHand.setAmount(inHand.getAmount() - 1);
            } else {
                inventory.setItemInMainHand(null);
            }
            return true;
        }

        for (int i = 0; i < inventory.getSize(); i++) {
            final ItemStack slot = inventory.getItem(i);
            if (matchesCrate(slot, crate.getId())) {
                if (slot.getAmount() > 1) {
                    slot.setAmount(slot.getAmount() - 1);
                } else {
                    inventory.setItem(i, null);
                }
                return true;
            }
        }

        return false;
    }

    private boolean matchesCrate(final ItemStack item, final String crateId) {
        if (item == null || !item.hasItemMeta()) return false;
        final String stored = item.getItemMeta()
                .getPersistentDataContainer()
                .get(crateIdKey, PersistentDataType.STRING);
        return crateId.equals(stored);
    }
}
