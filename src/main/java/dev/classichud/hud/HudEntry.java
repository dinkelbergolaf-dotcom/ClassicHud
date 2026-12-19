package dev.classichud.hud;

/** Alle Zeilen, die die Mod anzeigen kann, in der Reihenfolge der Standard-Anordnung. */
public enum HudEntry {
	COORDS("coords"),
	NETHER_COORDS("nether_coords"),
	OVERWORLD_COORDS("overworld_coords"),
	FPS("fps"),
	PING("ping"),
	FACING("facing"),
	PITCH("pitch");

	private final String id;

	HudEntry(String id) {
		this.id = id;
	}

	/** Schlüssel in der Konfigurationsdatei. */
	public String id() {
		return this.id;
	}

	/** Übersetzungsschlüssel für den Schalter im Optionsmenü. */
	public String optionKey() {
		return "classichud.option." + this.id;
	}
}
