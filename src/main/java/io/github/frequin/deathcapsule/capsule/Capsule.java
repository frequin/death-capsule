package io.github.frequin.deathcapsule.capsule;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ContainerComponent;
import net.minecraft.world.level.Level;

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

	/**
	 * Items always refused in the Capsule (datapack tag); datapacks add modded Containers to it, as the mod has no
	 * code for other mods (docs/adr/0004-no-integration-with-other-mods.md).
	 */
	public static final TagKey<Item> FORBIDDEN = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(DeathCapsule.MOD_ID, "forbidden"));

	/** Action bar message when a Container is refused; the item stays where it was. */
	public static final String CONTAINER_REFUSED_KEY = "death_capsule.message.container_refused";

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

	/**
	 * Capacity of {@code player}'s Capsule right now: the gamerule of the current difficulty, brought back within
	 * 0..27. Read again on every interaction, so a change of difficulty or gamerule applies at once. Server side only:
	 * the client does not know gamerule values and gets the Capacity through menu sync.
	 */
	public static int capacity(Player player) {
		if (!(player.level() instanceof ServerLevel level) || isInactive(level)) {
			return 0;
		}
		int slots = level.getGameRules().get(CapsuleGameRules.capacityRuleFor(level.getDifficulty()));
		return CapsuleRules.clampCapacity(slots);
	}

	/**
	 * Whether the mod is inactive in {@code level}: a hardcore world, where there is no panel, no storage and the
	 * vanilla hardcore death applies. Read from the world's own flag, known on both sides.
	 */
	public static boolean isInactive(Level level) {
		return level.getLevelData().isHardcore();
	}

	/**
	 * Server-side menu data slot giving {@code owner}'s Capacity, computed on every sync, so that the client (which
	 * does not know gamerule values) applies the same slot states.
	 */
	public static DataSlot capacitySlot(Player owner) {
		return new DataSlot() {
			@Override
			public int get() {
				return capacity(owner);
			}

			@Override
			public void set(int value) {
				// Computed on the server; never set.
			}
		};
	}

	/** State of slot {@code index} of {@code player}'s Capsule. */
	public static CapsuleRules.SlotState slotState(Player player, int index) {
		return CapsuleRules.slotState(index, capacity(player), !get(player).isEmpty(index));
	}

	/**
	 * Whether {@code stack} is a Container, refused in the Capsule even when empty: an item in the
	 * {@link #FORBIDDEN} tag, or any item holding other items.
	 */
	public static boolean isContainer(ItemStack stack) {
		return stack.is(FORBIDDEN) || holdsItems(stack);
	}

	/**
	 * Whether {@code stack} carries non-empty contents in a content component ({@code minecraft:container},
	 * {@code minecraft:bundle_contents}, or a mod component of the same kind). An empty content component does not
	 * count (in 26.3 chests, furnaces, campfires... carry one by default), and a loaded crossbow is a weapon,
	 * not a Container.
	 */
	private static boolean holdsItems(ItemStack stack) {
		for (TypedDataComponent<?> component : stack.getComponents()) {
			if (component.value() instanceof ContainerComponent<?> contents
					&& !(contents instanceof ChargedProjectiles)
					&& contents.itemCopies().anyMatch(item -> !item.isEmpty())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The single deposit rule: whether {@code stack} may be put into a Capsule slot in state {@code state}.
	 * Used by every slot, menu and quick move, on both sides.
	 */
	public static boolean mayPlace(CapsuleRules.SlotState state, ItemStack stack) {
		return state.acceptsDeposit() && !isContainer(stack);
	}

	/**
	 * Tells {@code player} on the action bar that {@code stack} was refused if it is a Container that would otherwise
	 * have gone into a slot in state {@code state}. A deposit refused by a locked slot gets no message.
	 */
	public static void explainRefusal(Player player, CapsuleRules.SlotState state, ItemStack stack) {
		if (state.acceptsDeposit() && isContainer(stack)) {
			player.sendOverlayMessage(Component.translatable(CONTAINER_REFUSED_KEY).withStyle(ChatFormatting.RED));
		}
	}
}
