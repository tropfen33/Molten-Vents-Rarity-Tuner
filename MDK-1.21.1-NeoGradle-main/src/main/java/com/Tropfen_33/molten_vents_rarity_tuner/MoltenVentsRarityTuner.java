package com.Tropfen_33.molten_vents_rarity_tuner;

import com.Tropfen_33.molten_vents_rarity_tuner.config.VentsConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MoltenVentsRarityTuner.MOD_ID)
public class MoltenVentsRarityTuner {
	public static final String MOD_ID = "molten_vents_rarity_tuner";
	public static final Logger LOGGER = LoggerFactory.getLogger("MoltenVentsRarityTuner");

	public MoltenVentsRarityTuner(IEventBus modEventBus, ModContainer container) {
		container.registerConfig(ModConfig.Type.COMMON, VentsConfig.SPEC, "molten_vents_rarity_tuner-common.toml");
		modEventBus.addListener(VentsConfig::onConfigEvent);
	}
}
