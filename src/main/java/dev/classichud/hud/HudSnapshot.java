package dev.classichud.hud;

/**
 * Alle Messwerte, die für die Zeilen gebraucht werden, zu einem Zeitpunkt.
 * Eigener Typ, damit die Textlogik ohne Minecraft getestet werden kann.
 *
 * @param ping Latenz in Millisekunden, oder -1 wenn sie nicht bekannt ist
 */
public record HudSnapshot(
		double x,
		double y,
		double z,
		float yaw,
		float pitch,
		int fps,
		int ping,
		HudDimension dimension) {

	/** Beispielwerte für den Positionseditor, wenn gerade keine Welt geladen ist. */
	public static HudSnapshot sample() {
		return new HudSnapshot(128.5, 64.0, -256.5, 135.0f, 12.34f, 60, 25, HudDimension.OVERWORLD);
	}
}
