package io.github.frequin.deathcapsule.capsule;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import io.github.frequin.deathcapsule.DeathCapsule;

/**
 * A player's Capsule: contents stored on the player (persistent attachment, kept on death) and the rules
 * that decide what may go in. Server-side entry point for everything that reads or changes a Capsule. Why an
 * attachment outside the inventory: docs/adr/0001-capsule-stored-as-a-player-attachment.md.
 */
public final class Capsule {

	static final AttachmentType<CapsuleContents> ATTACHMENT = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(DeathCapsule.MOD_ID, "capsule"),
			builder -> builder
					.persistent(CapsuleContents.CODEC)
					.copyOnDeath()
					.initializer(() -> CapsuleContents.EMPTY));

	private Capsule() {
	}

	/** Registers the attachment; called once from the mod initializer. */
	public static void register() {
		// Loading the class registers ATTACHMENT.
	}

	public static CapsuleContents get(Player player) {
		return player.getAttachedOrCreate(ATTACHMENT);
	}

	public static void set(Player player, CapsuleContents contents) {
		player.setAttached(ATTACHMENT, contents);
	}

	/** Capacity of {@code player}'s Capsule right now. */
	public static int capacity(Player player) {
		return CapsuleRules.capacity();
	}

	/** State of slot {@code index} of {@code player}'s Capsule. */
	public static CapsuleRules.SlotState slotState(Player player, int index) {
		return CapsuleRules.slotState(index, capacity(player), !get(player).isEmpty(index));
	}

	/**
	 * The single deposit rule: whether {@code stack} may be put into a Capsule slot in state {@code state}.
	 * Used by every slot, menu and quick move, on both sides.
	 */
	public static boolean mayPlace(CapsuleRules.SlotState state, ItemStack stack) {
		return state.acceptsDeposit();
	}
}
