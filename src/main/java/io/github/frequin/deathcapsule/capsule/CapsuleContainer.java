package io.github.frequin.deathcapsule.capsule;

import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side {@link Container} view of a player's Capsule, for menu slots.
 *
 * <p>Vanilla menus mutate the stacks a container hands out, then call {@link #setChanged()}. This container therefore
 * works on a private mirror of copies and writes a new immutable {@link CapsuleContents} back to the player on every
 * change. The mirror is reloaded whenever the player's Capsule was replaced from elsewhere (another menu, a command),
 * so several views of the same Capsule stay consistent.
 */
public final class CapsuleContainer implements Container {

	private final Player owner;
	private final NonNullList<ItemStack> mirror = NonNullList.withSize(CapsuleRules.SIZE, ItemStack.EMPTY);
	private CapsuleContents mirrored;

	public CapsuleContainer(Player owner) {
		this.owner = owner;
	}

	public Player owner() {
		return owner;
	}

	/** The working stacks, reloaded from the player's Capsule if it changed since the last read or write. */
	private NonNullList<ItemStack> stacks() {
		CapsuleContents current = Capsule.get(owner);
		if (current != mirrored) {
			List<ItemStack> copies = current.copies();
			for (int i = 0; i < CapsuleRules.SIZE; i++) {
				mirror.set(i, copies.get(i));
			}
			mirrored = current;
		}
		return mirror;
	}

	@Override
	public int getContainerSize() {
		return CapsuleRules.SIZE;
	}

	@Override
	public boolean isEmpty() {
		return stacks().stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(int slot) {
		return stacks().get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack removed = ContainerHelper.removeItem(stacks(), slot, count);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack removed = ContainerHelper.takeItem(stacks(), slot);
		setChanged();
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		stacks().set(slot, stack);
		setChanged();
	}

	/** Writes the working stacks back to the player as a new immutable value. */
	@Override
	public void setChanged() {
		CapsuleContents written = CapsuleContents.of(stacks());
		Capsule.set(owner, written);
		mirrored = written;
	}

	@Override
	public boolean stillValid(Player player) {
		return player == owner && player.isAlive();
	}

	@Override
	public void clearContent() {
		stacks().clear();
		setChanged();
	}
}
