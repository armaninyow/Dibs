package com.armaninyow.dibs.mixin;

import com.armaninyow.dibs.data.VillagerBindingData;
import com.armaninyow.dibs.util.ParticleEffects;
import com.armaninyow.dibs.util.WorkstationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public class VillagerEffectsMixin {

	private int dibs_effectTickCounter = 0;

	@Inject(method = "die", at = @At("HEAD"))
	private void dibs_onDeath(DamageSource source, CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		Level w = ((EntityAccessor) (Object) this).getDibsWorld();
		if (!(w instanceof ServerLevel world)) return;

		ParticleEffects.villagerDied(world, villager.getUUID());
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void dibs_checkWorkstation(CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		Level w = ((EntityAccessor) (Object) this).getDibsWorld();
		if (!(w instanceof ServerLevel world)) return;
		if (++dibs_effectTickCounter % 20 != 0) return;

		VillagerBindingData data = VillagerBindingData.get(world);
		if (data == null) return;

		BlockPos pos = data.getBlockForVillager(villager.getUUID());
		if (pos == null || !world.isLoaded(pos)) return;

		if (!WorkstationHelper.isWorkstationBlock(world.getBlockState(pos).getBlock())) {
			ParticleEffects.blockBroken(world, villager.getUUID());
			data.unbindVillager(villager.getUUID());
		}
	}
}