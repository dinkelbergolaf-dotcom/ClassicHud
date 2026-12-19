package dev.classichud.hud;

import dev.classichud.config.HAnchor;
import dev.classichud.config.VAnchor;

/**
 * Rechnet zwischen "Anker + Abstand" (so wird gespeichert) und absoluten Pixelpositionen
 * (so wird gezeichnet) um. Gespeichert wird relativ zum Anker, damit eine Zeile am Rand
 * bleibt, wenn sich Fenstergröße oder GUI-Skalierung ändern.
 */
public final class HudLayout {
	/** Eine gespeicherte Position: Anker plus Abstand. */
	public record Placement(HAnchor horizontal, VAnchor vertical, int x, int y) {
	}

	private HudLayout() {
	}

	/** Linke Kante der Zeile. LEFT: Abstand vom linken Rand. RIGHT: Abstand vom rechten Rand. */
	public static int resolveX(HAnchor anchor, int offset, int boxWidth, int screenWidth) {
		return switch (anchor) {
			case LEFT -> offset;
			case CENTER -> (screenWidth - boxWidth) / 2 + offset;
			case RIGHT -> screenWidth - boxWidth - offset;
		};
	}

	/** Obere Kante der Zeile. TOP: Abstand vom oberen Rand. BOTTOM: Abstand vom unteren Rand. */
	public static int resolveY(VAnchor anchor, int offset, int boxHeight, int screenHeight) {
		return switch (anchor) {
			case TOP -> offset;
			case MIDDLE -> (screenHeight - boxHeight) / 2 + offset;
			case BOTTOM -> screenHeight - boxHeight - offset;
		};
	}

	/**
	 * Gegenstück zu {@link #resolveX} und {@link #resolveY}: wählt den Anker nach der Mitte der
	 * Zeile (linkes, mittleres oder rechtes Drittel des Fensters) und berechnet den Abstand dazu.
	 */
	public static Placement fromAbsolute(int x, int y, int boxWidth, int boxHeight, int screenWidth, int screenHeight) {
		int centerX = x + boxWidth / 2;
		HAnchor horizontal;
		int offsetX;
		if (centerX < screenWidth / 3) {
			horizontal = HAnchor.LEFT;
			offsetX = x;
		} else if (centerX >= screenWidth - screenWidth / 3) {
			horizontal = HAnchor.RIGHT;
			offsetX = screenWidth - boxWidth - x;
		} else {
			horizontal = HAnchor.CENTER;
			offsetX = x - (screenWidth - boxWidth) / 2;
		}

		int centerY = y + boxHeight / 2;
		VAnchor vertical;
		int offsetY;
		if (centerY < screenHeight / 3) {
			vertical = VAnchor.TOP;
			offsetY = y;
		} else if (centerY >= screenHeight - screenHeight / 3) {
			vertical = VAnchor.BOTTOM;
			offsetY = screenHeight - boxHeight - y;
		} else {
			vertical = VAnchor.MIDDLE;
			offsetY = y - (screenHeight - boxHeight) / 2;
		}

		return new Placement(horizontal, vertical, offsetX, offsetY);
	}

	/** Begrenzt einen Wert auf [min, max]. Ist max kleiner als min, gewinnt min. */
	public static int clamp(int value, int min, int max) {
		if (max < min) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
