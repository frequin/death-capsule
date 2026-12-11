package io.github.frequin.deathcapsule.capsule;

import java.util.function.IntSupplier;

import net.minecraft.world.Container;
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
}
