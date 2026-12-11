package io.github.frequin.deathcapsule.capsule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.world.item.ItemStack;

/**
 * Immutable contents of a Capsule: exactly {@link CapsuleRules#SIZE} stacks ({@link ItemStack#EMPTY} for a free slot).
 * Stacks are copied in and out, so a value never changes once built; every change produces a new value.
 */
public final class CapsuleContents {

	public static final CapsuleContents EMPTY = new CapsuleContents(List.of());

	public static final Codec<CapsuleContents> CODEC =
			ItemStack.OPTIONAL_CODEC.listOf().xmap(CapsuleContents::new, CapsuleContents::copies);

	private final List<ItemStack> stacks;

	private CapsuleContents(List<ItemStack> source) {
		List<ItemStack> copies = new ArrayList<>(CapsuleRules.SIZE);
		for (int i = 0; i < CapsuleRules.SIZE; i++) {
			copies.add(i < source.size() ? source.get(i).copy() : ItemStack.EMPTY);
		}
		this.stacks = Collections.unmodifiableList(copies);
	}

	/** Builds contents from up to {@link CapsuleRules#SIZE} stacks (copied; missing slots are empty). */
	public static CapsuleContents of(List<ItemStack> stacks) {
		return new CapsuleContents(stacks);
	}

	/** A copy of the stack in slot {@code index}. */
	public ItemStack get(int index) {
		return stacks.get(index).copy();
	}

	public boolean isEmpty(int index) {
		return stacks.get(index).isEmpty();
	}

	/** These contents with slot {@code index} replaced by a copy of {@code stack}. */
	public CapsuleContents with(int index, ItemStack stack) {
		List<ItemStack> changed = new ArrayList<>(stacks);
		changed.set(index, stack);
		return new CapsuleContents(changed);
	}

	/** Copies of all stacks, in slot order. */
	public List<ItemStack> copies() {
		List<ItemStack> copies = new ArrayList<>(stacks.size());
		for (ItemStack stack : stacks) {
			copies.add(stack.copy());
		}
		return copies;
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof CapsuleContents that)) {
			return false;
		}
		for (int i = 0; i < CapsuleRules.SIZE; i++) {
			if (!ItemStack.matches(stacks.get(i), that.stacks.get(i))) {
				return false;
			}
		}
		return true;
	}

	@Override
	public int hashCode() {
		int hash = 1;
		for (ItemStack stack : stacks) {
			hash = 31 * hash + ItemStack.hashItemAndComponents(stack) + stack.getCount();
		}
		return hash;
	}

	@Override
	public String toString() {
		return "CapsuleContents" + stacks;
	}
}
