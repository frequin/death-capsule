package io.github.frequin.deathcapsule.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import io.github.frequin.deathcapsule.capsule.CapsuleMenu;
import io.github.frequin.deathcapsule.capsule.CapsuleRules.SlotState;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;

/**
 * Screen of the /capsule menu: drawn like a 3-row chest. Locked slots are greyed with a padlock and a
 * "withdraw only" tooltip; slots beyond the Capacity that are empty are not drawn.
 */
@Environment(EnvType.CLIENT)
public class CapsuleScreen extends AbstractContainerScreen<CapsuleMenu> {

	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier PADLOCK = Identifier.withDefaultNamespace("container/cartography_table/locked");
	private static final int ROWS = CapsuleMenu.ROWS;
	/** Colour of the chest background, painted over the frame of a slot that is not drawn. */
	private static final int PANEL_COLOUR = 0xFFC6C6C6;
	/** Translucent grey laid over the item of a Locked slot. */
	private static final int LOCKED_OVERLAY = 0x808B8B8B;

	public CapsuleScreen(CapsuleMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 114 + ROWS * 18);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, ROWS * 18 + 17, 256, 256);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos + ROWS * 18 + 17, 0.0F, 126.0F, imageWidth, 96, 256, 256);
		for (Slot slot : menu.slots) {
			if (slot instanceof CapsuleSlot capsuleSlot && !capsuleSlot.state().isShown()) {
				int x = leftPos + slot.x - 1;
				int y = topPos + slot.y - 1;
				graphics.fill(x, y, x + 18, y + 18, PANEL_COLOUR);
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		super.extractSlot(graphics, slot, mouseX, mouseY);
		if (isLocked(slot)) {
			graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, LOCKED_OVERLAY);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PADLOCK, slot.x + 9, slot.y - 1, 8, 11);
		}
	}

	@Override
	protected List<Component> getTooltipFromContainerItem(ItemStack itemStack) {
		List<Component> tooltip = super.getTooltipFromContainerItem(itemStack);
		if (hoveredSlot != null && isLocked(hoveredSlot)) {
			tooltip = new ArrayList<>(tooltip);
			tooltip.add(Component.translatable(CapsuleSlot.LOCKED_TOOLTIP_KEY));
		}
		return tooltip;
	}

	private static boolean isLocked(Slot slot) {
		return slot instanceof CapsuleSlot capsuleSlot && capsuleSlot.state() == SlotState.LOCKED;
	}
}
