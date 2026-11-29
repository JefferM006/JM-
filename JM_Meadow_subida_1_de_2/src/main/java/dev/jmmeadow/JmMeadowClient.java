package dev.jmmeadow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class JmMeadowClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 1) decoration models + wrap the grass block model
        ModelLoadingPlugin.register(ctx -> {
            Decor.KEYS.forEach((name, key) ->
                    ctx.addModel(key, SimpleUnbakedExtraModel.blockStateModel(JmMeadow.id("block/decor/" + name))));

            ctx.modifyBlockModelAfterBake().register((model, context) -> {
                BlockState st = context.state();
                if (st.is(Blocks.GRASS_BLOCK) && !st.getValue(BlockStateProperties.SNOWY)) {
                    return new MeadowGrassModel(model);
                }
                return model;
            });
        });

        // 2) flying critters: register sprites. We only need the SpriteSet, so reuse a vanilla provider.
        for (Flyer f : Flyer.values()) {
            ParticleFactoryRegistry.getInstance().register(f.type, sprites -> {
                f.sprites = sprites;
                return new EndRodParticle.Provider(sprites);
            });
        }
        ClientTickEvents.END_CLIENT_TICK.register(FlyerSpawner::tick);
    }
}
