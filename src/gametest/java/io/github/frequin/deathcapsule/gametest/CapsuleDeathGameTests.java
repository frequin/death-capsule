package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;

/** The Capsule's contents survive any death, intact; the inventory follows vanilla rules. */
public class CapsuleDeathGameTests {

	@GameTest
	public void aSwordInTheCapsuleSurvivesALavaDeath(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));
		player.getInventory().add(new ItemStack(Items.IRON_PICKAXE));

		ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().lava());

		helper.assertTrue(Capsule.get(respawned).get(0).is(Items.DIAMOND_SWORD), "the sword is no longer in the Capsule");
		helper.assertValueEqual(respawned.getInventory().countItem(Items.IRON_PICKAXE), 0, "pickaxes kept in the inventory");
		TestPlayers.remove(helper, respawned);
		helper.succeed();
	}

	@GameTest
	public void aSwordInTheCapsuleSurvivesFallingIntoTheVoid(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(2, new ItemStack(Items.DIAMOND_SWORD)));

		ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().fellOutOfWorld());

		helper.assertTrue(Capsule.get(respawned).get(2).is(Items.DIAMOND_SWORD), "the sword is no longer in the Capsule");
		TestPlayers.remove(helper, respawned);
		helper.succeed();
	}

	@GameTest
	public void aSwordInTheCapsuleSurvivesTheKillCommand(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));
		MinecraftServer server = helper.getLevel().getServer();

		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "kill " + player.getStringUUID());
		helper.assertTrue(player.isDeadOrDying(), "/kill did not kill the player");
		ServerPlayer respawned = TestPlayers.respawnAfterDeath(helper, player);

		helper.assertTrue(Capsule.get(respawned).get(0).is(Items.DIAMOND_SWORD), "the sword is no longer in the Capsule");
		TestPlayers.remove(helper, respawned);
		helper.succeed();
	}

	@GameTest
	public void aSwordInTheCapsuleSurvivesBeingKilledByAnotherPlayer(GameTestHelper helper) {
		ServerPlayer victim = TestPlayers.survivalPlayer(helper);
		ServerPlayer killer = TestPlayers.survivalPlayer(helper);
		Capsule.set(victim, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));

		ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, victim, victim.damageSources().playerAttack(killer));

		helper.assertTrue(Capsule.get(respawned).get(0).is(Items.DIAMOND_SWORD), "the sword is no longer in the Capsule");
		helper.assertTrue(Capsule.get(killer).isEmpty(0), "the killer got something in their Capsule");
		TestPlayers.remove(helper, respawned);
		TestPlayers.remove(helper, killer);
		helper.succeed();
	}

	@GameTest
	public void anItemCursedWithVanishingSurvivesInTheCapsule(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		ItemStack cursed = new ItemStack(Items.DIAMOND_CHESTPLATE);
		cursed.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.VANISHING_CURSE), 1);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, cursed));

		ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().lava());

		helper.assertTrue(ItemStack.matches(Capsule.get(respawned).get(0), cursed), "the cursed item did not survive intact");
		TestPlayers.remove(helper, respawned);
		helper.succeed();
	}

	@GameTest
	public void withKeepInventoryBothTheInventoryAndTheCapsuleAreKeptWithoutDuplicates(GameTestHelper helper) {
		GameRules rules = helper.getLevel().getGameRules();
		MinecraftServer server = helper.getLevel().getServer();
		boolean previous = rules.get(GameRules.KEEP_INVENTORY);
		rules.set(GameRules.KEEP_INVENTORY, true, server);
		try {
			ServerPlayer player = TestPlayers.survivalPlayer(helper);
			Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));
			player.getInventory().add(new ItemStack(Items.IRON_PICKAXE));

			ServerPlayer respawned = TestPlayers.dieAndRespawn(helper, player, player.damageSources().lava());

			helper.assertValueEqual(respawned.getInventory().countItem(Items.IRON_PICKAXE), 1, "pickaxes in the inventory");
			helper.assertValueEqual(respawned.getInventory().countItem(Items.DIAMOND_SWORD), 0, "swords in the inventory");
			helper.assertTrue(Capsule.get(respawned).get(0).is(Items.DIAMOND_SWORD), "the sword is no longer in the Capsule");
			for (int i = 1; i < 27; i++) {
				helper.assertTrue(Capsule.get(respawned).isEmpty(i), "unexpected item in Capsule slot " + i);
			}
			TestPlayers.remove(helper, respawned);
		} finally {
			rules.set(GameRules.KEEP_INVENTORY, previous, server);
		}
		helper.succeed();
	}
}
