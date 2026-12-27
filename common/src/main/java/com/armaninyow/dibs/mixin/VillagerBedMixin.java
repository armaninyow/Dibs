package com.armaninyow.dibs.mixin;

import com.armaninyow.dibs.data.VillagerBindingData;
import com.armaninyow.dibs.network.NetworkHandler;
import com.armaninyow.dibs.util.BedHelper;
import com.armaninyow.dibs.util.PoiClaimHelper;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.UUID;

@Mixin(VillagerEntity.class)
public class VillagerBedMixin {

	private int dibs_bedTickCounter = 0;

	@SuppressWarnings("deprecation")
	@Inject(method = "tick", at = @At("HEAD"))
	private void onTickBedHead(CallbackInfo ci) {
		VillagerEntity villager = (VillagerEntity) (Object) this;
		World w = ((EntityAccessor) (Object) this).getDibsWorld();

		if (!(w instanceof ServerWorld world)) {
			return;
		}

		VillagerBindingData data = VillagerBindingData.get(world);
		if (data == null) {
			return;
		}

		UUID myUuid = villager.getUuid();

		Optional<GlobalPos> homeOpt = villager.getBrain().getOptionalMemory(MemoryModuleType.HOME);
		if (homeOpt.isPresent()) {
			BlockPos homePos = homeOpt.get().pos();
			UUID bedOwner = data.getBedVillager(homePos);
			if (bedOwner != null && !bedOwner.equals(myUuid)) {
				villager.releaseTicketFor(MemoryModuleType.HOME);
				villager.getBrain().forget(MemoryModuleType.HOME);
				NetworkHandler.sendWrongClaimant(world, myUuid, true);
				return;
			}
		}

		Optional<BlockPos> nearestBedOpt = villager.getBrain().getOptionalMemory(MemoryModuleType.NEAREST_BED);
		if (nearestBedOpt.isPresent()) {
			BlockPos bedPos = nearestBedOpt.get();
			UUID bedOwner = data.getBedVillager(bedPos);
			if (bedOwner != null && !bedOwner.equals(myUuid)) {
				villager.getBrain().forget(MemoryModuleType.NEAREST_BED);
				NetworkHandler.sendWrongClaimant(world, myUuid, true);
				return;
			}
		}

		if (++dibs_bedTickCounter % 20 != 0) {
			return;
		}

		BlockPos boundBed = data.getBedForVillager(myUuid);
		if (boundBed == null || !world.isChunkLoaded(boundBed)) return;

		if (!BedHelper.isBedBlock(world.getBlockState(boundBed).getBlock())) {
			data.unbindBed(myUuid);
			return;
		}

		GlobalPos boundHome = GlobalPos.create(world.getRegistryKey(), boundBed);
		if (homeOpt.isEmpty() || !homeOpt.get().equals(boundHome)) {
			villager.releaseTicketFor(MemoryModuleType.HOME);
			villager.getBrain().remember(MemoryModuleType.HOME, boundHome);
		}
		PoiClaimHelper.claim(world, boundBed);
	}
}