package io.github.frequin.deathcapsule;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;

public class DeathCapsuleClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Announces the mod to the server (see ClientRequirement); the channel carries no message.
		ClientConfigurationNetworking.registerGlobalReceiver(ClientRequirement.Presence.TYPE, (payload, context) -> {
		});
	}

}
