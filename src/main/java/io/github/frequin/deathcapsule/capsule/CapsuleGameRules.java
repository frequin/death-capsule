package io.github.frequin.deathcapsule.capsule;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

import io.github.frequin.deathcapsule.DeathCapsule;

/** The {@code death_capsule:slots_*} gamerules: Capacity for each difficulty, per world, between 0 and 27. */
public final class CapsuleGameRules {

	public static final GameRule<Integer> CAPACITY_PEACEFUL = capacityRule("slots_peaceful", 9);
	public static final GameRule<Integer> CAPACITY_EASY = capacityRule("slots_easy", 9);
	public static final GameRule<Integer> CAPACITY_NORMAL = capacityRule("slots_normal", 5);
	public static final GameRule<Integer> CAPACITY_HARD = capacityRule("slots_hard", 3);

	private CapsuleGameRules() {
	}

	private static GameRule<Integer> capacityRule(String name, int defaultCapacity) {
		return GameRuleBuilder.forInteger(defaultCapacity)
				.category(GameRuleCategory.PLAYER)
				.range(0, CapsuleRules.SIZE)
				.buildAndRegister(Identifier.fromNamespaceAndPath(DeathCapsule.MOD_ID, name));
	}

	/** Registers the gamerules; called once from the mod initializer. */
	public static void register() {
		// Loading the class registers the gamerules.
	}

	/** The gamerule holding the Capacity for {@code difficulty}. */
	public static GameRule<Integer> capacityRuleFor(Difficulty difficulty) {
		return switch (difficulty) {
			case PEACEFUL -> CAPACITY_PEACEFUL;
			case EASY -> CAPACITY_EASY;
			case NORMAL -> CAPACITY_NORMAL;
			case HARD -> CAPACITY_HARD;
		};
	}
}
