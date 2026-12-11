package io.github.frequin.deathcapsule.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import io.github.frequin.deathcapsule.capsule.CapsuleMenu;
import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsuleRules;

/**
 * Screen of the /capsule menu: drawn like a 3-row chest; slots beyond the Capacity that are empty are not drawn.
 * Locked slots get their padlock and tooltip from {@link CapsulePanelView}, as in the inventory panel.
 */
@Environment(EnvType.CLIENT)
public class CapsuleScreen extends AbstractContainerScreen<CapsuleMenu> {

	private static final int ROWS = CapsuleMenu.ROWS;

	public CapsuleScreen(CapsuleMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, CapsulePanel.IMAGE_WIDTH, 114 + ROWS * 18);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CapsulePanelView.CHEST_TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, ROWS * 18 + 17, 256, 256);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CapsulePanelView.CHEST_TEXTURE, leftPos, topPos + ROWS * 18 + 17, 0.0F, 126.0F, imageWidth, 96, 256, 256);
		CapsulePanelView.hideClosedFrames(graphics, menu, leftPos, topPos, CapsuleRules.SIZE);
	}
}
