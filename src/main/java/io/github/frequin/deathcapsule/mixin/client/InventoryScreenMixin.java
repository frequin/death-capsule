package io.github.frequin.deathcapsule.mixin.client;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.client.CapsulePanelButton;
import io.github.frequin.deathcapsule.client.CapsulePanelView;

/**
 * Draws the Capsule panel to the right of the survival inventory screen with its collapse button, and keeps clicks
 * on it from counting as clicks outside the screen (which would drop the carried stack).
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

	@Unique
	private @Nullable CapsulePanelButton deathCapsule$collapseButton;

	private InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBook, Inventory inventory, Component title) {
		super(menu, recipeBook, inventory, title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void deathCapsule$addCollapseButton(CallbackInfo ci) {
		deathCapsule$collapseButton = addRenderableWidget(new CapsulePanelButton(button -> {
			if (minecraft.player != null) {
				CapsulePanelView.toggle(minecraft.player);
				// With the recipe book open, the book moves or covers the inventory to make room for the panel, or stops.
				rebuildWidgets();
			}
		}));
		deathCapsule$updateCollapseButton();
	}

	/** The button follows the screen, which the recipe book moves, and the panel state. */
	@Unique
	private void deathCapsule$updateCollapseButton() {
		if (deathCapsule$collapseButton != null) {
			deathCapsule$collapseButton.update(leftPos, topPos, CapsulePanelView.isAvailable(menu),
					minecraft.player != null && CapsulePanel.isCollapsedFor(minecraft.player));
		}
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void deathCapsule$extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a,
			CallbackInfo ci) {
		deathCapsule$updateCollapseButton();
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
