package dev.classichud.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.classichud.config.ElementConfig;
import dev.classichud.config.HudConfig;
import dev.classichud.hud.HudEntry;
import dev.classichud.hud.HudLayout;
import dev.classichud.hud.HudRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Hier zieht man die Zeilen mit der Maus an die gewünschte Stelle. Die Zeilen sehen dabei so aus
 * wie im Spiel. Mit den Pfeiltasten lässt sich eine angeklickte Zeile pixelgenau verschieben.
 */
public class PositionEditorScreen extends Screen {
	private static final int COLOR_IDLE = 0xFF707070;
	private static final int COLOR_HOVER = 0xFFFFFFFF;
	private static final int COLOR_SELECTED = 0xFFFFFF55;
	private static final int COLOR_HELP = 0xFFAAAAAA;
	private static final int COLOR_WARNING = 0xFFFFAA00;

	private final Screen parent;

	/** Zeilen des letzten Bildes, mit ihren aktuellen Positionen. */
	private List<HudRenderer.Box> boxes = List.of();

	/** Zuletzt angeklickte Zeile, die mit den Pfeiltasten bewegt wird. */
	private HudEntry selected;

	/** Zeile, die gerade mit der Maus gezogen wird. */
	private HudEntry dragging;
	private boolean moved;
	private int startX;
	private int startY;
	private int grabOffsetX;
	private int grabOffsetY;
	private int dragX;
	private int dragY;

	private Button resetButton;
	private boolean confirmReset;

