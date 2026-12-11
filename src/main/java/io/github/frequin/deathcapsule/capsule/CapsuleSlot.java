package io.github.frequin.deathcapsule.capsule;

import java.util.function.IntSupplier;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A menu slot showing one Capsule slot. Its state (open, locked, closed) follows the Capacity given by the menu,
 * which is computed on the server and synced to the client, so both sides apply the same rules.
 */
public class CapsuleSlot extends Slot {

	/** Tooltip of a Locked slot. */
	public static final String LOCKED_TOOLTIP_KEY = "death_capsule.slot.locked";

	private final IntSupplier capacity;

	public CapsuleSlot(Container container, int index, int x, int y, IntSupplier capacity) {
		super(container, index, x, y);
		this.capacity = capacity;
	}

	/** Capacity of the Capsule this slot belongs to (computed on the server, synced to the client). */
	public int capacity() {
		return capacity.getAsInt();
	}

	public CapsuleRules.SlotState state() {
		return CapsuleRules.slotState(getContainerSlot(), capacity.getAsInt(), hasItem());
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return Capsule.mayPlace(state(), stack);
	}

	/** A slot that refuses deposits must not grow either (vanilla merges into occupied slots without mayPlace). */
	@Override
	public int getMaxStackSize(ItemStack stack) {
		if (!state().acceptsDeposit()) {
			return getItem().getCount();
		}
		return super.getMaxStackSize(stack);
	}

	@Override
	public boolean isActive() {
		return state().isShown();
	}

	/**
	 * Server side, before {@code menu} handles a click: tells {@code player} why a Container will not go into the
	 * Capsule slot clicked (cursor dropped on it, or hotbar item swapped in with a number key).
	 */
	public static void explainRefusedClick(AbstractContainerMenu menu, int slotIndex, int button, ContainerInput input,
			Player player) {
		if (player.level().isClientSide() || slotIndex < 0 || slotIndex >= menu.slots.size()
				|| !(menu.slots.get(slotIndex) instanceof CapsuleSlot slot)) {
			return;
		}
		ItemStack deposited = switch (input) {
			case PICKUP -> menu.getCarried();
			case SWAP -> player.getInventory().getItem(button);
			default -> ItemStack.EMPTY;
		};
		Capsule.explainRefusal(player, slot.state(), deposited);
	}
}
