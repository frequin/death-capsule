package io.github.frequin.deathcapsule.mixin.client;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import io.github.frequin.deathcapsule.client.CapsulePanelView;

/**
 * Padlock and "withdraw only" tooltip on Locked slots, in every screen showing Capsule slots (the
 * inventory panel and the /capsule menu).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

	@Shadow
	protected @Nullable Slot hoveredSlot;

	@Inject(method = "extractSlot", at = @At("TAIL"))
	private void deathCapsule$extractLockMark(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY,
			CallbackInfo ci) {
		CapsulePanelView.extractLockMark(graphics, slot);
	}

	@Inject(method = "getTooltipFromContainerItem", at = @At("RETURN"), cancellable = true)
	private void deathCapsule$addLockTooltip(ItemStack itemStack, CallbackInfoReturnable<List<Component>> cir) {
		if (hoveredSlot != null) {
			cir.setReturnValue(CapsulePanelView.withLockTooltip(cir.getReturnValue(), hoveredSlot));
		}
	}
}
