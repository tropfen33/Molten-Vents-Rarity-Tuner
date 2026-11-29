package com.Tropfen_33.molten_vents_rarity_tuner.config;

import com.Tropfen_33.molten_vents_rarity_tuner.worldgen.PlacedFeatureRarity;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Create: Molten Vents spawn rarity. Only affects chunks generated AFTER the change.
 * All values are DISTANCE multipliers: 1 = unchanged, 2 = you have to search twice the distance to find one
 * (that is 1/4 as many vents), 0.5 = half the distance (4x as many vents), 0 = vent disabled.
 */
public final class VentsConfig {
	public static final ModConfigSpec SPEC;

	private static final List<String> VENT_ORES = List.of("asurine", "crimsite", "ochrum", "scorchia", "scoria", "veridium");
	private static final Map<String, ModConfigSpec.DoubleValue> VENT_DISTANCES = new LinkedHashMap<>();
	private static final ModConfigSpec.DoubleValue VENT_GLOBAL_DISTANCE;

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		VENT_GLOBAL_DISTANCE = builder
				.comment(
						"Distance multiplier for ALL molten_vents features, on top of the per-vent values below.",
						"1 = unchanged, 2 = twice the distance (1/4 as many vents), 0.5 = half the distance (4x as many), 0 = disabled.",
						"Only affects chunks generated AFTER the change.")
				.defineInRange("globalDistanceMultiplier", 1.0, 0.0, Double.MAX_VALUE);

		builder.comment("Distance multiplier per vent. Multiplied with globalDistanceMultiplier.").push("perVent");
		for (String ore : VENT_ORES) {
			String land = ore + "_vent";
			String water = "aquatic_" + ore + "_vent";
			VENT_DISTANCES.put(land, builder
					.comment("Distance multiplier for molten_vents:" + land)
					.defineInRange(land, 1.0, 0.0, Double.MAX_VALUE));
			VENT_DISTANCES.put(water, builder
					.comment("Distance multiplier for molten_vents:" + water)
					.defineInRange(water, 1.0, 0.0, Double.MAX_VALUE));
		}
		builder.pop();

		SPEC = builder.build();
	}

	private VentsConfig() {
	}

	public static void onConfigEvent(ModConfigEvent event) {
		if (event.getConfig().getSpec() == SPEC) {
			PlacedFeatureRarity.clearCache();
		}
	}

	public static boolean isLoaded() {
		return SPEC.isLoaded();
	}

	/**
	 * Density ratio for a placed feature compared to its built-in rarity: 1.0 = unchanged,
	 * 0.25 = a quarter as many (distance x2), 4.0 = four times as many (distance x0.5).
	 * Only molten_vents:* features are ever scaled.
	 */
	public static double getPlacedFeatureRatio(ResourceLocation key) {
		if (!SPEC.isLoaded() || !"molten_vents".equals(key.getNamespace())) {
			return 1.0;
		}
		double distance = VENT_GLOBAL_DISTANCE.get();
		ModConfigSpec.DoubleValue own = VENT_DISTANCES.get(key.getPath());
		if (own != null) {
			distance *= own.get();
		}
		if (distance <= 0.0) {
			return 0.0;
		}
		return 1.0 / (distance * distance);
	}
}
