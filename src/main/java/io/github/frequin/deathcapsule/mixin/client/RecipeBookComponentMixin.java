package io.github.frequin.deathcapsule.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;

import io.github.frequin.deathcapsule.client.CapsulePanelView;
import io.github.frequin.deathcapsule.client.RecipeBookLayout;

/**
 * Moves the open recipe book of the survival inventory, and the inventory beside it, left by
 * {@link RecipeBookLayout#shift(int)} so that the Capsule panel fits on their right. Only when the player wants the
 * panel and there is room for it; otherwise vanilla places them.
 */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {

	@Shadow
	@Final
	protected RecipeBookMenu menu;

	@Shadow
	private int width;

	@Shadow
	private boolean widthTooNarrow;

	@Shadow
	public abstract boolean isVisible();

	/** The inventory's left position, beside the open book. */
	@ModifyReturnValue(method = "updateScreenPosition", at = @At("RETURN"))
	private int deathCapsule$moveTheInventory(int leftPos) {
		return isVisible() && !widthTooNarrow ? leftPos - deathCapsule$shift() : leftPos;
	}

	/** The book and its tabs, placed from {@code xOffset} (86 beside the inventory, 0 over it on a narrow screen). */
	@ModifyExpressionValue(method = {"getXOrigin", "updateTabs"}, at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;xOffset:I"))
	private int deathCapsule$moveTheBook(int xOffset) {
		return widthTooNarrow ? xOffset : xOffset + deathCapsule$shift();
	}

	@Unique
	private int deathCapsule$shift() {
		return menu instanceof InventoryMenu && CapsulePanelView.isShown(menu) ? RecipeBookLayout.shift(width) : 0;
	}
}
