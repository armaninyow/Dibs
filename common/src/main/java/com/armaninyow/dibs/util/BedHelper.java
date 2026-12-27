package com.armaninyow.dibs.util;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class BedHelper {

	public static boolean isBedItem(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		if (!(item instanceof BlockItem blockItem)) {
			return false;
		}
		return blockItem.getBlock() instanceof BedBlock;
	}

	public static boolean isBedBlock(Block block) {
		return block instanceof BedBlock;
	}

	public static boolean isBedHead(BlockState state) {
		if (!(state.getBlock() instanceof BedBlock)) {
			return false;
		}
		return state.get(Properties.BED_PART) == BedPart.HEAD;
	}

	public static BlockPos findHeadPos(WorldView world, BlockPos placedAt) {
		BlockState state = world.getBlockState(placedAt);
		if (isBedHead(state)) {
			return placedAt;
		}
		if (state.getBlock() instanceof BedBlock) {
			return placedAt.offset(state.get(Properties.HORIZONTAL_FACING));
		}
		return placedAt;
	}
}