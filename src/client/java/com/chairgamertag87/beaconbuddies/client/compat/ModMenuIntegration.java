package com.chairgamertag87.beaconbuddies.client.compat;

import com.chairgamertag87.beaconbuddies.client.screen.BuddiesSettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return BuddiesSettingsScreen::new;
	}
}
