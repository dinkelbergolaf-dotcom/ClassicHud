package dev.classichud.hud;

import java.util.Locale;

/** Reine Rechenlogik ohne Minecraft-Abhängigkeit, damit sie sich leicht testen lässt. */
public final class HudMath {
	/** Himmelsrichtungen im Uhrzeigersinn ab Norden. Übersetzt wird über "classichud.dir.&lt;key&gt;". */
	private static final String[] DIRECTION_KEYS = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};

	/** Wie sich die Koordinaten ändern, wenn man in die jeweilige Richtung läuft. */
	private static final String[] AXES = {"-Z", "+X -Z", "+X", "+X +Z", "+Z", "-X +Z", "-X", "-X -Z"};

	private HudMath() {
	}

	/** Block-Koordinate wie im F3-Bildschirm: immer abgerundet (auch bei negativen Werten). */
	public static int block(double value) {
		return (int) Math.floor(value);
	}

	/** Overworld nach Nether: Faktor 1/8, auf den Block abgerundet. */
	public static int toNether(double value) {
		return (int) Math.floor(value / 8.0);
	}

	/** Nether nach Overworld: Faktor 8, auf den Block abgerundet. */
	public static int toOverworld(double value) {
		return (int) Math.floor(value * 8.0);
	}

	/**
	 * Kompass-Peilung in Grad aus dem Minecraft-Gierwinkel: 0 = Norden, 90 = Osten,
	 * 180 = Süden, 270 = Westen. Minecraft zählt selbst anders (0 = Süden, 90 = Westen).
	 */
	public static double bearing(float yaw) {
		double bearing = (yaw + 180.0) % 360.0;
		return bearing < 0 ? bearing + 360.0 : bearing;
	}

	/** Index in die acht Himmelsrichtungen (0 = N, 1 = NO, 2 = O, ...). Jeder Sektor ist 45 Grad breit. */
	public static int compassIndex(float yaw) {
		double bearing = bearing(yaw);
		if (Double.isNaN(bearing)) {
			return 0;
		}
		return (int) Math.floor((bearing + 22.5) / 45.0) % 8;
	}

	public static String directionKey(int index) {
		return DIRECTION_KEYS[index];
	}

	/** Zum Beispiel "+X -Z" für Nordosten. */
	public static String axes(int index) {
		return AXES[index];
	}

	/** Neigung mit zwei Nachkommastellen und Punkt als Dezimaltrenner, ohne "-0.00". */
	public static String formatPitch(float pitch) {
		String text = String.format(Locale.ROOT, "%.2f", (double) pitch);
		return text.equals("-0.00") ? "0.00" : text;
	}

	/**
	 * Ob eine Zeile in der aktuellen Dimension angezeigt wird. Ist "dimensionAware" an, erscheint
	 * NC nur in der Overworld und OC nur im Nether. Alle anderen Zeilen sind immer sichtbar.
	 */
	public static boolean isVisible(HudEntry entry, HudDimension dimension, boolean dimensionAware) {
		if (!dimensionAware) {
			return true;
		}
		return switch (entry) {
			case NETHER_COORDS -> dimension == HudDimension.OVERWORLD;
			case OVERWORLD_COORDS -> dimension == HudDimension.NETHER;
			default -> true;
		};
	}
}
