package io.github.frequin.deathcapsule.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleCommand;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;
import io.github.frequin.deathcapsule.capsule.CapsuleMenu;

/** /capsule by game mode: works in creative, refused in spectator; the contents are kept either way. */
public class CapsuleGameModeGameTests {

	@GameTest
	public void inCreativeCapsuleOpensTheMenuWithTheSurvivalContents(GameTestHelper helper) throws CommandSyntaxException {
		ServerPlayer player = TestPlayers.playerInMode(helper, GameType.SURVIVAL);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));
		player.setGameMode(GameType.CREATIVE);

		int result = run(helper, player.createCommandSourceStack());

		helper.assertValueEqual(result, 1, "/capsule result in creative");
		helper.assertTrue(player.containerMenu instanceof CapsuleMenu, "/capsule did not open the Capsule menu in creative");
		helper.assertTrue(player.containerMenu.getSlot(0).getItem().is(Items.DIAMOND_SWORD), "the menu does not show the survival contents");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void inSpectatorCapsuleIsRefusedAndTheContentsAreBackInSurvival(GameTestHelper helper) throws CommandSyntaxException {
		ServerPlayer player = TestPlayers.playerInMode(helper, GameType.SURVIVAL);
		Capsule.set(player, CapsuleContents.EMPTY.with(4, new ItemStack(Items.DIAMOND_SWORD)));
		player.setGameMode(GameType.SPECTATOR);
		CapturedMessages messages = new CapturedMessages();

		int result = run(helper, player.createCommandSourceStack().withSource(messages));

		helper.assertValueEqual(result, 0, "/capsule result in spectator");
		helper.assertFalse(player.containerMenu instanceof CapsuleMenu, "/capsule opened the Capsule menu in spectator");
		helper.assertTrue(messages.contains(CapsuleCommand.SPECTATOR_KEY), "no spectator refusal message");

		player.setGameMode(GameType.SURVIVAL);

		helper.assertTrue(Capsule.get(player).get(4).is(Items.DIAMOND_SWORD), "the contents changed while in spectator");
		helper.assertValueEqual(run(helper, player.createCommandSourceStack()), 1, "/capsule result back in survival");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	/** The game-test server is never hardcore: the world flag is handed to the command directly. */
	@GameTest
	public void inAHardcoreWorldCapsuleSaysTheCapsuleIsInactive(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.playerInMode(helper, GameType.SURVIVAL);
		CapturedMessages messages = new CapturedMessages();

		int result = CapsuleCommand.open(player.createCommandSourceStack().withSource(messages), true);

		helper.assertValueEqual(result, 0, "/capsule result in hardcore");
		helper.assertFalse(player.containerMenu instanceof CapsuleMenu, "/capsule opened the Capsule menu in hardcore");
		helper.assertTrue(messages.contains(CapsuleCommand.HARDCORE_KEY), "no hardcore refusal message");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void inAHardcoreWorldASpectatorIsToldTheCapsuleIsInactive(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.playerInMode(helper, GameType.SPECTATOR);
		CapturedMessages messages = new CapturedMessages();

		CapsuleCommand.open(player.createCommandSourceStack().withSource(messages), true);

		helper.assertTrue(messages.contains(CapsuleCommand.HARDCORE_KEY), "no hardcore refusal message");
		helper.assertFalse(messages.contains(CapsuleCommand.SPECTATOR_KEY), "spectator message instead of the hardcore one");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	private static int run(GameTestHelper helper, CommandSourceStack source) throws CommandSyntaxException {
		return helper.getLevel().getServer().getCommands().getDispatcher().execute("capsule", source);
	}
}
