package dev.classichud;

import dev.classichud.config.HudConfig;
import dev.classichud.gui.PositionEditorScreen;
import dev.classichud.hud.HudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Einstiegspunkt: lädt die Konfiguration und hängt die Zeilen ins HUD ein. */
public final class ClassicHud implements ClientModInitializer {
	public static final String MOD_ID = "classichud";

	@Override
	public void onInitializeClient() {
		HudConfig.load();

		// Vor dem Chat einhängen: Der Chat bleibt lesbar, und F1 blendet die Zeilen
		// zusammen mit dem restlichen HUD aus.
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "info_lines"),
				ClassicHud::extractHud);
	}

	private static void extractHud(GuiGraphicsExtractor graphics) {
		// Der Positionseditor zeichnet die Zeilen selbst. Sonst würden sie doppelt erscheinen.
		if (Minecraft.getInstance().gui.screen() instanceof PositionEditorScreen) {
			return;
		}
		HudRenderer.render(graphics);
	}
}
