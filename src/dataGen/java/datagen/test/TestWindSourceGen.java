package datagen.test;

import datagen.builder.WindSourceBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.wind.WindSource;

import static tictim.paraglider.api.ParagliderAPI.id;

@NullMarked
public class TestWindSourceGen {
	public static void run(BootstrapContext<WindSource> bootstrap) {
		new WindSourceBuilder()
				.blocks(Blocks.MAGMA_BLOCK)
				.height(3)
				.save(bootstrap, id("test/magma"));

		new WindSourceBuilder()
				.blocks(Blocks.LAVA)
				.blocks(Blocks.LAVA_CAULDRON)
				.height(5)
				.save(bootstrap, id("test/lava"));

		new WindSourceBuilder()
				.blocks(Blocks.GLOWSTONE)
				.height(1)
				.save(bootstrap, id("test/glowstone"));
	}
}
