package datagen;

import datagen.builder.WindSourceBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.wind.WindSource;

import static tictim.paraglider.api.ParagliderAPI.id;

@NullMarked
public class WindSourceGen {
	public static void run(BootstrapContext<WindSource> bootstrap) {
		new WindSourceBuilder()
				.blocks(Blocks.FIRE, Blocks.SOUL_FIRE)
				.save(bootstrap, id("fire"));

		new WindSourceBuilder()
				.blockStates(p ->
								p.property(CampfireBlock.LIT, true),
						Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE)
				.save(bootstrap, id("campfire"));
	}
}
