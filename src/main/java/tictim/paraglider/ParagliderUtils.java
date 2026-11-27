package tictim.paraglider;

import com.mojang.math.OctahedralGroup;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.api.ParagliderAPI;
import tictim.paraglider.api.ParagliderItemCapability;
import tictim.paraglider.api.stamina.Stamina;
import tictim.paraglider.config.FeatureCfg;
import tictim.paraglider.contents.Contents;
import tictim.paraglider.contents.ParagliderTags;
import tictim.paraglider.impl.movement.PlayerMovementValues;
import tictim.paraglider.impl.movement.PlayerStateConnectionMap;
import tictim.paraglider.impl.movement.PlayerStateMap;

import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@NullMarked
public final class ParagliderUtils {
	private ParagliderUtils() {}

	public static final Random DIALOG_RNG = new Random();
	public static final Random PARTICLE_RNG = new Random();

	/**
	 * Give {@code stack} to {@code player}. If there's no more room left, the item will be dropped in the world as
	 * entity. Accounts for ItemStacks with count more than its maximum stack size.
	 *
	 * @param player   Who will receive the item
	 * @param template Template for the item to be given
	 * @see net.minecraft.world.entity.player.Inventory#placeItemBackInInventory(ItemStack, boolean)
	 */
	public static void giveItem(Player player, ItemStackTemplate template) {
		giveItem(player, template.item().value(), template.count(), template.components());
	}

	public static void giveItem(Player player, Item item, int count) {
		giveItem(player, item, count, DataComponentPatch.EMPTY);
	}

	public static void giveItem(Player player, Item item, int count, DataComponentPatch components) {
		if (player.level().isClientSide()) return;
		ItemStack stack = ItemStack.EMPTY;

		while (count > 0) {
			if (stack.isEmpty()) {
				stack = createItem(item, Math.min(item.getDefaultMaxStackSize(), count), components);
			}

			int slot = player.getInventory().getSlotWithRemainingSpace(stack);
			if (slot == -1) slot = player.getInventory().getFreeSlot();

			if (slot == -1) {
				while (!stack.isEmpty()) {
					ItemEntity itemEntity = new ItemEntity(player.level(),
							player.getX(),
							player.getY(.5),
							player.getZ(),
							stack.split(stack.getMaxStackSize()));
					itemEntity.setPickUpDelay(40);
					itemEntity.setDeltaMovement(0, 0, 0);
					player.level().addFreshEntity(itemEntity);
				}
				break;
			}

			int splitCount = stack.getMaxStackSize() - player.getInventory().getItem(slot).getCount();
			count -= splitCount;

			ItemStack splitStack = stack.split(splitCount);
			if (player.getInventory().add(slot, splitStack)) {
				if (player instanceof ServerPlayer serverPlayer) {
					serverPlayer.connection.send(
							new ClientboundContainerSetSlotPacket(-2, 0, slot, player.getInventory().getItem(slot)));
				}
			} else {
				ParagliderMod.LOGGER.warn("Failed to give item {} to player {}, at inv. slot {}", splitStack, player.getPlainTextName(), slot);
			}
		}
	}

	private static ItemStack createItem(Item item, int count, DataComponentPatch components) {
		@SuppressWarnings("deprecation") // there's no (ItemLike, int, DataComponentPatch) ctor :/
		ItemStack result = new ItemStack(item.asItem().builtInRegistryHolder(), count, components);
		Optional<DataResult.Error<ItemStack>> error = ItemStack.validateStrict(result).error();

		if (error.isPresent()) {
			ParagliderMod.LOGGER.warn("Can't create item stack with properties {} * {} [{}], error: {}",
					item, count, components, error.get().message());
			return ItemStack.EMPTY;
		}

		return result;
	}

	/**
	 * Returns Heart Container, Stamina Vessel or nothing based on config value.
	 */
	public static @Nullable Item getAppropriateVessel() {
		FeatureCfg cfg = FeatureCfg.get();
		return cfg.enableHeartContainers() ? Contents.get().heartContainer() :
				cfg.enableStaminaVessels() ? Contents.get().staminaVessel() :
						null;
	}

