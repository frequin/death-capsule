package io.github.frequin.deathcapsule.capsule;

import java.util.function.IntSupplier;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

/**
 * A Capsule slot of the inventory menu. Same rules as any {@link CapsuleSlot}; it is only shown when the panel is
 * available to its owner (see {@link CapsulePanel#isAvailableTo}), so the creative screen, which re-wraps every
 * inventory menu slot, neither shows it nor lets the player click it. On the client, a collapsed panel hides it the
 * same way (see {@link CapsulePanel#isCollapsedFor}).
 */
public class CapsulePanelSlot extends CapsuleSlot {

	private final Player owner;

	public CapsulePanelSlot(Container container, int index, IntSupplier capacity, Player owner) {
		super(container, index, CapsulePanel.slotX(index), CapsulePanel.slotY(index), capacity);
		this.owner = owner;
	}

	@Override
	public boolean isActive() {
		return CapsulePanel.isAvailableTo(owner) && !CapsulePanel.isCollapsedFor(owner) && super.isActive();
	}
}
