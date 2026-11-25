package datagen;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.contents.Contents;

import java.util.Set;

@NullMarked
public class BlockLootTableGen extends BlockLootSubProvider {
	public BlockLootTableGen(LootTableSubProvider.Context context) {
		super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
	}

	@Override protected void generate() {
		Contents contents = Contents.get();
		dropSelf(contents.goddessStatue());
		dropSelf(contents.goronGoddessStatue());
		dropSelf(contents.kakarikoGoddessStatue());
		dropSelf(contents.ritoGoddessStatue());
		dropSelf(contents.hornedStatue());
	}

	@Override protected Iterable<Block> getKnownBlocks() {
		return Contents.get().blocks.getEntries().stream()
				.map(h -> (Block)h.get())
				.toList();
	}
}
