package dev.classichud.hud;

import dev.classichud.config.ElementConfig;
import dev.classichud.config.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Berechnet die Positionen der Zeilen und zeichnet sie im Stil des F3-Bildschirms. */
public final class HudRenderer {
	/** Textfarbe wie im F3-Bildschirm. */
	public static final int TEXT_COLOR = 0xFFE0E0E0;

	/** Hintergrundfarbe wie im F3-Bildschirm (grau, ungefähr 56 % deckend). */
	public static final int BACKGROUND_COLOR = 0x90505050;

	/** Zeilenabstand wie im F3-Bildschirm. */
	public static final int LINE_PITCH = 9;

	/** Eine Zeile mit fertigem Text und ihrer Position auf dem Bildschirm (obere linke Ecke des Textes). */
	public record Box(HudEntry entry, String text, int x, int y, int width, int height) {
		/** Ob der Punkt auf der Zeile liegt, inklusive des 1 Pixel breiten Hintergrundrands. */
		public boolean contains(double px, double py) {
			return px >= this.x - 1 && px < this.x + this.width + 1
					&& py >= this.y - 1 && py < this.y + this.height;
		}
	}

	private HudRenderer() {
	}

	/** Zeichnet alle eingeschalteten Zeilen. Wird jedes Bild vom HUD aufgerufen. */
	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}
		HudConfig config = HudConfig.get();
		if (config.hideWithDebugScreen && mc.debugEntries.isOverlayVisible()) {
			return;
		}

		HudSnapshot snapshot = liveSnapshot(mc);
		for (Box box : layout(mc.font, snapshot, graphics.guiWidth(), graphics.guiHeight(), false)) {
			drawLine(graphics, mc.font, box.text(), box.x(), box.y(),
					config.background, config.shadow, TEXT_COLOR, BACKGROUND_COLOR);
		}
	}

	/**
	 * Berechnet Text und Position aller eingeschalteten Zeilen.
	 *
	 * @param editor true im Positionseditor: dort werden alle eingeschalteten Zeilen gezeigt,
	 *               auch NC oder OC, die in der aktuellen Dimension im Spiel ausgeblendet wären
	 */
	public static List<Box> layout(Font font, HudSnapshot snapshot, int screenWidth, int screenHeight, boolean editor) {
		HudConfig config = HudConfig.get();
		List<Box> boxes = new ArrayList<>();
		int autoSlot = 0;

		for (HudEntry entry : HudEntry.values()) {
			ElementConfig element = config.element(entry);
			if (!element.enabled) {
				continue;
			}
			if (!editor && !HudMath.isVisible(entry, snapshot.dimension(), config.dimensionAware)) {
				continue;
			}

			String text = HudText.line(entry, snapshot, HudRenderer::translate);
			int width = font.width(text);
			int height = font.lineHeight;

			int x;
			int y;
			if (element.custom) {
				x = HudLayout.resolveX(element.horizontal, element.x, width, screenWidth);
				y = HudLayout.resolveY(element.vertical, element.y, height, screenHeight);
			} else {
				// Nicht selbst platziert: lückenlos untereinander in der Ecke oben links.
				x = ElementConfig.DEFAULT_OFFSET;
				y = ElementConfig.DEFAULT_OFFSET + LINE_PITCH * autoSlot;
				autoSlot++;
			}

			x = HudLayout.clamp(x, 0, screenWidth - width);
			y = HudLayout.clamp(y, 0, screenHeight - height);
			boxes.add(new Box(entry, text, x, y, width, height));
		}
		return boxes;
	}

	/**
	 * Zeichnet eine Zeile genau wie der F3-Bildschirm: erst der graue Hintergrund (1 Pixel
	 * größer als der Text), dann der Text.
	 */
	public static void drawLine(GuiGraphicsExtractor graphics, Font font, String text, int x, int y,
			boolean background, boolean shadow, int textColor, int backgroundColor) {
		if (background) {
			graphics.fill(x - 1, y - 1, x + font.width(text) + 1, y + font.lineHeight - 1, backgroundColor);
		}
		graphics.text(font, text, x, y, textColor, shadow);
	}

	/** Aktuelle Werte aus dem Spiel, oder Beispielwerte, wenn gerade keine Welt geladen ist. */
	public static HudSnapshot currentSnapshot() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player == null ? HudSnapshot.sample() : liveSnapshot(mc);
	}

	private static HudSnapshot liveSnapshot(Minecraft mc) {
		var player = mc.player;

		int ping = -1;
		var connection = mc.getConnection();
		if (connection != null) {
			var info = connection.getPlayerInfo(player.getUUID());
			if (info != null) {
				ping = info.getLatency();
			}
		}

		HudDimension dimension = HudDimension.OTHER;
		var level = mc.level;
		if (level != null) {
			if (Level.OVERWORLD.equals(level.dimension())) {
				dimension = HudDimension.OVERWORLD;
			} else if (Level.NETHER.equals(level.dimension())) {
				dimension = HudDimension.NETHER;
			}
		}

		return new HudSnapshot(
				player.getX(), player.getY(), player.getZ(),
				player.getYRot(), player.getXRot(),
				mc.getFps(), ping, dimension);
	}

	private static String translate(String key, Object... args) {
		return Component.translatable(key, args).getString();
	}
}