	public PositionEditorScreen(Screen parent) {
		super(Component.translatable("classichud.editor.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.confirmReset = false;

		this.resetButton = this.addRenderableWidget(Button.builder(
				Component.translatable("classichud.editor.reset"),
				button -> this.onResetPressed())
				.pos(this.width / 2 - 155, this.height - 28).size(150, 20).build());

		this.addRenderableWidget(Button.builder(
				CommonComponents.GUI_DONE,
				button -> this.onClose())
				.pos(this.width / 2 + 5, this.height - 28).size(150, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);

		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		HudConfig config = HudConfig.get();

		graphics.centeredText(this.font, this.title, this.width / 2, this.height - 74, 0xFFFFFFFF);
		graphics.centeredText(this.font, Component.translatable("classichud.editor.help"),
				this.width / 2, this.height - 62, COLOR_HELP);
		graphics.centeredText(this.font, Component.translatable("classichud.editor.help.keys"),
				this.width / 2, this.height - 50, COLOR_HELP);

		this.refreshBoxes();
		if (this.boxes.isEmpty()) {
			graphics.centeredText(this.font, Component.translatable("classichud.editor.empty"),
					this.width / 2, this.height / 2, COLOR_WARNING);
		}

		for (HudRenderer.Box box : this.boxes) {
			int x = box.x();
			int y = box.y();
			if (box.entry() == this.dragging) {
				x = this.dragX;
				y = this.dragY;
			}

			HudRenderer.drawLine(graphics, this.font, box.text(), x, y,
					config.background, config.shadow, HudRenderer.TEXT_COLOR, HudRenderer.BACKGROUND_COLOR);

			int color = COLOR_IDLE;
			if (box.entry() == this.selected) {
				color = COLOR_SELECTED;
			} else if (this.dragging == null && box.contains(mouseX, mouseY)) {
				color = COLOR_HOVER;
			}
			outline(graphics, x - 2, y - 2, x + box.width() + 2, y + box.height() + 1, color);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.confirmReset && !this.isOverResetButton(event.x(), event.y())) {
			this.cancelResetConfirmation();
		}
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}

		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			this.refreshBoxes();
			// Von hinten nach vorn suchen, damit die oben liegende Zeile gewinnt.
			for (int i = this.boxes.size() - 1; i >= 0; i--) {
				HudRenderer.Box box = this.boxes.get(i);
				if (box.contains(event.x(), event.y())) {
					this.selected = box.entry();
					this.dragging = box.entry();
					this.moved = false;
					this.startX = box.x();
					this.startY = box.y();
					this.dragX = box.x();
					this.dragY = box.y();
					this.grabOffsetX = (int) Math.round(event.x()) - box.x();
					this.grabOffsetY = (int) Math.round(event.y()) - box.y();
					return true;
				}
			}
			this.selected = null;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (this.dragging != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			HudRenderer.Box box = this.find(this.dragging);
			if (box != null) {
				this.dragX = HudLayout.clamp((int) Math.round(event.x()) - this.grabOffsetX, 0, this.width - box.width());
				this.dragY = HudLayout.clamp((int) Math.round(event.y()) - this.grabOffsetY, 0, this.height - box.height());
				if (this.dragX != this.startX || this.dragY != this.startY) {
					this.moved = true;
				}
			}
			return true;
		}
		return super.mouseDragged(event, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.dragging != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			HudRenderer.Box box = this.find(this.dragging);
			// Ein bloßer Klick ohne Bewegung soll eine automatisch platzierte Zeile nicht festnageln.
			if (box != null && this.moved) {
				this.commit(this.dragging, this.dragX, this.dragY, box.width(), box.height());
				HudConfig.save();
			}
			this.dragging = null;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.selected != null && this.dragging == null) {
			int step = this.minecraft.hasShiftDown() ? 10 : 1;
			int dx = 0;
			int dy = 0;
			if (event.isLeft()) {
				dx = -step;
			} else if (event.isRight()) {
				dx = step;
			} else if (event.isUp()) {
				dy = -step;
			} else if (event.isDown()) {
				dy = step;
			}
			if (dx != 0 || dy != 0) {
				this.nudge(this.selected, dx, dy);
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void removed() {
		HudConfig.save();
	}

	private void refreshBoxes() {
		this.boxes = HudRenderer.layout(this.font, HudRenderer.currentSnapshot(), this.width, this.height, true);
	}

	private HudRenderer.Box find(HudEntry entry) {
		for (HudRenderer.Box box : this.boxes) {
			if (box.entry() == entry) {
				return box;
			}
		}
		return null;
	}

	private void nudge(HudEntry entry, int dx, int dy) {
		// Frisch berechnen: bei gehaltener Taste kommen mehrere Tastendrücke pro Bild an.
		this.refreshBoxes();
		HudRenderer.Box box = this.find(entry);
		if (box == null) {
			return;
		}
		int x = HudLayout.clamp(box.x() + dx, 0, this.width - box.width());
		int y = HudLayout.clamp(box.y() + dy, 0, this.height - box.height());
		this.commit(entry, x, y, box.width(), box.height());
	}

	/** Übernimmt eine neue Position in die Konfiguration. Gespeichert wird relativ zum nächsten Rand. */
	private void commit(HudEntry entry, int x, int y, int width, int height) {
		HudLayout.Placement placement = HudLayout.fromAbsolute(x, y, width, height, this.width, this.height);
		ElementConfig element = HudConfig.get().element(entry);
		element.custom = true;
		element.horizontal = placement.horizontal();
		element.vertical = placement.vertical();
		element.x = placement.x();
		element.y = placement.y();
	}

	private void onResetPressed() {
		if (!this.confirmReset) {
			this.confirmReset = true;
			this.resetButton.setMessage(Component.translatable("classichud.editor.reset.confirm"));
			return;
		}
		HudConfig.get().resetPositions();
		HudConfig.save();
		this.selected = null;
		this.cancelResetConfirmation();
	}

	private void cancelResetConfirmation() {
		if (this.confirmReset) {
			this.confirmReset = false;
			this.resetButton.setMessage(Component.translatable("classichud.editor.reset"));
		}
	}

	private boolean isOverResetButton(double x, double y) {
		return x >= this.resetButton.getX() && x < this.resetButton.getX() + this.resetButton.getWidth()
				&& y >= this.resetButton.getY() && y < this.resetButton.getY() + this.resetButton.getHeight();
	}

	/** Zeichnet einen 1 Pixel breiten Rahmen. */
	private static void outline(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
		graphics.fill(x1, y1, x2, y1 + 1, color);
		graphics.fill(x1, y2 - 1, x2, y2, color);
		graphics.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
		graphics.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
	}
}
