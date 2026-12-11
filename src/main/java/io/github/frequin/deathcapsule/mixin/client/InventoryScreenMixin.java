package io.github.frequin.deathcapsule.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;

import io.github.frequin.deathcapsule.client.CapsulePanelView;

/**
 * Draws the Capsule panel to the right of the survival inventory screen, and keeps clicks on it from counting as
 * clicks outside the screen (which would drop the carried stack).
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

	private InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBook, Inventory inventory, Component title) {
		super(menu, recipeBook, inventory, title);
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void deathCapsule$extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a,
			CallbackInfo ci) {
		if (CapsulePanelView.isShown(menu)) {
			CapsulePanelView.extractBackground(graphics, menu, leftPos, topPos);
		}
	}

	@Inject(method = "extractLabels", at = @At("TAIL"))
	private void deathCapsule$extractPanelHeader(GuiGraphicsExtractor graphics, int xm, int ym, CallbackInfo ci) {
		if (CapsulePanelView.isShown(menu)) {
			CapsulePanelView.extractHeader(graphics, font);
		}
	}

	@Override
	protected boolean hasClickedOutside(double mx, double my, int xo, int yo) {
		if (CapsulePanelView.isShown(menu) && CapsulePanelView.contains(menu, xo, yo, mx, my)) {
			return false;
		}
		return super.hasClickedOutside(mx, my, xo, yo);
	}
}
