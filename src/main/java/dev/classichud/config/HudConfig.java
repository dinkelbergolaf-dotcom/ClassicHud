package dev.classichud.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.classichud.hud.HudEntry;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Die gesamte Konfiguration. Sie liegt als gut lesbare JSON-Datei in
 * {@code config/classichud.json} und kann auch von Hand bearbeitet werden.
 */
public final class HudConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("classichud");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static HudConfig instance = new HudConfig();

	/** Halbtransparenter grauer Hintergrund hinter jeder Zeile (wie bei F3). */
	public boolean background = true;

	/** Schatten unter dem Text. F3 zeichnet ohne Schatten. */
	public boolean shadow = false;

	/** Blendet alle Zeilen aus, solange der F3-Bildschirm offen ist. */
	public boolean hideWithDebugScreen = true;

	/** NC nur in der Overworld und OC nur im Nether anzeigen. */
	public boolean dimensionAware = true;

	/** Einstellungen je Zeile, Schlüssel ist {@link HudEntry#id()}. */
	public Map<String, ElementConfig> elements = new LinkedHashMap<>();

	public HudConfig() {
		this.sanitize();
	}

	public static HudConfig get() {
		return instance;
	}

	/** Liefert die Einstellungen einer Zeile und legt sie bei Bedarf mit Standardwerten an. */
	public ElementConfig element(HudEntry entry) {
		ElementConfig element = this.elements.get(entry.id());
		if (element == null) {
			element = new ElementConfig();
			this.elements.put(entry.id(), element);
		}
		return element;
	}

	/** Setzt die Position aller Zeilen zurück. Welche Zeilen eingeschaltet sind, bleibt erhalten. */
	public void resetPositions() {
		for (HudEntry entry : HudEntry.values()) {
			this.element(entry).resetPosition();
		}
	}

	public static void load() {
		loadFrom(configFile());
	}

	public static void save() {
		saveTo(configFile());
	}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve("classichud.json");
	}

	/** Lädt die Konfiguration. Bei einer kaputten Datei wird sie beiseitegelegt und neu begonnen. */
	public static void loadFrom(Path file) {
		HudConfig loaded = null;
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				loaded = GSON.fromJson(reader, HudConfig.class);
			} catch (IOException | RuntimeException e) {
				LOGGER.error("Could not read {}, starting with default settings", file, e);
				moveAside(file);
			}
		}
		instance = loaded != null ? loaded : new HudConfig();
		instance.sanitize();
		// Schreibt fehlende Werte mit Standardwerten zurück, damit die Datei vollständig ist.
		saveTo(file);
	}

	public static void saveTo(Path file) {
		try {
			Path parent = file.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Path temp = file.resolveSibling(file.getFileName() + ".tmp");
			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
			try {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Could not save {}", file, e);
		}
	}

	private static void moveAside(Path file) {
		try {
			Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.warn("Could not move the broken config file aside", e);
		}
	}

	private void sanitize() {
		if (this.elements == null) {
			this.elements = new LinkedHashMap<>();
		}
		for (HudEntry entry : HudEntry.values()) {
			this.element(entry).sanitize();
		}
	}
}
