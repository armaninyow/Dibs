package com.armaninyow.dibs.client;

import com.armaninyow.dibs.config.DibsConfig;
import com.armaninyow.dibs.util.BedHelper;
import com.armaninyow.dibs.util.WorkstationHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class BlockGlowRenderer {

	private static final int FULL_BRIGHT = 0x00F000F0;
	private static final int GLOW_COLOR = 0xFFFFFFFF;

	private static final Map<BlockPos, Long> glowing = new HashMap<>();
	private static ClientLevel glowLevel = null;

	public static void glow(BlockPos pos) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		if (level != glowLevel) {
			glowing.clear();
			glowLevel = level;
		}
		long end = System.currentTimeMillis() + DibsConfig.INSTANCE.glowDurationSeconds * 1000L;
		glowing.put(pos.immutable(), end);
	}

	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, Vec3 camera) {
		if (glowing.isEmpty()) return;

		Minecraft client = Minecraft.getInstance();
		if (client.level != glowLevel) {
			glowing.clear();
			return;
		}

		BlockModelResolver resolver = new BlockModelResolver(client.getModelManager());
		long now = System.currentTimeMillis();

		Iterator<Map.Entry<BlockPos, Long>> iterator = glowing.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, Long> entry = iterator.next();
			if (now > entry.getValue()) {
				iterator.remove();
				continue;
			}

			BlockPos pos = entry.getKey();
			BlockState state = glowLevel.getBlockState(pos);

			if (BedHelper.isBedBlock(state.getBlock())) {
				// A bed is two blocks, so outline both halves
				Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
				BlockPos otherPos = pos.relative(BedHelper.isBedHead(state) ? facing.getOpposite() : facing);
				BlockState otherState = glowLevel.getBlockState(otherPos);

				outline(resolver, poseStack, collector, camera, pos, state);
				if (BedHelper.isBedBlock(otherState.getBlock())) {
					outline(resolver, poseStack, collector, camera, otherPos, otherState);
				}
			} else if (WorkstationHelper.isWorkstationBlock(state.getBlock())) {
				outline(resolver, poseStack, collector, camera, pos, state);
			}
		}
	}

	private static void outline(BlockModelResolver resolver, PoseStack poseStack, SubmitNodeCollector collector,
								Vec3 camera, BlockPos pos, BlockState state) {
		BlockModelRenderState model = new BlockModelRenderState();
		resolver.update(model, state, BlockDisplayContext.create());

		poseStack.pushPose();
		poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
		model.submitOnlyOutline(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, GLOW_COLOR);
		poseStack.popPose();
	}
}