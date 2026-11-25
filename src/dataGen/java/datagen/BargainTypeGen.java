package datagen;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.api.bargain.BargainDialog;
import tictim.paraglider.api.bargain.BargainDialog.Dialog;
import tictim.paraglider.api.bargain.BargainType;
import tictim.paraglider.api.bargain.ParagliderBargainTypes;
import tictim.paraglider.contents.BargainTypeRegistry;

import java.util.List;

import static tictim.paraglider.api.bargain.ParagliderBargainTags.*;
import static tictim.paraglider.api.bargain.ParagliderFailReasons.*;

@NullMarked
public final class BargainTypeGen {
	public static void run(BootstrapContext<BargainType> bootstrap) {
		bootstrap.register(
				ResourceKey.create(BargainTypeRegistry.REGISTRY_KEY, ParagliderBargainTypes.GODDESS_STATUE),
				new BargainType(new BargainDialog(
						List.of(
								Dialog.create("bargain.dialog.goddess_statue.initial.0"),
								Dialog.create("bargain.dialog.goddess_statue.initial.1")
						),
						null,
						List.of(
								Dialog.create("bargain.dialog.goddess_statue.success.0"),
								Dialog.createForTag("bargain.dialog.goddess_statue.success.heart.0", GIVES_HEART_CONTAINER),
								Dialog.createForTag("bargain.dialog.goddess_statue.success.heart.1", GIVES_HEART_CONTAINER),
								Dialog.createForTag("bargain.dialog.goddess_statue.success.stamina.0", GIVES_STAMINA_VESSEL),
								Dialog.createForTag("bargain.dialog.goddess_statue.success.stamina.1", GIVES_STAMINA_VESSEL)
						),
						null,
						List.of(
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.not_enough_items.0", NOT_ENOUGH_ITEMS),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.not_enough_items.1", NOT_ENOUGH_ITEMS),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.not_enough_items.2", NOT_ENOUGH_ITEMS),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.full.0", HEART_FULL),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.heart_full.0", HEART_FULL),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.heart_full.1", HEART_FULL),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.full.0", STAMINA_FULL),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.stamina_full.0", STAMINA_FULL),
								Dialog.createForFailReason("bargain.dialog.goddess_statue.failure.stamina_full.1", STAMINA_FULL)
						),
						Dialog.create("bargain.dialog.goddess_statue.failure.fallback.0")
				))
		);

		bootstrap.register(
				ResourceKey.create(BargainTypeRegistry.REGISTRY_KEY, ParagliderBargainTypes.HORNED_STATUE),
				new BargainType(new BargainDialog(
						List.of(
								Dialog.create("bargain.dialog.horned_statue.initial.0"),
								Dialog.create("bargain.dialog.horned_statue.initial.1")
						),
						null,
						List.of(
								Dialog.create("bargain.dialog.horned_statue.success.0"),
								Dialog.create("bargain.dialog.horned_statue.success.1"),
								Dialog.createForTag("bargain.dialog.horned_statue.success.consumes_heart.0", CONSUMES_HEART_CONTAINER),
								Dialog.createForTag("bargain.dialog.horned_statue.success.consumes_heart.1", CONSUMES_HEART_CONTAINER),
								Dialog.createForTag("bargain.dialog.horned_statue.success.consumes_stamina.0", CONSUMES_STAMINA_VESSEL),
								Dialog.createForTag("bargain.dialog.horned_statue.success.consumes_stamina.1", CONSUMES_STAMINA_VESSEL)
						),
						null,
						List.of(
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_items.0", NOT_ENOUGH_ITEMS),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_heart.0", NOT_ENOUGH_HEARTS),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_heart.1", NOT_ENOUGH_HEARTS),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_stamina.0", NOT_ENOUGH_STAMINA),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_stamina.1", NOT_ENOUGH_STAMINA),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_essence.0", NOT_ENOUGH_ESSENCES),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.not_enough_essence.1", NOT_ENOUGH_ESSENCES),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.heart_full.0", HEART_FULL),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.stamina_full.0", STAMINA_FULL),
								Dialog.createForFailReason("bargain.dialog.horned_statue.failure.essence_full.0", ESSENCE_FULL)
						),
						Dialog.create("bargain.dialog.horned_statue.failure.fallback.0")
				))
		);
	}
}
