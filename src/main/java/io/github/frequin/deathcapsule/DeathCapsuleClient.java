package io.github.frequin.deathcapsule;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.MenuScreens;

import io.github.frequin.deathcapsule.capsule.CapsuleMenu;
import io.github.frequin.deathcapsule.client.CapsulePanelView;
import io.github.frequin.deathcapsule.client.CapsuleScreen;
import io.github.frequin.deathcapsule.client.PanelStateFile;

public class DeathCapsuleClient implements ClientModInitializer {

	/** Client state of the Panel (collapsed or not, per player), in the game directory: not a setting. */
	private static final String PANEL_STATE_FILE = "death_capsule-panel.properties";

	@Override
	public void onInitializeClient() {
		// Announces the mod to the server (see ClientRequirement); the channel carries no message.
		ClientConfigurationNetworking.registerGlobalReceiver(ClientRequirement.Presence.TYPE, (payload, context) -> {
		});
		MenuScreens.register(CapsuleMenu.TYPE, CapsuleScreen::new);
		CapsulePanelView.rememberIn(PanelStateFile.read(FabricLoader.getInstance().getGameDir().resolve(PANEL_STATE_FILE)));
	}

}
