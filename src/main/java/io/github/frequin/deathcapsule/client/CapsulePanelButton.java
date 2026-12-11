package io.github.frequin.deathcapsule.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import io.github.frequin.deathcapsule.capsule.CapsulePanel;

/**
 * The collapse button of the Capsule panel: an arrow in the top right corner of the inventory image, beside the
 * panel header. Pointing left (towards the inventory) it hides the panel, pointing right it shows it again.
 */
@Environment(EnvType.CLIENT)
public final class CapsulePanelButton extends Button {

	public static final int WIDTH = 12;
	public static final int HEIGHT = 17;
	/** Position relative to the screen's left and top: inside the inventory image, right of "Crafting". */
	public static final int X = CapsulePanel.IMAGE_WIDTH - 4 - WIDTH;
	public static final int Y = 4;

	private static final WidgetSprites HIDE_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("recipe_book/page_backward"),
			Identifier.withDefaultNamespace("recipe_book/page_backward_highlighted"));
	private static final WidgetSprites SHOW_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("recipe_book/page_forward"),
			Identifier.withDefaultNamespace("recipe_book/page_forward_highlighted"));

	private boolean collapsed;

	public CapsulePanelButton(OnPress onPress) {
		super(0, 0, WIDTH, HEIGHT, Component.empty(), onPress, DEFAULT_NARRATION);
		show(false);
	}

	/**
	 * Follows the screen (the recipe book moves it) and the panel: shown only where the panel is available, with the
	 * arrow and tooltip of the action it does.
	 */
	public void update(int left, int top, boolean available, boolean isCollapsed) {
		setPosition(left + X, top + Y);
		visible = available;
		if (isCollapsed != collapsed) {
			show(isCollapsed);
		}
	}

	private void show(boolean isCollapsed) {
		collapsed = isCollapsed;
		Component action = Component.translatable(isCollapsed ? CapsulePanel.SHOW_KEY : CapsulePanel.HIDE_KEY);
		setMessage(action);
		setTooltip(Tooltip.create(action));
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		WidgetSprites sprites = collapsed ? SHOW_SPRITES : HIDE_SPRITES;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprites.get(isActive(), isHoveredOrFocused()),
				getX(), getY(), width, height);
	}
}
