package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleContents;

/** The Capsule is saved with the player, so it survives a disconnection and a server restart. */
public class CapsulePersistenceGameTests {

	@GameTest
	public void theCapsuleIsSavedAndLoadedWithThePlayer(GameTestHelper helper) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		ItemStack named = new ItemStack(Items.GOLDEN_APPLE, 12);
		CapsuleContents contents = CapsuleContents.EMPTY
				.with(0, new ItemStack(Items.DIAMOND_SWORD))
				.with(4, named)
				.with(26, new ItemStack(Items.TORCH, 64));
		Capsule.set(player, contents);

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		player.saveWithoutId(output);
		CompoundTag saved = output.buildResult();

		ServerPlayer reloaded = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		reloaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));

		helper.assertValueEqual(Capsule.get(reloaded), contents, "reloaded Capsule");
		helper.succeed();
	}
}
