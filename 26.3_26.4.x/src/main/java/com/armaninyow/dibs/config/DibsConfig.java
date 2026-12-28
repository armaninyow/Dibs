package com.armaninyow.dibs.config;

import com.armaninyow.dibs.Dibs;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class DibsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final File CONFIG_FILE = FabricLoader.getInstance()
			.getConfigDir()
			.resolve("dibs.json")
			.toFile();

	public int particleDurationSeconds = 2;
	public int glowDurationSeconds = 5;
	public int blockBrokenParticleSeconds = 5;
	public int villagerDeathParticleSeconds = 5;

	public static DibsConfig INSTANCE = new DibsConfig();

	public static void load() {
		if (CONFIG_FILE.exists()) {
			try (FileReader reader = new FileReader(CONFIG_FILE)) {
				INSTANCE = GSON.fromJson(reader, DibsConfig.class);
				Dibs.LOGGER.info("Config loaded successfully!");
			} catch (IOException e) {
				Dibs.LOGGER.error("Failed to load config, using defaults", e);
			}
		} else {
			save();
		}
	}

	public static void save() {
		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(INSTANCE, writer);
			Dibs.LOGGER.info("Config saved successfully!");
		} catch (IOException e) {
			Dibs.LOGGER.error("Failed to save config", e);
		}
	}
}