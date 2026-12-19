package dev.classichud.config;

/** Einstellungen einer einzelnen Anzeige-Zeile. */
public final class ElementConfig {
	/** Standardabstand zum Rand: 2 Pixel, genau wie beim F3-Bildschirm. */
	public static final int DEFAULT_OFFSET = 2;

	private static final int MAX_OFFSET = 10_000;

	/** Ob die Zeile angezeigt wird. */
	public boolean enabled = true;

	/**
	 * false: Die Zeile steht automatisch in der Spalte oben links, lückenlos untereinander.
	 * true: Die Zeile sitzt an der selbst gewählten Position (Anker + Abstand).
	 */
	public boolean custom = false;

	public HAnchor horizontal = HAnchor.LEFT;
	public VAnchor vertical = VAnchor.TOP;

	/** Abstand zum Anker in Pixeln (bei CENTER/MIDDLE: Verschiebung aus der Mitte). */
	public int x = DEFAULT_OFFSET;
	public int y = DEFAULT_OFFSET;

	/** Setzt nur die Position zurück, "enabled" bleibt unverändert. */
	public void resetPosition() {
		this.custom = false;
		this.horizontal = HAnchor.LEFT;
		this.vertical = VAnchor.TOP;
		this.x = DEFAULT_OFFSET;
		this.y = DEFAULT_OFFSET;
	}

	/** Repariert Werte, die in einer von Hand bearbeiteten Datei fehlen oder unsinnig sind. */
	void sanitize() {
		if (this.horizontal == null) {
			this.horizontal = HAnchor.LEFT;
		}
		if (this.vertical == null) {
			this.vertical = VAnchor.TOP;
		}
		this.x = Math.max(-MAX_OFFSET, Math.min(MAX_OFFSET, this.x));
		this.y = Math.max(-MAX_OFFSET, Math.min(MAX_OFFSET, this.y));
	}
}
