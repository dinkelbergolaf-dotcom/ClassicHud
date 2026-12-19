package dev.classichud.gui;

import dev.classichud.config.ElementConfig;
import dev.classichud.config.HudConfig;
import dev.classichud.hud.HudEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Ein/Aus-Schalter für alle Zeilen und für den Stil, im Aussehen der normalen Minecraft-Optionen. */
public class HudOptionsScreen extends OptionsSubScreen {
	private static final Component ON = Component.translatable("classichud.option.on");
	private static final Component OFF = Component.translatable("classichud.option.off");

	public HudOptionsScreen(Screen previous) {
		super(previous, Minecraft.getInstance().options, Component.translatable("classichud.displays.title"));
	}

	@Override
	protected void addOptions() {
		if (this.list == null) {
			return;
		}

		HudConfig config = HudConfig.get();
		List<OptionInstance<?>> options = new ArrayList<>();

		for (HudEntry entry : HudEntry.values()) {
			ElementConfig element = config.element(entry);
			options.add(toggle(entry.optionKey(), element.enabled, value -> element.enabled = value));
		}
		options.add(toggle("classichud.option.dimension_aware", config.dimensionAware,
				value -> config.dimensionAware = value));
		options.add(toggle("classichud.option.background", config.background,
				value -> config.background = value));
		options.add(toggle("classichud.option.shadow", config.shadow,
				value -> config.shadow = value));
		options.add(toggle("classichud.option.hide_debug", config.hideWithDebugScreen,
				value -> config.hideWithDebugScreen = value));

		this.list.addSmall(options.toArray(OptionInstance[]::new));
	}

	@Override
	public void removed() {
		super.removed();
		HudConfig.save();
	}

	private static OptionInstance<Boolean> toggle(String captionKey, boolean initial, Consumer<Boolean> setter) {
		return new OptionInstance<>(
				captionKey,
				OptionInstance.noTooltip(),
				(caption, value) -> value ? ON : OFF,
				OptionInstance.BOOLEAN_VALUES,
				initial,
				setter);
	}
}
