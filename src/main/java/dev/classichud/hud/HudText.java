package dev.classichud.hud;

/** Baut den Text jeder Zeile. Die eigentliche Übersetzung wird von außen hineingereicht. */
public final class HudText {
	@FunctionalInterface
	public interface Translator {
		String translate(String key, Object... args);
	}

	private HudText() {
	}

	public static String line(HudEntry entry, HudSnapshot snapshot, Translator translator) {
		return switch (entry) {
			case COORDS -> translator.translate("classichud.hud.coords",
					HudMath.block(snapshot.x()), HudMath.block(snapshot.y()), HudMath.block(snapshot.z()));
			case NETHER_COORDS -> translator.translate("classichud.hud.nether",
					HudMath.toNether(snapshot.x()), HudMath.block(snapshot.y()), HudMath.toNether(snapshot.z()));
			case OVERWORLD_COORDS -> translator.translate("classichud.hud.overworld",
					HudMath.toOverworld(snapshot.x()), HudMath.block(snapshot.y()), HudMath.toOverworld(snapshot.z()));
			case FPS -> translator.translate("classichud.hud.fps", snapshot.fps());
			case PING -> snapshot.ping() >= 0
					? translator.translate("classichud.hud.ping", snapshot.ping())
					: translator.translate("classichud.hud.ping.unknown");
			case FACING -> {
				int index = HudMath.compassIndex(snapshot.yaw());
				yield translator.translate("classichud.hud.facing",
						translator.translate("classichud.dir." + HudMath.directionKey(index)),
						HudMath.axes(index));
			}
			case PITCH -> translator.translate("classichud.hud.pitch", HudMath.formatPitch(snapshot.pitch()));
		};
	}
}
