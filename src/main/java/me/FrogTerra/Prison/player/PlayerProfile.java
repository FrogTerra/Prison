package me.FrogTerra.Prison.player;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
public final class PlayerProfile {

    private UUID playerId;
    private String playerName;
    private long firstJoined;
    private long lastPlayed;
    private long totalPlayTime;

    // Currency
    private BigDecimal coins;

    // Leveling
    private int level;
    private int prestige;
    private double experience;

    // Blocks
    private int rawBlocksBroken;
    private final Map<Material, Integer> blocksBrokenByType = new HashMap<>();

    public PlayerProfile(final UUID playerId, final String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.firstJoined = System.currentTimeMillis();
        this.lastPlayed = System.currentTimeMillis();
    }

    /**
     * Get block specific break count
     * @param material The material to get the break count for
     * @return The break count for the material
     */
    public int getBlocksBrokenByType(final Material material) {
        return blocksBrokenByType.getOrDefault(material, 0);
    }

    /**
     * Remove experience from the player, if experience removed goes negative calculate next level requirement.
     * @param amount The amount of experience to remove
     */
    public boolean removeExperience(final long amount) {
        this.experience -= amount;
        if (this.experience < 0) {
            this.level++;
            this.experience += getExperienceLevelRequirement(this.level);
            return true;
        }
        return false;
    }

    private double getExperienceLevelRequirement(int level) {
        final double multiplier = 1.3;
        return (double) (multiplier * Math.pow(level, 2));
    }

    /**
     * Update last played time
     */
    public void updateLastPlayed() {
        this.lastPlayed = System.currentTimeMillis();
    }

}
