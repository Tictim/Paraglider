package datagen;

import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext.EntityTarget;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.api.ParagliderAPI;
import tictim.paraglider.contents.loot.*;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class LootModifierGen extends GlobalLootModifierProvider {
	public LootModifierGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, ParagliderAPI.MODID);
	}

	@Override protected void start() {
		var entities = registries.lookupOrThrow(Registries.ENTITY_TYPE);

		add("totw_reworked/chest", new ParagliderLoot(
				lootCondition(LootTableIdCondition.builder(totwReworkedId("tower_chest"))),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				false
		));
		add("totw_reworked/ocean_chest", new ParagliderLoot(
				lootCondition(LootTableIdCondition.builder(totwReworkedId("ocean_tower_chest"))),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				true
		));

		add("wither", new VesselLoot(
				lootCondition(
						LootItemEntityPropertyCondition.hasProperties(EntityTarget.THIS,
								EntityPredicate.Builder.entity().of(entities, EntityTypes.WITHER)),
						LootItemKilledByPlayerCondition.killedByPlayer(),
						ParagliderLootConditions.WITHER_DROPS_VESSEL.builder()
				),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				1
		));

		add("elder_guardian", new SpiritOrbLoot(
				lootCondition(
						LootItemEntityPropertyCondition.hasProperties(EntityTarget.THIS,
								EntityPredicate.Builder.entity().of(entities, EntityTypes.ELDER_GUARDIAN)),
						LootItemKilledByPlayerCondition.killedByPlayer(),
						ParagliderLootConditions.ELDER_GUARDIAN_DROPS_SPIRIT_ORB.builder()
				),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				1
		));

		addSpiritOrbItemModifier("spawner", new ConfigurableSpiritOrbLoot(
				lootCondition(MatchBlock.blockMatches(BuiltInRegistries.BLOCK, Blocks.SPAWNER)),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				ConfigurableSpiritOrbLoot.Type.SPAWNER
		));

		addSpiritOrbItemModifier("trial_reward", new ConfigurableSpiritOrbLoot(
				lootCondition(LootTableIdCondition.builder(BuiltInLootTables.TRIAL_CHAMBERS_REWARD.identifier())),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				ConfigurableSpiritOrbLoot.Type.TRIAL
		));

		addSpiritOrbItemModifier("ominous_trial_reward", new ConfigurableSpiritOrbLoot(
				lootCondition(LootTableIdCondition.builder(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_OMINOUS.identifier())),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				ConfigurableSpiritOrbLoot.Type.OMINOUS_TRIAL
		));

		addChestSpiritOrbItemModifier("underwater_ruin_big", .25f);
		addChestSpiritOrbItemModifier("underwater_ruin_small", .25f);
		addChestSpiritOrbItemModifier("jungle_temple", .66f);
		addChestSpiritOrbItemModifier("desert_pyramid", .25f);
		addChestSpiritOrbItemModifier("bastion_other");
		addChestSpiritOrbItemModifier("bastion_bridge");
		addChestSpiritOrbItemModifier("bastion_treasure");
		addChestSpiritOrbItemModifier("bastion_hoglin_stable");
		addChestSpiritOrbItemModifier("stronghold_corridor", .5f);
		addChestSpiritOrbItemModifier("stronghold_crossing", .5f);
		addChestSpiritOrbItemModifier("stronghold_library");
		addChestSpiritOrbItemModifier("nether_bridge", .5f);
		addChestSpiritOrbItemModifier("buried_treasure");
		addChestSpiritOrbItemModifier("woodland_mansion");
		addChestSpiritOrbItemModifier("ancient_city");
	}

	private void addChestSpiritOrbItemModifier(String chestLootTableName, float chance, ICondition... conditions) {
		addSpiritOrbItemModifier(chestLootTableName, new SpiritOrbLoot(
				lootCondition(
						ParagliderLootConditions.SPIRIT_ORB_LOOTS.builder(),
						LootTableIdCondition.builder(Identifier.withDefaultNamespace("chests/" + chestLootTableName)),
						LootItemRandomChanceCondition.randomChance(chance)
				),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				1
		), conditions);
	}

	private void addChestSpiritOrbItemModifier(String chestLootTableName, ICondition... conditions) {
		addSpiritOrbItemModifier(chestLootTableName, new SpiritOrbLoot(
				lootCondition(
						ParagliderLootConditions.SPIRIT_ORB_LOOTS.builder(),
						LootTableIdCondition.builder(Identifier.withDefaultNamespace("chests/" + chestLootTableName))
				),
				IGlobalLootModifier.DEFAULT_PRIORITY,
				1
		), conditions);
	}

	private void addSpiritOrbItemModifier(String modifier, IGlobalLootModifier instance, ICondition... conditions) {
		add("spirit_orbs/" + modifier, instance, conditions);
	}

	private static Identifier totwReworkedId(String path) {
		return Identifier.fromNamespaceAndPath("totw_reworked", path);
	}

	private static Optional<Holder<LootItemCondition>> lootCondition(LootItemCondition.Builder... terms) {
		return switch (terms.length) {
			case 0 -> Optional.empty();
			case 1 -> Optional.of(Holder.direct(terms[0].build()));
			default -> Optional.of(Holder.direct(AllOfCondition.allOf(terms).build()));
		};
	}
}
