package com.bodilima;

import net.fabricmc.api.ModInitializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

public class Bodilima implements ModInitializer {
    public static final String MOD_ID = "bodilima";
    public static final RegistryKey<Biome> FOREST =
            RegistryKey.of(RegistryKeys.BIOME, Identifier.of(MOD_ID, "endless_oak_forest"));

    @Override
    public void onInitialize() {
        Registry.register(Registries.FEATURE, Identifier.of(MOD_ID, "giant_oak"), new GiantOakFeature());
    }
}
