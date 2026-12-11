package io.github.frequin.deathcapsule.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;
import io.github.frequin.deathcapsule.capsule.CapsuleMenu;

/** /capsule opens the caller's own Capsule menu; it does nothing from the console. */
public class CapsuleCommandGameTests {

	@GameTest
	public void capsuleOpensTheCallersCapsuleMenu(GameTestHelper helper) throws CommandSyntaxException {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		Capsule.set(player, CapsuleContents.EMPTY.with(0, new ItemStack(Items.DIAMOND_SWORD)));

		int result = run(helper, player.createCommandSourceStack());

		helper.assertValueEqual(result, 1, "/capsule result");
		helper.assertTrue(player.containerMenu instanceof CapsuleMenu, "/capsule did not open the Capsule menu");
		helper.assertTrue(player.containerMenu.getSlot(0).getItem().is(Items.DIAMOND_SWORD), "the menu does not show the caller's Capsule");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	@GameTest
	public void capsuleDoesNothingFromTheConsole(GameTestHelper helper) throws CommandSyntaxException {
		MinecraftServer server = helper.getLevel().getServer();

		CapturedMessages messages = new CapturedMessages();

		int result = run(helper, server.createCommandSourceStack().withSource(messages));

		helper.assertValueEqual(result, 0, "/capsule result from the console");
		helper.assertTrue(messages.isEmpty(), "/capsule answered the console");
		helper.succeed();
	}

	@GameTest
	public void capsuleDoesNotOpenForADeadPlayer(GameTestHelper helper) throws CommandSyntaxException {
		ServerPlayer player = TestPlayers.survivalPlayer(helper);
		player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), Float.MAX_VALUE);
		helper.assertTrue(player.isDeadOrDying(), "the player did not die");

		int result = run(helper, player.createCommandSourceStack());

		helper.assertValueEqual(result, 0, "/capsule result for a dead player");
		helper.assertFalse(player.containerMenu instanceof CapsuleMenu, "/capsule opened the Capsule menu for a dead player");
		TestPlayers.remove(helper, player);
		helper.succeed();
	}

	private static int run(GameTestHelper helper, CommandSourceStack source) throws CommandSyntaxException {
		return helper.getLevel().getServer().getCommands().getDispatcher().execute("capsule", source);
	}
}
