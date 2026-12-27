package com.armaninyow.dibs.util;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class PoiClaimHelper {

	/** Takes the POI ticket at exactly this position. Does nothing if it is already taken. */
	public static void claim(ServerWorld world, BlockPos pos) {
		world.getPointOfInterestStorage().getPosition(type -> true, (type, p) -> p.equals(pos), pos, 1);
	}
}
