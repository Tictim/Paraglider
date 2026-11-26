package datagen;

import datagen.test.TestRecipeGen;
import datagen.test.TestWindSourceGen;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import tictim.paraglider.ParagliderMod;
import tictim.paraglider.contents.BargainTypeRegistry;
import tictim.paraglider.wind.WindSourceRegistry;

import static tictim.paraglider.api.ParagliderAPI.MODID;

@EventBusSubscriber(modid = MODID)
public class Datagen {
	public static final String TEST_NAMESPACE = "paraglider_test";

	@SubscribeEvent
	public static void gatherData(GatherDataEvent.Client event) {
		event.createProvider(ModelGen::new);

		event.createBlockAndItemTags(BlockTagGen::new, ItemTagGen::new);
		event.createProvider(BiomeTagGen::new);
		event.createProvider(LootModifierGen::new);
	}

	@SubscribeEvent
	public static void gatherDataRegistry(GatherDataRegistryEntriesEvent event) {
		event.gatherFor(MODID)
				.advancement(AdvancementGen::new)
				.recipe(RecipeGen::new)
				.lootTable(new LootTableProvider.SubProviderEntry(BlockLootTableGen::new, LootContextParamSets.BLOCK))
				.add(Registries.STRUCTURE, DatapackEntryGen.StructureGen::register)
				.add(Registries.STRUCTURE_SET, DatapackEntryGen.StructureSetGen::register)
				.add(Registries.TEMPLATE_POOL, DatapackEntryGen.TemplatePoolGen::register)
				.add(WindSourceRegistry.REGISTRY_KEY, WindSourceGen::run)
				.add(BargainTypeRegistry.REGISTRY_KEY, BargainTypeGen::run);

		String paragliderTestDatagen = System.getenv("PARAGLIDER_TEST_DATAGEN");
		if (paragliderTestDatagen != null && !paragliderTestDatagen.isEmpty()) {
			ParagliderMod.LOGGER.info("Generating test datagen");
			event.gatherFor(TEST_NAMESPACE)
					.recipe(TestRecipeGen::new)
					.add(WindSourceRegistry.REGISTRY_KEY, TestWindSourceGen::run);
		}
	}

	public static Identifier testId(String path) {
		return Identifier.fromNamespaceAndPath(TEST_NAMESPACE, path);
	}
}
