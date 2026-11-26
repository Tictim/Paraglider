package tictim.paraglider.client.render;

import it.unimi.dsi.fastutil.floats.Float2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NullMarked;
import tictim.paraglider.api.ParagliderAPI;
import tictim.paraglider.api.stamina.Stamina;
import tictim.paraglider.client.ParagliderDebugInfo;
import tictim.paraglider.client.render.state.StaminaWheelRenderState;
import tictim.paraglider.client.settings.ExtraWheelAttachment;

import java.text.DecimalFormat;

import static net.minecraft.util.ARGB.alpha;
import static tictim.paraglider.client.render.StaminaWheelConstants.*;

@NullMarked
public abstract class StaminaWheelRenderer {
	static final DecimalFormat DEBUG = new DecimalFormat("#.00");

	private static final Style SMALL_NUMBER_STYLE = Style.EMPTY.withFont(
			new FontDescription.Resource(ParagliderAPI.id("small_numbers")));
	private static final int FONT_HEIGHT = 7;

	protected final StaminaWheelState mainWheel = new StaminaWheelState();
	protected final StaminaWheelState extraWheel = new StaminaWheelState();

	private long debugVersionCache = -1;
	private boolean debug;


	/**
	 * Draw stamina wheel with center at (x, y).
	 */
	public void staminaWheel(GuiGraphicsExtractor graphics, float x, float y, float partialTicks,
	                         @Nullable ExtraWheelAttachment extraWheelAttachment) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return;
		this.debug = isDebugEnabled(player);

		if (this.debug) {
			ParagliderDebugInfo.resetStaminaWheelDebugData();
		}

		makeWheel(player, partialTicks);
		extract(graphics, x, y, this.debug, extraWheelAttachment);

		if (this.debug) {
			for (Float2IntMap.Entry e : this.mainWheel.segments().float2IntEntrySet()) {
				ParagliderDebugInfo.pushStaminaWheelStop(e.getFloatKey(), e.getIntValue());
			}
		}

