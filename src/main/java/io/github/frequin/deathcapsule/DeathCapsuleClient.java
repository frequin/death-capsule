package io.github.frequin.deathcapsule;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.minecraft.client.gui.screens.MenuScreens;

import io.github.frequin.deathcapsule.capsule.CapsuleMenu;
import io.github.frequin.deathcapsule.client.CapsuleScreen;

public class DeathCapsuleClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Announces the mod to the server (see ClientRequirement); the channel carries no message.
		ClientConfigurationNetworking.registerGlobalReceiver(ClientRequirement.Presence.TYPE, (payload, context) -> {
		});
		MenuScreens.register(CapsuleMenu.TYPE, CapsuleScreen::new);
	}

}
