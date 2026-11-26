package datagen.test;

import datagen.Datagen;
import datagen.builder.WindSourceBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.wind.WindSource;

@NullMarked
public class TestWindSourceGen {
	public static void run(BootstrapContext<WindSource> bootstrap) {
		new WindSourceBuilder()
				.blocks(Blocks.MAGMA_BLOCK)
				.height(3)
				.save(bootstrap, Datagen.testId("test/magma"));

		new WindSourceBuilder()
				.blocks(Blocks.LAVA)
				.blocks(Blocks.LAVA_CAULDRON)
				.height(5)
				.save(bootstrap, Datagen.testId("test/lava"));

		new WindSourceBuilder()
				.blocks(Blocks.GLOWSTONE)
				.height(1)
				.save(bootstrap, Datagen.testId("test/glowstone"));
	}
}
