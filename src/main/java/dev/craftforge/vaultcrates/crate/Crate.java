package dev.craftforge.vaultcrates.crate;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;

import java.util.List;

public final class Crate {

    private final String id;
    private final Component displayName;
    private final String keyDisplayName;
    private final Material keyMaterial;
    private final List<String> keyLore;
    private final List<CrateReward> rewards;
    private final double totalWeight;

    public Crate(
            final String id,
            final Component displayName,
            final String keyDisplayName,
            final Material keyMaterial,
            final List<String> keyLore,
            final List<CrateReward> rewards) {
        this.id = id;
        this.displayName = displayName;
        this.keyDisplayName = keyDisplayName;
        this.keyMaterial = keyMaterial;
        this.keyLore = keyLore;
        this.rewards = rewards;
        this.totalWeight = rewards.stream().mapToDouble(CrateReward::getWeight).sum();
    }

    public CrateReward roll() {
        return RewardRoller.roll(rewards, totalWeight);
    }

    public double percentageOf(final CrateReward reward) {
        if (totalWeight <= 0) return 0.0;
        return (reward.getWeight() / totalWeight) * 100.0;
    }

    public String getId() {
        return id;
    }

    public Component getDisplayName() {
        return displayName;
    }

    public String getKeyDisplayName() {
        return keyDisplayName;
    }

    public Material getKeyMaterial() {
        return keyMaterial;
    }

    public List<String> getKeyLore() {
        return keyLore;
    }

    public List<CrateReward> getRewards() {
        return rewards;
    }

    public double getTotalWeight() {
        return totalWeight;
    }
}
