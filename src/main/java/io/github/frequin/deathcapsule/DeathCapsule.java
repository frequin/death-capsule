package io.github.frequin.deathcapsule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.fabricmc.api.ModInitializer;

public class DeathCapsule implements ModInitializer {

	public static final String MOD_ID = "death_capsule";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ClientRequirement.register();
		LOGGER.info("Death Capsule loaded");
	}

}
