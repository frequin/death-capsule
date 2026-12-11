package io.github.frequin.deathcapsule.capsule;

import static net.minecraft.commands.Commands.literal;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

/**
 * {@code /capsule}: opens the caller's own Capsule menu. Refused in a hardcore world (the mod is inactive there)
 * and in spectator (the contents stay in the Capsule); without effect from the console or for a dead player.
 */
public final class CapsuleCommand {

	public static final String TITLE_KEY = "death_capsule.container.capsule";
	public static final String SPECTATOR_KEY = "death_capsule.command.spectator";
	public static final String HARDCORE_KEY = "death_capsule.command.hardcore";

	private CapsuleCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
				dispatcher.register(literal("capsule").executes(context -> {
					CommandSourceStack source = context.getSource();
					return open(source, source.getServer().isHardcore());
				})));
	}

	/**
	 * Runs {@code /capsule} for {@code source} in a world whose hardcore flag is {@code hardcore}.
	 * The flag is a parameter so that the hardcore branch can be exercised on the (never hardcore) game-test server.
	 *
	 * @return 1 if the menu was opened, 0 if the command was refused
	 */
	public static int open(CommandSourceStack source, boolean hardcore) {
		ServerPlayer player = source.getPlayer();
		if (player == null || !player.isAlive()) {
			return 0;
		}
		if (hardcore) {
			source.sendFailure(Component.translatable(HARDCORE_KEY));
			return 0;
		}
		if (player.isSpectator()) {
			source.sendFailure(Component.translatable(SPECTATOR_KEY));
			return 0;
		}
		player.openMenu(new SimpleMenuProvider(
				(containerId, inventory, opener) -> CapsuleMenu.forOwner(containerId, player),
				Component.translatable(TITLE_KEY)));
		return 1;
	}
}
