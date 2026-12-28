package com.armaninyow.dibs.util;

import com.armaninyow.dibs.config.DibsConfig;
import com.armaninyow.dibs.data.VillagerBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class ParticleEffects {

	private static final int INTERVAL_TICKS = 4;

	private static class Effect {
		final ServerLevel level;
		final SimpleParticleType particle;
		final Supplier<Vec3> position;
		final int count;
		final double spread;
		final int durationTicks;
		int age = 0;

		Effect(ServerLevel level, SimpleParticleType particle, Supplier<Vec3> position,
			   int count, double spread, int seconds) {
			this.level = level;
			this.particle = particle;
			this.position = position;
			this.count = count;
			this.spread = spread;
			this.durationTicks = seconds * 20;
		}
	}

	private static final List<Effect> ACTIVE = new ArrayList<>();

	public static void bindingRitual(ServerLevel level, Villager villager) {
		onEntity(level, villager, ParticleTypes.WAX_OFF, DibsConfig.INSTANCE.particleDurationSeconds);
	}

	public static void blockBroken(ServerLevel level, UUID ownerUuid) {
		if (ownerUuid == null) return;
		Entity owner = level.getEntity(ownerUuid);
		if (owner == null) return;
		onEntity(level, owner, ParticleTypes.WITCH, DibsConfig.INSTANCE.blockBrokenParticleSeconds);
	}

	public static void villagerDied(ServerLevel deathLevel, UUID uuid) {
		// The bindings may be in another dimension than the one the villager died in
		for (ServerLevel level : deathLevel.getServer().getAllLevels()) {
			VillagerBindingData data = VillagerBindingData.get(level);
			if (data == null) continue;

			BlockPos workstation = data.getBlockForVillager(uuid);
			if (workstation != null) {
				onBlock(level, Vec3.atCenterOf(workstation).add(0, 0.5, 0));
				data.unbindVillager(uuid);
			}

			BlockPos bed = data.getBedForVillager(uuid);
			if (bed != null) {
				onBlock(level, bedCenter(level, bed).add(0, 0.3, 0));
				data.unbindBed(uuid);
			}
		}
	}

	private static Vec3 bedCenter(ServerLevel level, BlockPos head) {
		Vec3 center = Vec3.atCenterOf(head);
		if (!level.isLoaded(head)) return center;
		BlockState state = level.getBlockState(head);
		if (!BedHelper.isBedBlock(state.getBlock())) return center;
		// Halfway between the head and the foot
		Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		return center.add(-facing.getStepX() * 0.5, 0, -facing.getStepZ() * 0.5);
	}

	private static void onEntity(ServerLevel level, Entity entity, SimpleParticleType particle, int seconds) {
		ACTIVE.add(new Effect(level, particle,
				() -> entity.isAlive() ? entity.position().add(0, 1.0, 0) : null,
				5, 0.5, seconds));
	}

	private static void onBlock(ServerLevel level, Vec3 pos) {
		ACTIVE.add(new Effect(level, ParticleTypes.SOUL, () -> pos,
				2, 0.3, DibsConfig.INSTANCE.villagerDeathParticleSeconds));
	}

	public static void tick(ServerLevel level) {
		Iterator<Effect> iterator = ACTIVE.iterator();
		while (iterator.hasNext()) {
			Effect effect = iterator.next();
			// Left over from a world that has since been closed
			if (effect.level.getServer() != level.getServer()) {
				iterator.remove();
				continue;
			}
			if (effect.level != level) continue;

			Vec3 pos = effect.position.get();
			if (pos == null || effect.age >= effect.durationTicks) {
				iterator.remove();
				continue;
			}
			if (effect.age++ % INTERVAL_TICKS == 0) {
				level.sendParticles(effect.particle, pos.x, pos.y, pos.z,
						effect.count, effect.spread, effect.spread, effect.spread, 0.0);
			}
		}
	}
}