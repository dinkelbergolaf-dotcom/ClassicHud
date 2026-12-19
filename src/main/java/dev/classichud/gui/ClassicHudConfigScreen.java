package dev.classichud.gui;

import dev.classichud.config.HudConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Startseite der Einstellungen. Wird von Mod Menu über "Konfigurieren" geöffnet. */
public class ClassicHudConfigScreen extends Screen {
	private static final int BUTTON_WIDTH = 200;
	private static final int BUTTON_HEIGHT = 20;
	private static final int BUTTON_GAP = 4;

	private final Screen parent;

	public ClassicHudConfigScreen(Screen parent) {
		super(Component.translatable("classichud.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - BUTTON_WIDTH / 2;
		int y = this.height / 4 + 24;

		this.addRenderableWidget(Button.builder(
				Component.translatable("classichud.config.displays"),
				button -> this.minecraft.gui.setScreen(new HudOptionsScreen(this)))
				.pos(x, y).size(BUTTON_WIDTH, BUTTON_HEIGHT).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("classichud.config.positions"),
				button -> this.minecraft.gui.setScreen(new PositionEditorScreen(this)))
				.pos(x, y + BUTTON_HEIGHT + BUTTON_GAP).size(BUTTON_WIDTH, BUTTON_HEIGHT).build());

		this.addRenderableWidget(Button.builder(
				CommonComponents.GUI_DONE,
				button -> this.onClose())
				.pos(x, y + 3 * (BUTTON_HEIGHT + BUTTON_GAP)).size(BUTTON_WIDTH, BUTTON_HEIGHT).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void removed() {
		HudConfig.save();
	}
}
