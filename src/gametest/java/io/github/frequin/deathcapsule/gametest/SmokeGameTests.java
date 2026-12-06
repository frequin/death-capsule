package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTestHelper;

import io.github.frequin.deathcapsule.DeathCapsule;

/** The mod loads on a dedicated server on its own, without any other house mod. */
public class SmokeGameTests {

	@GameTest
	public void theModLoadsOnItsOwn(GameTestHelper helper) {
		helper.assertTrue(FabricLoader.getInstance().isModLoaded(DeathCapsule.MOD_ID), "death_capsule is not loaded");
		helper.succeed();
	}

}
