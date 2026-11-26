package tictim.paraglider.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import tictim.paraglider.ParagliderUtils;
import tictim.paraglider.client.render.InGameStaminaWheelRenderer;
import tictim.paraglider.client.screen.DisableStaminaRender;
import tictim.paraglider.client.settings.ParagliderClientSettings;
import tictim.paraglider.client.settings.StaminaWheelPosition;

public final class ParagliderGuiLayers {
	private ParagliderGuiLayers() {}

	public static void staminaWheel(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null ||
				mc.gui.screen() instanceof DisableStaminaRender ||
				!ParagliderUtils.renderStaminaWheel(mc.player)) return;

		ParagliderClientSettings settings = ParagliderClientSettings.get();
		StaminaWheelPosition pos = settings.staminaWheelPosition();
		int x = (int)Math.floor(pos.x(graphics.guiWidth()));
		int y = (int)Math.floor(pos.y(graphics.guiHeight()));

		InGameStaminaWheelRenderer.get().staminaWheel(graphics, x, y,
				deltaTracker.getGameTimeDeltaPartialTick(false),
				settings.extraWheelAttachment());
	}
}
