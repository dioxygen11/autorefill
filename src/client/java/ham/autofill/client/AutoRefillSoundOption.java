package ham.autofill.client;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum AutoRefillSoundOption {
	EXPERIENCE_ORB_PICKUP("experience_orb_pickup", "Experience Orb", SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP),
	ITEM_PICKUP("item_pickup", "Item Pickup", SoundEvents.ENTITY_ITEM_PICKUP),
	PLAYER_LEVELUP("player_levelup", "Player Level Up", SoundEvents.ENTITY_PLAYER_LEVELUP),
	AMETHYST_CHIME("amethyst_chime", "Amethyst Chime", SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME),
	BUNDLE_INSERT("bundle_insert", "Bundle Insert", SoundEvents.ITEM_BUNDLE_INSERT);

	private final String id;
	private final String label;
	private final SoundEvent sound;

	AutoRefillSoundOption(String id, String label, SoundEvent sound) {
		this.id = id;
		this.label = label;
		this.sound = sound;
	}

	public String id() {
		return id;
	}

	public String label() {
		return label;
	}

	public SoundEvent sound() {
		return sound;
	}
}