		this.mainWheel.reset();
		this.extraWheel.reset();
	}

	protected boolean isDebugEnabled(Player player) {
		var debugEntries = Minecraft.getInstance().debugEntries;
		var version = debugEntries.getCurrentlyEnabledVersion();
		if (this.debugVersionCache == version) return this.debug;
		this.debugVersionCache = version;
		return debugEntries.isCurrentlyEnabled(ParagliderDebugInfo.STAMINA_WHEEL);
	}

	protected void debugAnim(String name, EffectTimer anim) {
		if (this.debug) ParagliderDebugInfo.pushStaminaWheelAnim(name, anim);
	}

	protected abstract void makeWheel(Player player, float partialTicks);

	protected void extract(GuiGraphicsExtractor graphics,
	                       float x, float y, boolean debug,
	                       @Nullable ExtraWheelAttachment extraWheelAttachment) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x, y, pose);

		wheels(graphics, extraWheelAttachment);

		pose.popMatrix();
	}

	protected void wheels(GuiGraphicsExtractor graphics, @Nullable ExtraWheelAttachment extraWheelAttachment) {
		StaminaWheelRenderState.drawMainWheel(graphics, this.mainWheel, this.debug);

		if (this.extraWheel.alpha() > 0 && this.extraWheel.stamina() > 0 && extraWheelAttachment != null) {
			Matrix3x2fStack pose = graphics.pose();

			int wheels = Math.min(3, (int)Math.ceil(toWheelPos(this.mainWheel.maxStamina())));
			boolean hasTwoExtraWheels = this.extraWheel.stamina() > Stamina.STAMINA_PER_WHEEL;

			pose.pushMatrix();
			pose.translate(
					extraWheelOffsetX(extraWheelAttachment, wheels, hasTwoExtraWheels, 0),
					extraWheelOffsetY(extraWheelAttachment, wheels, hasTwoExtraWheels, 0),
					pose);
			StaminaWheelRenderState.drawExtraWheel(graphics, this.extraWheel, 0, this.debug);
			pose.popMatrix();

			if (hasTwoExtraWheels) {
				pose.pushMatrix();
				pose.translate(
						extraWheelOffsetX(extraWheelAttachment, wheels, true, 1),
						extraWheelOffsetY(extraWheelAttachment, wheels, true, 1),
						pose);
				StaminaWheelRenderState.drawExtraWheel(graphics, this.extraWheel, 1, this.debug);
				pose.popMatrix();
			}
		}

		int color = this.mainWheel.indicatorColorWithAlpha();
		if (alpha(color) >= 4) {
			text(graphics, "+" + Math.max(1, (int)(Math.ceil(this.mainWheel.staminaWheelPos()) - 3)),
					false, WHEEL_RADIUS - 1, 1 - WHEEL_RADIUS, color);
		}

		if (this.extraWheel.stamina() > Stamina.STAMINA_PER_WHEEL * 2 && extraWheelAttachment != null) {
			color = this.extraWheel.indicatorColorWithAlpha();
			if (alpha(color) >= 4) {
				text(graphics, "+" + Math.max(1, (int)(Math.ceil(toWheelPos(this.extraWheel.stamina())) - 2)),
						true, 1 - WHEEL_RADIUS, 1 - WHEEL_RADIUS, color);
			}
		}
	}

	protected float extraWheelOffsetX(ExtraWheelAttachment extraWheelAttachment, int wheels, boolean hasTwoExtraWheels, int index) {
		final float extraWheelMargin = EXTRA_WHEEL_RADIUS * 2 + 2f;

		return switch (extraWheelAttachment) {
			case TOP, BOTTOM -> {
				if (!hasTwoExtraWheels) yield 0.0f;
				else yield (index == 0 ? .5f : -.5f) * extraWheelMargin;
			}
			case LEFT, RIGHT -> {
				float offset = -WHEEL_RADIUS - EXTRA_WHEEL_RADIUS - wheels - 0.5f;
				if (index == 1) offset -= extraWheelMargin;
				if (extraWheelAttachment == ExtraWheelAttachment.RIGHT) offset = -offset;
				yield offset;
			}
		};
	}

	protected float extraWheelOffsetY(ExtraWheelAttachment extraWheelAttachment, int wheels, boolean hasTwoExtraWheels, int index) {
		return switch (extraWheelAttachment) {
			case LEFT, RIGHT -> 0;
			case TOP, BOTTOM -> {
				float offset = -WHEEL_RADIUS - EXTRA_WHEEL_RADIUS - 1 - wheels;
				if (hasTwoExtraWheels) offset += 2;
				if (extraWheelAttachment == ExtraWheelAttachment.BOTTOM) offset = -offset;
				yield offset;
			}
		};
	}

	protected void text(GuiGraphicsExtractor graphics, String text, boolean alignRight,
	                    int x, int y, int color) {
		Font font = Minecraft.getInstance().font;
		var pose = graphics.pose();

		pose.pushMatrix();
		pose.translate(x, y, pose);
		pose.scale(.5f, .5f, pose);

		MutableComponent component = Component.literal(text).setStyle(SMALL_NUMBER_STYLE);
		graphics.text(font, component,
				alignRight ? -font.width(component) : 0, -FONT_HEIGHT / 2, color);

		pose.popMatrix();
	}

	public enum WheelLevel {
		FIRST,
		SECOND,
		THIRD,
		EXTRA_1,
		EXTRA_2;

		public boolean isExtra() {
			return this == EXTRA_1 || this == EXTRA_2;
		}

		public static WheelLevel mainWheel(int index) {
			return switch (index) {
				case 0 -> WheelLevel.FIRST;
				case 1 -> WheelLevel.SECOND;
				default -> WheelLevel.THIRD;
			};
		}
	}
}
