package com.armaninyow.dibs.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import net.minecraft.network.chat.Component;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> YetAnotherConfigLib.createBuilder()
				.title(Component.translatable("config.dibs.title"))
				.category(ConfigCategory.createBuilder()
						.name(Component.translatable("config.dibs.category.general"))
						.option(Option.<Integer>createBuilder()
								.name(Component.translatable("config.dibs.option.binding_duration"))
								.description(OptionDescription.of(Component.translatable("config.dibs.option.binding_duration.desc")))
								.binding(
										2,
										() -> DibsConfig.INSTANCE.particleDurationSeconds,
										val -> DibsConfig.INSTANCE.particleDurationSeconds = val
								)
								.controller(opt -> IntegerFieldControllerBuilder.create(opt).min(1).max(60))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(Component.translatable("config.dibs.option.glow_duration"))
								.description(OptionDescription.of(Component.translatable("config.dibs.option.glow_duration.desc")))
								.binding(
										5,
										() -> DibsConfig.INSTANCE.glowDurationSeconds,
										val -> DibsConfig.INSTANCE.glowDurationSeconds = val
								)
								.controller(opt -> IntegerFieldControllerBuilder.create(opt).min(1).max(60))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(Component.translatable("config.dibs.option.block_broken_duration"))
								.description(OptionDescription.of(Component.translatable("config.dibs.option.block_broken_duration.desc")))
								.binding(
										5,
										() -> DibsConfig.INSTANCE.blockBrokenParticleSeconds,
										val -> DibsConfig.INSTANCE.blockBrokenParticleSeconds = val
								)
								.controller(opt -> IntegerFieldControllerBuilder.create(opt).min(1).max(60))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(Component.translatable("config.dibs.option.villager_death_duration"))
								.description(OptionDescription.of(Component.translatable("config.dibs.option.villager_death_duration.desc")))
								.binding(
										5,
										() -> DibsConfig.INSTANCE.villagerDeathParticleSeconds,
										val -> DibsConfig.INSTANCE.villagerDeathParticleSeconds = val
								)
								.controller(opt -> IntegerFieldControllerBuilder.create(opt).min(1).max(60))
								.build())
						.build())
				.save(DibsConfig::save)
				.build()
				.generateScreen(parent);
	}
}