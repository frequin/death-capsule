package io.github.frequin.deathcapsule;

import java.util.Optional;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * The mod is required on the client (docs/adr/0005-mod-required-on-the-client.md). The client registers a receiver
 * for the {@link Presence} channel during configuration, which announces it to the server; a client that does not
 * (vanilla, or Fabric without the mod) is disconnected with a clear message.
 */
public final class ClientRequirement {

	public static final String REFUSAL_KEY = "death_capsule.disconnect.client_required";

	/** English text shown to a client that, without the mod, has no translation. */
	static final String REFUSAL_FALLBACK = "Death Capsule must be installed on the client to join this server.";

	private ClientRequirement() {
	}

	/** The refusal message if the client does not announce the mod, nothing otherwise. */
	public static Optional<Component> refusal(boolean clientHasMod) {
		return clientHasMod ? Optional.empty() : Optional.of(Component.translatableWithFallback(REFUSAL_KEY, REFUSAL_FALLBACK));
	}

	/** Common side: declares the channel and refuses, during configuration, clients that do not announce it. */
	public static void register() {
		PayloadTypeRegistry.clientboundConfiguration().register(Presence.TYPE, Presence.CODEC);
		ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) ->
				refusal(ServerConfigurationNetworking.canSend(handler, Presence.TYPE)).ifPresent(handler::disconnect));
	}

	/** Channel whose mere presence on the client proves the mod is installed there. Never sent. */
	public record Presence(int protocol) implements CustomPacketPayload {

		public static final CustomPacketPayload.Type<Presence> TYPE =
				new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DeathCapsule.MOD_ID, "presence"));

		public static final StreamCodec<FriendlyByteBuf, Presence> CODEC =
				StreamCodec.composite(ByteBufCodecs.VAR_INT, Presence::protocol, Presence::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

	}

}
