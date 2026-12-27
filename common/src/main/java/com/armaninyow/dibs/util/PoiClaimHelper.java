package com.armaninyow.dibs.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class PoiClaimHelper {

	public static void claim(ServerLevel world, BlockPos pos) {
		world.getPoiManager().take(type -> true, (Holder<PoiType> type, BlockPos p) -> p.equals(pos), pos, 1);
	}
}
