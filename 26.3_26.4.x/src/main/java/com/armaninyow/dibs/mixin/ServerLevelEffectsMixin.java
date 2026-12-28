package com.armaninyow.dibs.mixin;

import com.armaninyow.dibs.util.ParticleEffects;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerLevelEffectsMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void dibs_tickEffects(CallbackInfo ci) {
		ParticleEffects.tick((ServerLevel) (Object) this);
	}
}