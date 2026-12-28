package com.armaninyow.dibs.mixin;

import com.armaninyow.dibs.data.VillagerBindingData;
import com.armaninyow.dibs.util.BedHelper;
import com.armaninyow.dibs.util.ParticleEffects;
import com.armaninyow.dibs.util.WorkstationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BlockBreakMixin {

	@Inject(method = "playerWillDestroy", at = @At("HEAD"))
	private void onBlockBroken(Level world, BlockPos pos, BlockState state, Player player, CallbackInfoReturnable<BlockState> cir) {
		if (!(world instanceof ServerLevel serverLevel)) return;

		VillagerBindingData data = VillagerBindingData.get(world);
		if (data == null) return;

		if (WorkstationHelper.isWorkstationBlock(state.getBlock())) {
			ParticleEffects.blockBroken(serverLevel, data.getVillagerForBlock(pos));
			data.unbindBlock(pos);
			return;
		}

		if (BedHelper.isBedBlock(state.getBlock())) {
			BlockPos headPos = BedHelper.isBedHead(state) ? pos : BedHelper.findHeadPos(world, pos);
			ParticleEffects.blockBroken(serverLevel, data.getBedVillager(headPos));
			data.unbindBedBlock(headPos);
		}
	}
}