	private static final AttributeModifier EXHAUSTION = new AttributeModifier(
			ParagliderAPI.id("exhaustion"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

	public static void addExhaustion(LivingEntity entity) {
		AttributeInstance attr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
		if (attr == null || attr.getModifier(EXHAUSTION.id()) != null) return;
		attr.addTransientModifier(EXHAUSTION);
	}

	public static void removeExhaustion(LivingEntity entity) {
		AttributeInstance attr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
		if (attr == null) return;
		attr.removeModifier(EXHAUSTION.id());
	}

	private static final AttributeModifier NO_FLIGHT = new AttributeModifier(
			ParagliderAPI.id("no_flight"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

	public static void addFlyingBan(LivingEntity entity) {
		AttributeInstance attr = entity.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
		if (attr == null || attr.getModifier(NO_FLIGHT.id()) != null) return;
		attr.addTransientModifier(NO_FLIGHT);
	}

	public static void removeFlyingBan(LivingEntity entity) {
		AttributeInstance attr = entity.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
		if (attr == null) return;
		attr.removeModifier(NO_FLIGHT.id());
	}

	@SuppressWarnings("UnusedReturnValue")
	public static boolean giveAdvancement(ServerPlayer player,
	                                      Identifier advancementName,
	                                      String criterion) {
		PlayerAdvancements advancements = player.getAdvancements();
		ServerAdvancementManager advancementManager = player.level().getServer().getAdvancements();
		AdvancementHolder advancement = advancementManager.get(advancementName);
		return advancement != null && advancements.award(advancement, criterion);
	}

	/**
	 * Tries to calculate item consumption for ingredient
	 *
	 * @param ingredient   Quantified ingredient
	 * @param inventory    Inventory
	 * @param consumptions Inventory index to consumption count, will be modified by this method
	 * @return Whether it is possible to consume given amount of ingredient from the inventory
	 */
	public static boolean calculateConsumption(SizedIngredient ingredient,
	                                           Container inventory,
	                                           Int2IntOpenHashMap consumptions) {
		int amountLeft = ingredient.count();
		for (int i = 0; amountLeft > 0 && i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			int consumption = consumptions.get(i);
			// already consumed entirety of the stack, or not a valid input
			if (consumption >= stack.getCount() || !ingredient.ingredient().test(stack)) continue;
			int amountToConsume = Math.min(amountLeft, stack.getCount() - consumption);
			amountLeft -= amountToConsume;
			consumptions.put(i, consumption + amountToConsume);
		}
		return amountLeft <= 0;
	}

	/**
	 * Milliseconds. I'm too lazy to type out nanoTime()/1000000 10 times ok
	 *
	 * @return Milliseconds
	 */
	public static long ms() {
		return System.nanoTime() / 1_000_000;
	}

	public static void printPlayerStates(PlayerStateMap stateMap, PlayerStateConnectionMap connectionMap) {
		ParagliderMod.LOGGER.debug("All Player States: {} entries{}",
				stateMap.states().size(),
				stateMap.states().values().stream()
						.map(s -> "\n  " + s.id() + " : staminaDelta=" + s.staminaDelta() +
								", recoveryDelay=" + s.recoveryDelay() +
								(s.flags().isEmpty() ? "" : ", flags=[" + s.flags().stream()
										.map(Object::toString)
										.collect(Collectors.joining(", ")) + "]"))
						.collect(Collectors.joining()));

		StringBuilder stb = new StringBuilder("All Player State Connections: ")
				.append(connectionMap.connections().size()).append(" entries");

		for (var e : connectionMap.connections().entrySet()) {
			stb.append("\n  ").append(e.getKey());
			for (PlayerStateConnectionMap.Connection c : e.getValue().connections()) {
				stb.append("\n    -> ").append(c.state());
			}
			if (e.getValue().fallback() != null) {
				stb.append("\n    fallback: ").append(e.getValue().fallback());
			}
			stb.append('\n');
		}

		ParagliderMod.LOGGER.debug(stb.toString());
	}

	public static boolean canBreatheUnderwater(Player player) {
		// effect-based water breathing grants passive stamina gen
		if (MobEffectUtil.hasWaterBreathing(player)) return true;

		// check if player can actually drown
		var canDrown = player.getFluidInteraction().isInFluidMatching(player,
				(p, f, _) -> p.canDrownInFluidType(f));
		if (!canDrown) return true;

		// the actual breathing effect is only applied when bubble column is at the eye position
		// the logic extends check to below to make stalling on water surface with bubble column
		// a more reliable method of stamina replenishment
		Level level = player.level();
		BlockPos eyePos = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
		if (level.getBlockState(eyePos).is(Blocks.BUBBLE_COLUMN) ||
				level.getBlockState(eyePos.below()).is(Blocks.BUBBLE_COLUMN) ||
				level.getBlockState(eyePos.below(2)).is(Blocks.BUBBLE_COLUMN)) return true;

		// otherwise check for equipment, only when they are not depleted of air
		if (player.getAirSupply() > 0) {
			ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
			if (!head.isEmpty()) {
				if (head.getItem() == Items.TURTLE_HELMET) return true;

				var respiration = player.registryAccess().
						lookupOrThrow(Registries.ENCHANTMENT)
						.getOrThrow(Enchantments.RESPIRATION);
				if (head.getEnchantmentLevel(respiration) > 0) return true;
			}

			// TODO custom equipment checks via plugin or something?
		}

		return false;
	}

	public static ParagliderItemCapability getCaps(ItemStack stack) {
		var p = stack.getCapability(ParagliderItemCapability.CAPABILITY);
		return p != null ? p : ParagliderItemCapability.defaultImpl();
	}

	public static int countIngredient(Player player, Ingredient ingredient) {
		int count = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty() || !ingredient.test(stack)) continue;
			count += stack.getCount();
		}
		return count;
	}

	public static double refreshAttribute(Player player, Holder<Attribute> attribute, double value, Identifier id) {
		AttributeInstance attrib = player.getAttribute(attribute);
		if (attrib == null) return 0;

		AttributeModifier prev = attrib.getModifier(id);
		if (prev != null) attrib.removeModifier(prev);
		if (value != 0) {
			attrib.addPermanentModifier(new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE));
		}

		return value - (prev != null ? prev.amount() : 0);
	}

	public static void playParagliderDeploySound(Player player) {
		player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS,
				1.0f, .85f);
	}

