package io.github.frequin.deathcapsule.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsulePanelSlot;
import io.github.frequin.deathcapsule.capsule.CapsuleRules;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;

/**
 * Appends the 27 Capsule slots of the panel to every player's inventory menu (built in the Player constructor, on
 * both sides), with a data slot carrying the Capacity from the server to the client. Why the inventory menu rather
 * than a dedicated one: docs/adr/0002-panel-slots-added-to-the-inventory-menu.md.
 * Vanilla quick moves only target indices below 46, so they never reach the Capsule slots.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractCraftingMenu {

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
		super.clicked(slotIndex, button, input, player);
	}
}
