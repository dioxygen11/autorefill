package ham.autofill.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class AutoRefillController {
	private static final int HOTBAR_START = 0;
	private static final int HOTBAR_END = 9;
	private static final int MAIN_INVENTORY_START = 9;
	private static final int MAIN_INVENTORY_END = 36;
	private static final int INVENTORY_MENU_HOTBAR_START = 36;
	private static final int REFILL_COOLDOWN_TICKS = 2;
	private static final int TOOL_WARNING_INTERVAL_TICKS = 20;
	private static final int ACTIONBAR_HORIZONTAL_PADDING = 40;
	private static final EquipmentSlot[] DURABILITY_WARNING_SLOTS = {
			EquipmentSlot.MAINHAND,
			EquipmentSlot.OFFHAND,
			EquipmentSlot.HEAD,
			EquipmentSlot.CHEST,
			EquipmentSlot.LEGS,
			EquipmentSlot.FEET
	};

	private static ItemStack previousSelectedStack = ItemStack.EMPTY;
	private static ItemStack previousOffhandStack = ItemStack.EMPTY;
	private static int previousSelectedSlot = -1;
	private static int cooldownTicks = 0;
	private static int toolWarningTicks = 0;

	private AutoRefillController() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(AutoRefillController::onEndClientTick);
	}

	private static void onEndClientTick(MinecraftClient client) {
		if (client.player == null || client.interactionManager == null) {
			reset();
			return;
		}

		ClientPlayerEntity player = client.player;
		PlayerInventory inventory = player.getInventory();
		int selectedSlot = inventory.selectedSlot;
		ItemStack currentStack = inventory.getMainHandStack();
		ItemStack currentOffhandStack = player.getOffHandStack();

		if (cooldownTicks > 0) {
			cooldownTicks--;
		}

		if (toolWarningTicks > 0) {
			toolWarningTicks--;
		}

		if (client.currentScreen != null) {
			remember(selectedSlot, currentStack, currentOffhandStack);
			return;
		}

		if (cooldownTicks == 0 && shouldRefillOffhandTotem(previousOffhandStack, currentOffhandStack)) {
			RefillResult refillResult = tryRefillOffhandTotem(client, player, inventory, selectedSlot);

			if (refillResult != null) {
				cooldownTicks = REFILL_COOLDOWN_TICKS;
				notifyRefill(client, refillResult);
				remember(selectedSlot, inventory.getMainHandStack(), player.getOffHandStack());
				return;
			}
		}

		if (selectedSlot != previousSelectedSlot) {
			remember(selectedSlot, currentStack, currentOffhandStack);
			warnEquipmentDurability(client, player);
			return;
		}

		if (cooldownTicks == 0 && shouldRefill(previousSelectedStack, currentStack)) {
			RefillResult refillResult = tryRefillSelectedSlot(client, player, inventory, selectedSlot, previousSelectedStack);

			if (refillResult != null) {
				cooldownTicks = REFILL_COOLDOWN_TICKS;
				notifyRefill(client, refillResult);
				remember(selectedSlot, inventory.getMainHandStack(), player.getOffHandStack());
				return;
			}
		}

		warnEquipmentDurability(client, player);
		remember(selectedSlot, currentStack, currentOffhandStack);
	}

	private static boolean shouldRefillOffhandTotem(ItemStack beforeUse, ItemStack afterUse) {
		return beforeUse.isOf(Items.TOTEM_OF_UNDYING) && afterUse.isEmpty();
	}

	private static boolean shouldRefill(ItemStack beforeUse, ItemStack afterUse) {
		if (beforeUse.isEmpty()) {
			return false;
		}

		return afterUse.isEmpty() || isExpectedRemainder(beforeUse, afterUse);
	}

	private static boolean isExpectedRemainder(ItemStack beforeUse, ItemStack afterUse) {
		Item beforeItem = beforeUse.getItem();
		Item afterItem = afterUse.getItem();

		return isFilledBucket(beforeItem) && afterItem == Items.BUCKET
			|| isDrinkableBottle(beforeItem) && afterItem == Items.GLASS_BOTTLE;
	}

	private static boolean isFilledBucket(Item item) {
		return item == Items.LAVA_BUCKET
			|| item == Items.POWDER_SNOW_BUCKET
			|| item == Items.MILK_BUCKET
			|| item == Items.COD_BUCKET
			|| item == Items.SALMON_BUCKET
			|| item == Items.PUFFERFISH_BUCKET
			|| item == Items.TROPICAL_FISH_BUCKET
			|| item == Items.AXOLOTL_BUCKET
			|| item == Items.TADPOLE_BUCKET;
	}

	private static boolean isDrinkableBottle(Item item) {
		return item == Items.POTION || item == Items.HONEY_BOTTLE;
	}

	private static RefillResult tryRefillSelectedSlot(
		MinecraftClient client,
		ClientPlayerEntity player,
		PlayerInventory inventory,
		int selectedSlot,
		ItemStack wantedStack
	) {
		if (player.currentScreenHandler != player.playerScreenHandler || !player.currentScreenHandler.getCursorStack().isEmpty()) {
			return null;
		}

		int replacementInventorySlot = findReplacementSlot(inventory, selectedSlot, wantedStack);

		if (replacementInventorySlot == -1) {
			return null;
		}

		ItemStack replacementStack = inventory.getStack(replacementInventorySlot).copy();
		int replacementMenuSlot = inventorySlotToMenuSlot(replacementInventorySlot);
		client.interactionManager.clickSlot(
			player.playerScreenHandler.syncId,
			replacementMenuSlot,
			selectedSlot,
			SlotActionType.SWAP,
			player
		);
		return new RefillResult(replacementStack);
	}

	private static RefillResult tryRefillOffhandTotem(
		MinecraftClient client,
		ClientPlayerEntity player,
		PlayerInventory inventory,
		int selectedSlot
	) {
		if (player.currentScreenHandler != player.playerScreenHandler || !player.currentScreenHandler.getCursorStack().isEmpty()) {
			return null;
		}

		int replacementInventorySlot = findTotemSlot(inventory, selectedSlot);

		if (replacementInventorySlot == -1) {
			return null;
		}

		ItemStack replacementStack = inventory.getStack(replacementInventorySlot).copy();
		int replacementMenuSlot = inventorySlotToMenuSlot(replacementInventorySlot);
		client.interactionManager.clickSlot(
			player.playerScreenHandler.syncId,
			replacementMenuSlot,
			40,
			SlotActionType.SWAP,
			player
		);
		return new RefillResult(replacementStack);
	}

	private static void notifyRefill(MinecraftClient client, RefillResult refillResult) {
		if (AutoRefillConfig.ACTIONBAR_ENABLED) {
			MutableText message = Text.literal("")
					.append(
							Text.literal("Auto refill: ")
									.formatted(Formatting.GRAY)
					)
					.append(
							refillResult.stack.getName().copy()
									.formatted(Formatting.GREEN, Formatting.BOLD)
					)
					.append(
							Text.literal(" x" + refillResult.stack.getCount())
									.formatted(Formatting.GOLD, Formatting.ITALIC)
					);

			client.inGameHud.setOverlayMessage(message, false);
		}

		if (AutoRefillConfig.SOUND_ENABLED) {
			client.getSoundManager().play(PositionedSoundInstance.master(
				AutoRefillConfig.SOUND.sound(),
				AutoRefillConfig.SOUND_PITCH,
				AutoRefillConfig.SOUND_VOLUME
			));
		}
	}

	private static void warnEquipmentDurability(MinecraftClient client, ClientPlayerEntity player) {
		if (!AutoRefillConfig.DURABILITY_WARNING_ENABLED || !AutoRefillConfig.ACTIONBAR_ENABLED || toolWarningTicks > 0) {
			return;
		}

		List<DurabilityWarning> warnings = new ArrayList<>();

		for (EquipmentSlot slot : DURABILITY_WARNING_SLOTS) {
			addLowDurabilityWarning(warnings, player.getEquippedStack(slot));
		}

		if (warnings.isEmpty()) {
			return;
		}

		client.inGameHud.setOverlayMessage(createDurabilityWarningMessage(client, warnings), false);
		toolWarningTicks = TOOL_WARNING_INTERVAL_TICKS;
	}

	private static MutableText createDurabilityWarningMessage(MinecraftClient client, List<DurabilityWarning> warnings) {
		int screenLimitedWidth = client.getWindow().getScaledWidth() - ACTIONBAR_HORIZONTAL_PADDING;
		int maxWidth = Math.max(80, Math.min(AutoRefillConfig.DURABILITY_WARNING_MAX_WIDTH, screenLimitedWidth));

		for (int visibleWarnings = warnings.size(); visibleWarnings >= 0; visibleWarnings--) {
			MutableText message = buildDurabilityWarningMessage(warnings, visibleWarnings);

			if (client.textRenderer.getWidth(message) <= maxWidth) {
				return message;
			}
		}

		return buildDurabilityWarningMessage(warnings, 0);
	}

	private static MutableText buildDurabilityWarningMessage(List<DurabilityWarning> warnings, int visibleWarnings) {
		int hiddenWarnings = warnings.size() - visibleWarnings;
		MutableText message = Text.literal("")
				.append(
						Text.literal("Durability low: ")
								.formatted(Formatting.RED)
				);

		for (int i = 0; i < visibleWarnings; i++) {
			DurabilityWarning warning = warnings.get(i);

			if (i > 0) {
				message.append(Text.literal(" | ").formatted(Formatting.DARK_GRAY));
			}

			message.append(
					warning.stack.getName().copy()
							.formatted(Formatting.YELLOW, Formatting.BOLD)
			).append(
					Text.literal(" " + warning.remaining + "/" + warning.max)
							.formatted(Formatting.GOLD)
			);
		}

		if (hiddenWarnings > 0) {
			if (visibleWarnings > 0) {
				message.append(Text.literal(" | ").formatted(Formatting.DARK_GRAY));
			}

			message.append(
					Text.literal("... +" + hiddenWarnings + " more")
							.formatted(Formatting.GRAY, Formatting.ITALIC)
			);
		}

		return message;
	}

	private static void addLowDurabilityWarning(List<DurabilityWarning> warnings, ItemStack stack) {
		if (!stack.isDamageable()) {
			return;
		}

		int maxDamage = stack.getMaxDamage();

		if (maxDamage <= 0) {
			return;
		}

		int remainingDurability = maxDamage - stack.getDamage();
		int warningByPercent = (int) Math.ceil(maxDamage * (AutoRefillConfig.DURABILITY_WARNING_PERCENT / 100.0D));
		int warningAt = Math.max(AutoRefillConfig.DURABILITY_WARNING_REMAINING, warningByPercent);

		if (remainingDurability > warningAt) {
			return;
		}

		warnings.add(new DurabilityWarning(stack.copy(), remainingDurability, maxDamage));
	}

	private static int findReplacementSlot(PlayerInventory inventory, int selectedSlot, ItemStack wantedStack) {
		int mainInventorySlot = findMatchingSlot(inventory, wantedStack, MAIN_INVENTORY_START, MAIN_INVENTORY_END, selectedSlot);

		if (mainInventorySlot != -1) {
			return mainInventorySlot;
		}

		return findMatchingSlot(inventory, wantedStack, HOTBAR_START, HOTBAR_END, selectedSlot);
	}

	private static int findTotemSlot(PlayerInventory inventory, int selectedSlot) {
		int mainInventorySlot = findTotemSlot(inventory, MAIN_INVENTORY_START, MAIN_INVENTORY_END, selectedSlot);

		if (mainInventorySlot != -1) {
			return mainInventorySlot;
		}

		return findTotemSlot(inventory, HOTBAR_START, HOTBAR_END, selectedSlot);
	}

	private static int findTotemSlot(PlayerInventory inventory, int startInclusive, int endExclusive, int selectedSlot) {
		for (int slot = startInclusive; slot < endExclusive; slot++) {
			if (slot == selectedSlot) {
				continue;
			}

			if (inventory.getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
				return slot;
			}
		}

		return -1;
	}

	private static int findMatchingSlot(PlayerInventory inventory, ItemStack wantedStack, int startInclusive, int endExclusive, int selectedSlot) {
		for (int slot = startInclusive; slot < endExclusive; slot++) {
			if (slot == selectedSlot) {
				continue;
			}

			ItemStack candidate = inventory.getStack(slot);

			if (!candidate.isEmpty() && ItemStack.canCombine(candidate, wantedStack)) {
				return slot;
			}
		}

		return -1;
	}

	private static int inventorySlotToMenuSlot(int inventorySlot) {
		if (inventorySlot >= HOTBAR_START && inventorySlot < HOTBAR_END) {
			return INVENTORY_MENU_HOTBAR_START + inventorySlot;
		}

		return inventorySlot;
	}

	private static void remember(int selectedSlot, ItemStack selectedStack, ItemStack offhandStack) {
		previousSelectedSlot = selectedSlot;
		previousSelectedStack = selectedStack.copy();
		previousOffhandStack = offhandStack.copy();
	}

	private static void reset() {
		previousSelectedStack = ItemStack.EMPTY;
		previousOffhandStack = ItemStack.EMPTY;
		previousSelectedSlot = -1;
		cooldownTicks = 0;
		toolWarningTicks = 0;
	}

	private record RefillResult(ItemStack stack) {
	}

	private record DurabilityWarning(ItemStack stack, int remaining, int max) {
	}
}
