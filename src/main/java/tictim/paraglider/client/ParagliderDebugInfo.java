package tictim.paraglider.client;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import tictim.paraglider.api.ParagliderAPI;
import tictim.paraglider.api.movement.Movement;
import tictim.paraglider.api.movement.ParagliderPlayerStates;
import tictim.paraglider.api.movement.PlayerState;
import tictim.paraglider.api.stamina.Stamina;
import tictim.paraglider.api.vessel.VesselContainer;
import tictim.paraglider.client.render.EffectTimer;
import tictim.paraglider.impl.movement.ClientPlayerMovement;
import tictim.paraglider.wind.WindLogic;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public final class ParagliderDebugInfo {
	private ParagliderDebugInfo() {}

	public static final Identifier MOVEMENT = ParagliderAPI.id("movement");
	public static final Identifier VESSELS = ParagliderAPI.id("vessels");
	public static final Identifier STAMINA_WHEEL = ParagliderAPI.id("stamina_wheel");

	private static final DecimalFormat D1 = new DecimalFormat("0.0");
	private static final DecimalFormat D2 = new DecimalFormat("0.00");
	private static final DecimalFormat PERCENTAGE_SIGNED = new DecimalFormat("+#.#%;-#.#%");

	private static final List<StaminaWheelAnimDebugData> staminaWheelAnims = new ArrayList<>();
	private static int staminaWheelAnimCount;
	private static final FloatList staminaWheelStops = new FloatArrayList();
	private static final IntList staminaWheelStopColors = new IntArrayList();

	public static void movement(DebugScreenDisplayer displayer,
	                            @Nullable Level serverOrClientLevel,
	                            @Nullable LevelChunk clientChunk,
	                            @Nullable LevelChunk serverChunk) {
		collectDebugText(displayer, MOVEMENT, (p, list) -> {
			Movement movement = Movement.get(p);
			Stamina stamina = Stamina.get(p);

			PlayerState state = movement.state();
			double staminaDelta = movement.staminaDelta();

			list.add("State: " + state.id());
			list.add(movement.recoveryDelay() + " Recovery Delay");

			String staminaText = (stamina.isDepleted() ? ChatFormatting.RED : "") + "Stamina: " +
					D1.format(stamina.stamina()) + " / " + D1.format(stamina.maxStamina());
			if (stamina.extraStamina() > 0) {
				staminaText += " + " + stamina.extraStamina();
			}
			list.add(staminaText);

			StringBuilder stb = new StringBuilder().append("Stamina Delta: ");
			stb.append(D1.format(staminaDelta));

			double baseStaminaDelta = state.staminaDelta();
			if (baseStaminaDelta != staminaDelta) {
				double diff = (staminaDelta - baseStaminaDelta) / baseStaminaDelta;
				stb.append(" (").append(PERCENTAGE_SIGNED.format(diff)).append(")");
			}

			if (movement instanceof ClientPlayerMovement cpm) {
				double efficiency = cpm.staminaEfficiency();
				if (efficiency != 0) stb.append(" E: ").append(D2.format(efficiency));
			}

			list.add(stb.toString());

			list.add("Recovery Delay: " + state.recoveryDelay());
			if (state.hasFlag(ParagliderPlayerStates.Flags.ASCENDING)) {
				list.add("Wind height above: " + D2.format(WindLogic.getWindAbove(p.level(), p.getBoundingBox())));
			}

			if (!state.flags().isEmpty()) {
				list.add("");
				list.add("State flags:");
				for (var c : state.flags()) {
					list.add("- " + c);
				}
			}
		});
	}

	public static void vessels(DebugScreenDisplayer displayer,
	                           @Nullable Level serverOrClientLevel,
	                           @Nullable LevelChunk clientChunk,
	                           @Nullable LevelChunk serverChunk) {
		collectDebugText(displayer, VESSELS, (p, list) -> {
			VesselContainer vessels = VesselContainer.get(p);
			list.add(vessels.staminaVessel() + " Stamina Vessels, " + vessels.heartContainer() + " Heart Containers");
		});
	}

	public static void staminaWheel(DebugScreenDisplayer displayer,
	                                @Nullable Level serverOrClientLevel,
	                                @Nullable LevelChunk clientChunk,
	                                @Nullable LevelChunk serverChunk) {
		collectDebugText(displayer, STAMINA_WHEEL, (p, list) -> {
			if (!staminaWheelAnims.isEmpty()) {
				list.add("Animations:");
				for (var a : staminaWheelAnims) {
					list.add("- " + a.name + ": " + (a.active ? "active " + a.activeDuration : "inactive"));
				}
			}

			if (!staminaWheelStops.isEmpty()) {
				if (!list.isEmpty()) list.add("");

				list.add("Wheel stops:");
				for (int i = 0; i < staminaWheelStops.size(); i++) {
					float stop = staminaWheelStops.getFloat(i);
					int color = staminaWheelStopColors.getInt(i);
					list.add("- " + D2.format(stop) + ": " + String.format("#%08X", color));
				}
			}

			resetStaminaWheelDebugData();
		});
	}

	public static void pushStaminaWheelAnim(String name, EffectTimer anim) {
		StaminaWheelAnimDebugData data;
		if (staminaWheelAnims.size() > staminaWheelAnimCount) {
			data = staminaWheelAnims.get(staminaWheelAnimCount);
		} else {
			data = new StaminaWheelAnimDebugData();
			staminaWheelAnims.add(data);
		}

		data.name = name;
		data.active = anim.isActive();
		data.activeDuration = anim.activeDuration();

		staminaWheelAnimCount++;
	}

	public static void pushStaminaWheelStop(float point, int color) {
		staminaWheelStops.add(point);
		staminaWheelStopColors.add(color);
	}

	public static void resetStaminaWheelDebugData() {
		staminaWheelAnimCount = 0;
		staminaWheelStops.clear();
		staminaWheelStopColors.clear();
	}

	private static void collectDebugText(DebugScreenDisplayer displayer,
	                                     Identifier group,
	                                     BiConsumer<Player, List<String>> collector) {
		Minecraft mc = Minecraft.getInstance();
		Player p = mc.player;
		if (p == null) return;

		List<String> list = new ArrayList<>();
		collector.accept(p, list);
		displayer.addToGroup(group, list);
	}

	private static class StaminaWheelAnimDebugData {
		String name;
		boolean active;
		long activeDuration;
	}
}
