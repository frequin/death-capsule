package io.github.frequin.deathcapsule.capsule;

import static net.minecraft.commands.Commands.literal;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

/**
 * {@code /capsule}: opens the caller's own Capsule menu; without effect from the console or for a dead player.
 */
public final class CapsuleCommand {

	public static final String TITLE_KEY = "death_capsule.container.capsule";

	private CapsuleCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
				dispatcher.register(literal("capsule").executes(context -> open(context.getSource()))));
	}

	private static int open(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null || !player.isAlive()) {
			return 0;
		}
		player.openMenu(new SimpleMenuProvider(
				(containerId, inventory, opener) -> CapsuleMenu.forOwner(containerId, player),
				Component.translatable(TITLE_KEY)));
		return 1;
	}
}
