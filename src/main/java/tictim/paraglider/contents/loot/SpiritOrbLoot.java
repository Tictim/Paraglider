package tictim.paraglider.contents.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.config.FeatureCfg;
import tictim.paraglider.contents.Contents;

import java.util.Optional;

@NullMarked
public class SpiritOrbLoot extends LootModifier {
	public static final MapCodec<SpiritOrbLoot> CODEC = RecordCodecBuilder.mapCodec(b -> codecStart(b)
			.and(Codec.INT.fieldOf("count").forGetter(m -> m.count))
			.apply(b, SpiritOrbLoot::new));

	private final int count;

	public SpiritOrbLoot(Optional<Holder<LootItemCondition>> condition, int priority, int count) {
		super(condition, priority);
		this.count = count;
	}

	@Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
		if (FeatureCfg.get().enableSpiritOrbGens()) generatedLoot.add(new ItemStack(Contents.get().spiritOrb(), count));
		return generatedLoot;
	}

	@Override public MapCodec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}
}
