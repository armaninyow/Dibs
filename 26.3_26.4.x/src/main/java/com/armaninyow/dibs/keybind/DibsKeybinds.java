package com.armaninyow.dibs.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class DibsKeybinds {
	public static KeyMapping LOCATE_OWNER_KEY;

	public static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("dibs", "keybinds")
		);
		LOCATE_OWNER_KEY = new KeyMapping(
				"key.dibs.locate_owner",
				InputConstants.KEY_V,
				category
		);
	}
}