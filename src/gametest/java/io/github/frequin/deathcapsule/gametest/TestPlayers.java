package io.github.frequin.deathcapsule.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Real players (joined to the server through an embedded connection) for death and command tests. */
final class TestPlayers {

	private TestPlayers() {
	}

	/** A player in the player list, in survival, who can take damage and die. */
	@SuppressWarnings("removal")
	static ServerPlayer survivalPlayer(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
		markLoaded(player);
		Vec3 pos = helper.absoluteVec(Vec3.ZERO);
		player.teleportTo(pos.x(), pos.y(), pos.z());
		return player;
	}

	/** Kills {@code player} with {@code source} and respawns them the way the server does after the death screen. */
	static ServerPlayer dieAndRespawn(GameTestHelper helper, ServerPlayer player, DamageSource source) {
		player.hurtServer(helper.getLevel(), source, Float.MAX_VALUE);
		helper.assertTrue(player.isDeadOrDying(), "the player did not die");
		return respawnAfterDeath(helper, player);
	}

	static ServerPlayer respawnAfterDeath(GameTestHelper helper, ServerPlayer player) {
		ServerPlayer respawned = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
		GameType.SURVIVAL.updatePlayerAbilities(respawned.getAbilities());
		markLoaded(respawned);
		return respawned;
	}

	/** The embedded client never says it has loaded the world; until it does, the server keeps the player invulnerable. */
	private static void markLoaded(ServerPlayer player) {
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}

	static void remove(GameTestHelper helper, ServerPlayer player) {
		helper.getLevel().getServer().getPlayerList().remove(player);
	}
}
