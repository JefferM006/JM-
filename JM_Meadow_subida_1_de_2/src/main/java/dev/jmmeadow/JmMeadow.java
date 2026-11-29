package dev.jmmeadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Registers the (purely visual) particle types used by the flying critters. */
public class JmMeadow implements ModInitializer {
    public static final String MOD_ID = "jm_meadow";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MeadowConfig.load();
        for (Flyer f : Flyer.values()) {
            SimpleParticleType type = FabricParticleTypes.simple();
            Registry.register(BuiltInRegistries.PARTICLE_TYPE, id(f.id), type);
            f.type = type;
        }
    }
}
