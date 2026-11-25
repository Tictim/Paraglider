package datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import tictim.paraglider.api.ParagliderAPI;
import tictim.paraglider.contents.Contents;
import tictim.paraglider.contents.ParagliderAdvancements;
import tictim.paraglider.contents.ParagliderTags;

import java.util.Optional;

import static net.minecraft.advancements.Advancement.Builder.advancement;
import static net.minecraft.advancements.predicates.ItemPredicate.Builder.item;
import static net.minecraft.advancements.triggers.InventoryChangeTrigger.TriggerInstance.hasItems;
import static tictim.paraglider.api.ParagliderAPI.MODID;

public class AdvancementGen extends AdvancementSubProvider {
	private final Optional<HolderLookup<Item>> items;

	protected AdvancementGen(BootstrapContext<Advancement> output) {
		super(output);
		this.items = output.holderLookup(Registries.ITEM);
	}

	@Override public void generate() {
		Contents contents = Contents.get();

		AdvancementHolder root = advancement().rootDisplay(contents.paraglider(),
						Component.translatable("advancement.paraglider"),
						Component.translatable("advancement.paraglider" + ".desc"),
						ParagliderAPI.id("gui/advancement_background"),
						AdvancementType.TASK,
						false,
						false,
						false)
				.addCriterion("crafting_table", hasItems(Blocks.CRAFTING_TABLE))
				.save(this.output, MODID + ":root");

		AdvancementHolder paraglider = advancement().display(contents.paraglider(),
						Component.translatable("advancement.paraglider.paraglider"),
						Component.translatable("advancement.paraglider.paraglider" + ".desc"),
						AdvancementType.GOAL,
						true,
						true,
						false)
				.parent(root)
				.addCriterion("paraglider", hasItems(item().of(items.orElseThrow(), ParagliderTags.PARAGLIDERS).build()))
				.save(this.output, MODID + ":paraglider");

		AdvancementHolder prayToTheGoddess = advancement().display(contents.goddessStatueItem(),
						Component.translatable("advancement.paraglider.pray_to_the_goddess"),
						Component.translatable("advancement.paraglider.pray_to_the_goddess" + ".desc"),
						AdvancementType.GOAL,
						true,
						true,
						false)
				.parent(root)
				.addCriterion("bargain", impossibleCriterion())
				.save(this.output, ParagliderAdvancements.PRAY_TO_THE_GODDESS.toString());

		AdvancementHolder statuesBargain = advancement().display(contents.hornedStatueItem(),
						Component.translatable("advancement.paraglider.statues_bargain"),
						Component.translatable("advancement.paraglider.statues_bargain" + ".desc"),
						AdvancementType.GOAL,
						true,
						true,
						false)
				.parent(root)
				.addCriterion("bargain", impossibleCriterion())
				.save(this.output, ParagliderAdvancements.STATUES_BARGAIN.toString());

		AdvancementHolder allVessels = advancement().display(contents.heartContainer(),
						Component.translatable("advancement.paraglider.all_vessels"),
						Component.translatable("advancement.paraglider.all_vessels" + ".desc"),
						AdvancementType.CHALLENGE,
						true,
						true,
						false)
				.parent(root)
				.addCriterion("code_triggered", impossibleCriterion())
				.save(this.output, ParagliderAdvancements.ALL_VESSELS.toString());
	}

	private static Criterion<?> impossibleCriterion() {
		return CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance());
	}
}
