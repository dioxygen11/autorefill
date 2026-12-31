package ham.autofill.client;

public final class AutoRefillConfig {
	public static final boolean ACTIONBAR_ENABLED = true;
	public static final boolean SOUND_ENABLED = true;
	public static final boolean DURABILITY_WARNING_ENABLED = true;
	public static final int DURABILITY_WARNING_PERCENT = 10;
	public static final int DURABILITY_WARNING_REMAINING = 15;
	public static final int DURABILITY_WARNING_MAX_WIDTH = 220;

	// Sound uses Minecraft's UI sound category, so it follows the vanilla UI volume slider.
	public static final AutoRefillSoundOption SOUND = AutoRefillSoundOption.EXPERIENCE_ORB_PICKUP;
	public static final float SOUND_VOLUME = 0.3F;
	public static final float SOUND_PITCH = 1.2F;

	private AutoRefillConfig() {
	}
}
