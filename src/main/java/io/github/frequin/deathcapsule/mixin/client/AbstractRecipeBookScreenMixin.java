package io.github.frequin.deathcapsule.mixin.client;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;

import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;
import io.github.frequin.deathcapsule.client.CapsulePanelView;
import io.github.frequin.deathcapsule.client.RecipeBookLayout;

/**
 * When the open recipe book, the survival inventory and the Capsule panel do not fit side by side, the book covers the
 * inventory as on a narrow screen, and the panel stays usable beside them. Vanilla's narrow mode draws only the book
 * and ignores the inventory: here the panel's slots are still drawn, hovered and clicked, the inventory's are not.
 */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin<T extends RecipeBookMenu> extends AbstractContainerScreen<T> {

	@Shadow
	@Final
	private RecipeBookComponent<?> recipeBookComponent;

	@Shadow
	private boolean widthTooNarrow;

	private AbstractRecipeBookScreenMixin(T menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	/** Narrow mode from the width where the book, the inventory and the panel no longer fit side by side. */
	@Inject(method = "init", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER,
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;widthTooNarrow:Z"))
	private void deathCapsule$coverTheInventoryForThePanel(CallbackInfo ci) {
		if ((Object) this instanceof InventoryScreen && CapsulePanelView.isShown(menu) && !RecipeBookLayout.fits(width)) {
			widthTooNarrow = true;
		}
	}

	/** Draws the screen and passes clicks to its slots, which {@link #deathCapsule$onlyPanelSlots} narrows down. */
	@ModifyExpressionValue(method = {"extractRenderState", "mouseClicked"}, at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;widthTooNarrow:Z"))
	private boolean deathCapsule$keepThePanel(boolean narrow) {
		return narrow && !deathCapsule$panelBesideCoveringBook();
	}

	@Inject(method = "extractSlots", at = @At("HEAD"), cancellable = true)
	private void deathCapsule$extractOnlyPanelSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
			CallbackInfo ci) {
		if (deathCapsule$panelBesideCoveringBook()) {
			for (Slot slot : menu.slots) {
				if (slot instanceof CapsuleSlot && slot.isActive()) {
					extractSlot(graphics, slot, mouseX, mouseY);
				}
			}
			ci.cancel();
		}
	}

	/** Only the panel's slots can be hovered, and so clicked: the inventory's are under the book. */
	@Inject(method = "isHovering", at = @At("HEAD"), cancellable = true)
	private void deathCapsule$onlyPanelSlots(int left, int top, int w, int h, double xm, double ym,
			CallbackInfoReturnable<Boolean> cir) {
		if (deathCapsule$panelBesideCoveringBook()) {
			cir.setReturnValue(left >= CapsulePanel.LEFT && super.isHovering(left, top, w, h, xm, ym));
		}
	}

	@Unique
	private boolean deathCapsule$panelBesideCoveringBook() {
		return (Object) this instanceof InventoryScreen && widthTooNarrow && recipeBookComponent.isVisible()
				&& CapsulePanelView.isShown(menu);
	}
}
