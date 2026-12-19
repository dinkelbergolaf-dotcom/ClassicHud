package dev.classichud;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.classichud.gui.ClassicHudConfigScreen;

/** Fügt in Mod Menu den "Konfigurieren"-Knopf für Classic HUD hinzu. */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return ClassicHudConfigScreen::new;
	}
}
