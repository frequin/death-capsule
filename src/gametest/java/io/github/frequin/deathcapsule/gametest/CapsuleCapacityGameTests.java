package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleGameRules;

/**
 * Capacity follows the current difficulty and its {@code death_capsule:slots_*} gamerule.
 * Each difficulty has its own test environment: tests of one environment run in their own batch, so changing the
 * difficulty never leaks into other tests.
 */
public class CapsuleCapacityGameTests {

	@GameTest(environment = "death_capsule:peaceful")
	public void theCapacityIsNineInPeaceful(GameTestHelper helper) {
		assertCapacity(helper, 9);
	}

	@GameTest(environment = "death_capsule:easy")
	public void theCapacityIsNineInEasy(GameTestHelper helper) {
		assertCapacity(helper, 9);
	}

	@GameTest
	public void theCapacityIsFiveInNormal(GameTestHelper helper) {
		assertCapacity(helper, 5);
	}

	@GameTest(environment = "death_capsule:hard")
	public void theCapacityIsThreeInHard(GameTestHelper helper) {
		assertCapacity(helper, 3);
	}

	@GameTest(environment = "death_capsule:normal_rule_changes")
	public void theCapacityFollowsTheGameruleOfTheCurrentDifficulty(GameTestHelper helper) {
		withSlotsNormal(helper, 12, () -> assertCapacity(helper, 12));
	}

	@GameTest(environment = "death_capsule:normal_rule_changes")
	public void aGameruleAboveTheBoundIsBroughtBackTo27(GameTestHelper helper) {
		withSlotsNormal(helper, 40, () -> assertCapacity(helper, 27));
	}

	@GameTest(environment = "death_capsule:normal_rule_changes")
	public void aGameruleBelowTheBoundIsBroughtBackTo0(GameTestHelper helper) {
		withSlotsNormal(helper, -3, () -> assertCapacity(helper, 0));
	}

	/** Runs {@code test} with {@code death_capsule:slots_normal} at {@code value}, then puts the gamerule back. */
	private static void withSlotsNormal(GameTestHelper helper, int value, Runnable test) {
		GameRules rules = helper.getLevel().getGameRules();
		MinecraftServer server = helper.getLevel().getServer();
		int previous = rules.get(CapsuleGameRules.CAPACITY_NORMAL);
		rules.set(CapsuleGameRules.CAPACITY_NORMAL, value, server);
		try {
			test.run();
		} finally {
			rules.set(CapsuleGameRules.CAPACITY_NORMAL, previous, server);
		}
	}

	private static void assertCapacity(GameTestHelper helper, int expected) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		helper.assertValueEqual(Capsule.capacity(player), expected, "Capacity in " + helper.getLevel().getDifficulty());
		helper.succeed();
	}
}
