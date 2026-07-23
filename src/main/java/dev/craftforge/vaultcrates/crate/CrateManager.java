package dev.craftforge.vaultcrates.crate;

import dev.craftforge.vaultcrates.VaultCrates;
import dev.craftforge.vaultcrates.item.ItemBuilder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CrateManager {

    private final VaultCrates plugin;
    private final Map<String, Crate> registry = new LinkedHashMap<>();
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    public CrateManager(final VaultCrates plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        registry.clear();
        final ConfigurationSection cratesSection = plugin.getConfig().getConfigurationSection("crates");
        if (cratesSection == null) return;

        for (final String crateId : cratesSection.getKeys(false)) {
            final ConfigurationSection crateSection = cratesSection.getConfigurationSection(crateId);
            if (crateSection == null) continue;

            final String rawName = crateSection.getString("display-name", "<white>" + crateId);
            final String keyDisplayName = crateSection.getString("key-name", "<white>" + crateId + " Key");
            final String materialName = crateSection.getString("key-material", "TRIPWIRE_HOOK");
            final Material keyMaterial = Material.matchMaterial(materialName) != null
                    ? Material.matchMaterial(materialName)
                    : Material.TRIPWIRE_HOOK;

            final List<String> keyLore = crateSection.getStringList("key-lore");

            final List<CrateReward> rewards = loadRewards(crateSection.getConfigurationSection("rewards"));

            if (rewards.isEmpty()) {
                plugin.getLogger().warning("Crate '" + crateId + "' has no valid rewards, skipping.");
                continue;
            }

            registry.put(crateId, new Crate(
                    crateId,
                    MINI.deserialize(rawName),
                    keyDisplayName,
                    keyMaterial,
                    keyLore,
                    rewards
            ));
        }

        plugin.getLogger().info("Loaded " + registry.size() + " crate(s).");
    }

    private List<CrateReward> loadRewards(final ConfigurationSection section) {
        final List<CrateReward> rewards = new ArrayList<>();
        if (section == null) return rewards;

        for (final String rewardId : section.getKeys(false)) {
            final ConfigurationSection rs = section.getConfigurationSection(rewardId);
            if (rs == null) continue;

            final String matName = rs.getString("material", "STONE");
            final Material material = Material.matchMaterial(matName) != null
                    ? Material.matchMaterial(matName)
                    : Material.STONE;

            final int amount = rs.getInt("amount", 1);
            final String rawName = rs.getString("name", "<white>" + rewardId);
            final double weight = rs.getDouble("weight", 1.0);
            final String rarityRaw = rs.getString("rarity", "<white>Common");
            final List<String> commands = rs.getStringList("commands");
            final boolean broadcast = rs.getBoolean("broadcast", false);

            final ItemStack displayItem = new ItemBuilder(material)
                    .name(MINI.deserialize(rawName))
                    .amount(amount)
                    .build();

            rewards.add(new CrateReward(
                    rewardId,
                    displayItem,
                    weight,
                    MINI.deserialize(rarityRaw),
                    commands,
                    broadcast
            ));
        }

        return rewards;
    }

    public Optional<Crate> getCrate(final String id) {
        return Optional.ofNullable(registry.get(id));
    }

    public Collection<Crate> all() {
        return registry.values();
    }

    public Collection<String> allIds() {
        return registry.keySet();
    }
}
