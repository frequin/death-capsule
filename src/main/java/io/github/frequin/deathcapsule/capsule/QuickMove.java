package io.github.frequin.deathcapsule.capsule;

import java.util.function.Predicate;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The common end of a shift-click (quick move) between the Capsule and the inventory. */
public final class QuickMove {

	private QuickMove() {
	}

	/**
	 * Moves the stack of {@code slot} with {@code moveTo} (a menu's {@code moveItemStackTo} over the destination
	 * slots, which shrinks the stack and says whether anything moved), then updates the slot.
	 * Returns a copy of the stack as it was, or {@link ItemStack#EMPTY} if nothing moved.
	 */
	public static ItemStack moveOut(Slot slot, Predicate<ItemStack> moveTo) {
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		if (!moveTo.test(stack)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY, before);
		} else {
			slot.setChanged();
		}
		return before;
	}
}
