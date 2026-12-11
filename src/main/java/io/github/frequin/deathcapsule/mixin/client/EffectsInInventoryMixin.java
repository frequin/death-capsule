package io.github.frequin.deathcapsule.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.client.CapsulePanelView;

/** Moves the potion effects, drawn right of the inventory image, to the right of the Capsule panel when it is shown. */
@Mixin(EffectsInInventory.class)
public abstract class EffectsInInventoryMixin {

	@Shadow
	@Final
	private AbstractContainerScreen<?> screen;

	@ModifyExpressionValue(method = {"canSeeEffects", "extractRenderState"}, at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;imageWidth:I"))
	private int deathCapsule$besideThePanel(int imageWidth) {
		if (screen instanceof InventoryScreen && CapsulePanelView.isShown(screen.getMenu())) {
			return CapsulePanel.LEFT + CapsulePanel.WIDTH;
		}
		return imageWidth;
	}
}
