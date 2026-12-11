package io.github.frequin.deathcapsule.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsulePanelSlot;
import io.github.frequin.deathcapsule.capsule.CapsuleRules;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;
import io.github.frequin.deathcapsule.capsule.QuickMove;

/**
 * Appends the 27 Capsule slots of the panel to every player's inventory menu (built in the Player constructor, on
 * both sides), with a data slot carrying the Capacity from the server to the client. Why the inventory menu rather
 * than a dedicated one: docs/adr/0002-panel-slots-added-to-the-inventory-menu.md.
 * Shift-click (quick move) from a Capsule slot sends the item to the inventory, hotbar first; from the inventory,
 * vanilla goes first and the Capsule only takes the item if vanilla moved nothing of it during that shift-click.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractCraftingMenu {

	/**
	 * Whether vanilla moved part of the stack during the current click. Vanilla repeats the quick move while it
	 * returns something, so the round after a partial move sees "nothing moved": that round must not reach the
	 * Capsule.
	 */
	@Unique
	private boolean deathCapsule$vanillaMovedThisClick;

	private InventoryMenuMixin() {
		super(null, 0, 2, 2);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void deathCapsule$addCapsuleSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
		// "active" is true on the server only.
		DataSlot capacity = addDataSlot(active ? Capsule.capacitySlot(owner) : DataSlot.standalone());
		Container capsule = CapsulePanel.containerFor(owner, active);
		for (int i = 0; i < CapsuleRules.SIZE; i++) {
			addSlot(new CapsulePanelSlot(capsule, i, capacity::get, owner));
		}
	}

	@Override
	public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
		CapsuleSlot.explainRefusedClick(this, slotIndex, button, input, player);
		deathCapsule$vanillaMovedThisClick = false;
		try {
			super.clicked(slotIndex, button, input, player);
		} finally {
			deathCapsule$vanillaMovedThisClick = false;
		}
	}

	/** Shift-click on a Capsule slot: the item goes to the inventory, hotbar first, as from a chest. */
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void deathCapsule$quickMoveFromCapsule(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
		if (!CapsulePanel.isCapsuleSlot(slotIndex)) {
			return;
		}
		ItemStack moved = ItemStack.EMPTY;
		if (CapsulePanel.isAvailableTo(player)) {
			moved = deathCapsule$moveFrom(slotIndex, InventoryMenu.INV_SLOT_START, InventoryMenu.USE_ROW_SLOT_END, true);
		}
		cir.setReturnValue(moved);
	}

	/**
	 * Shift-click on an inventory slot (main inventory or hotbar) that vanilla could not move at all (destination
	 * full): the item goes to the open Capsule slots, following the deposit rules of {@link CapsulePanelSlot}.
	 * Once vanilla has moved part of the stack, the rest stays where it is.
	 */
	@Inject(method = "quickMoveStack", at = @At("RETURN"), cancellable = true)
	private void deathCapsule$quickMoveToCapsule(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
		if (slotIndex < InventoryMenu.INV_SLOT_START || slotIndex >= InventoryMenu.USE_ROW_SLOT_END) {
			return;
		}
		if (!cir.getReturnValue().isEmpty()) {
			deathCapsule$vanillaMovedThisClick = true;
			return;
		}
		if (deathCapsule$vanillaMovedThisClick || !CapsulePanel.isAvailableTo(player)) {
			return;
		}
		cir.setReturnValue(deathCapsule$moveFrom(slotIndex, CapsulePanel.FIRST_SLOT, CapsulePanel.END_SLOT, false));
	}

	/** Moves the stack of slot {@code slotIndex} into slots {@code start} to {@code end} (exclusive). */
	@Unique
	private ItemStack deathCapsule$moveFrom(int slotIndex, int start, int end, boolean backwards) {
		return QuickMove.moveOut(slots.get(slotIndex), stack -> moveItemStackTo(stack, start, end, backwards));
	}
}
