package com.bodilima.mixin;

import com.bodilima.Bodilima;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Forest and Dark Forest areas of the Overworld become the cursed forest. */
@Mixin(VanillaBiomeParameters.class)
public class VanillaBiomeParametersMixin {
    @ModifyVariable(method = "writeOverworldBiomeParameters", at = @At("HEAD"), argsOnly = true)
    private Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> bodilima$addForest(
            Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> original) {
        return pair -> {
            RegistryKey<Biome> biome = pair.getSecond();
            if (biome == BiomeKeys.FOREST || biome == BiomeKeys.DARK_FOREST) {
                original.accept(Pair.of(pair.getFirst(), Bodilima.FOREST));
            } else {
                original.accept(pair);
            }
        };
    }
}
