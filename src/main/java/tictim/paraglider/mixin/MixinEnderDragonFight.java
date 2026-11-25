package tictim.paraglider.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tictim.paraglider.ParagliderUtils;
import tictim.paraglider.config.Cfg;

@Mixin(EnderDragonFight.class)
public abstract class MixinEnderDragonFight {
	@Shadow @Final
	private ServerBossEvent dragonEvent;
	@Shadow @Final
	private ServerLevel level;

	@Shadow @Final
	private @Nullable BlockPos exitPortalLocation;

	@Inject(
			method = "setDragonKilled(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;)V",
			at = {
					@At(shift = Shift.AFTER, value = "FIELD", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;dragonKilled:Z", opcode = Opcodes.PUTFIELD)
			}
	)
	public void paraglider$awardVessel(EnderDragon entity, CallbackInfo info) {
		if (!Cfg.get().enderDragonDropsVessel()) return;

		Item item = ParagliderUtils.getAppropriateVessel();
		if (item == null) return;

		BlockPos exitPortalLocation = this.exitPortalLocation;

		boolean onPodium = Cfg.get().enderDragonVesselSpawnsOnPodium() && exitPortalLocation != null;
		BlockPos endPodium = onPodium ?
				this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, exitPortalLocation) :
				BlockPos.ZERO;

		for (ServerPlayer player : this.dragonEvent.getPlayers()) {
			ItemEntity itemEntity = new ItemEntity(this.level,
					onPodium ? endPodium.getX() + .5 : player.getX(),
					onPodium ? endPodium.getY() + 1 : player.getY() + 1,
					onPodium ? endPodium.getZ() + .5 : player.getZ(),
					new ItemStack(item));

			itemEntity.setTarget(player.getUUID());
			itemEntity.setPermanentlyInvulnerable(true);
			itemEntity.setExtendedLifetime();
			itemEntity.setNoGravity(true);
			itemEntity.setDeltaMovement(0, 0, 0);

			if (onPodium) itemEntity.setPickUpDelay(40);

			this.level.addFreshEntity(itemEntity);
		}
	}
}