	private static final ThreadLocal<Object2ByteLinkedOpenHashMap<BlockState>> blockStatePassThroughCache = ThreadLocal.withInitial(() -> {
		var m = new Object2ByteLinkedOpenHashMap<BlockState>(200) {
			@Override protected void rehash(int newN) {}
		};
		m.defaultReturnValue((byte)127);
		return m;
	});

	// based on FlowingFluid#canPassThroughWall
	@SuppressWarnings("deprecation")
	public static boolean windCanPassThrough(Level level, BlockPos pos, BlockState state) {
		if (state.is(ParagliderTags.Blocks.WIND_CAN_PASS_THROUGH)) return true;
		if (!state.blocksMotion()) return true; // deprecated, but seems like it's still being used around
		VoxelShape shape = state.getCollisionShape(level, pos);
		if (shape == Shapes.block()) return false;
		if (shape == Shapes.empty()) return true;

		var cache = state.getBlock().hasDynamicShape() ? null : blockStatePassThroughCache.get();
		if (cache != null) {
			byte b = cache.getAndMoveToFirst(state);
			if (b != 127) return b != 0;
		}

		VoxelShape invert = Shapes.rotate(shape, OctahedralGroup.INVERT_Y);
		boolean canPassThrough = !(Shapes.mergedFaceOccludes(shape, invert, Direction.UP) ||
				Shapes.mergedFaceOccludes(invert, shape, Direction.UP));

		if (cache != null) {
			if (cache.size() == 200) cache.removeLastByte();
			cache.putAndMoveToFirst(state, (byte)(canPassThrough ? 1 : 0));
		}

		return canPassThrough;
	}

	public static boolean holdingUsableParaglider(Player player) {
		ItemStack stack = player.getMainHandItem();
		return stack.is(ParagliderTags.PARAGLIDERS) && ParagliderUtils.getCaps(stack).canDoParagliding(player, stack);
	}

	public static boolean renderStaminaWheel(@Nullable Player player) {
		if (ParagliderClientMod.instance().removeStaminaWheel()) return false;
		if (player != null && !Stamina.get(player).renderStaminaWheel()) return false;

		return true;
	}

	public static void applyParagliderItemCooldown(Player player) {
		player.getCooldowns().addCooldown(
				ParagliderAPI.PARAGLIDER_COOLDOWN_GROUP,
				PlayerMovementValues.PARAGLIDER_ITEM_COOLDOWN);
	}

	public static SlotDisplay stackDisplay(ItemStack stack) {
		return new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(stack));
	}
}
