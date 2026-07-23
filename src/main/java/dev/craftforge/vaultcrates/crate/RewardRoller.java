package dev.craftforge.vaultcrates.crate;

import java.util.List;
import java.util.Random;

public final class RewardRoller {

    private static final Random RANDOM = new Random();

    private RewardRoller() {}

    public static CrateReward roll(final List<CrateReward> rewards, final double totalWeight) {
        double cursor = RANDOM.nextDouble() * totalWeight;
        for (final CrateReward reward : rewards) {
            cursor -= reward.getWeight();
            if (cursor <= 0.0) {
                return reward;
            }
        }
        return rewards.getLast();
    }
}
