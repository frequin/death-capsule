package io.github.frequin.deathcapsule.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

/** A player who keeps the translation keys of the action bar messages sent to them. */
final class MessageRecordingPlayer extends ServerPlayer {

	final List<String> actionBar = new ArrayList<>();

	private MessageRecordingPlayer(GameTestHelper helper) {
		super(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player"),
				ClientInformation.createDefault());
	}

	static MessageRecordingPlayer create(GameTestHelper helper) {
		MessageRecordingPlayer player = new MessageRecordingPlayer(helper);
		GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
		return player;
	}

	@Override
	public GameType gameMode() {
		return GameType.SURVIVAL;
	}

	@Override
	public void sendSystemMessage(Component message, boolean overlay) {
		if (overlay) {
			actionBar.add(message.getContents() instanceof TranslatableContents translatable
					? translatable.getKey()
					: message.getString());
		}
	}
}
