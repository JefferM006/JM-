package dev.jmmeadow;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * Wraps whatever model the grass block ended up with (vanilla or any resource pack) and adds
 * the meadow decoration on top of it. Nothing of the original model is removed.
 */
public class MeadowGrassModel extends WrapperBlockStateModel {
    public MeadowGrassModel(BlockStateModel wrapped) {
        super(wrapped);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<Direction> cullTest) {
        super.emitQuads(emitter, blockView, pos, state, random, cullTest);

        MeadowConfig cfg = MeadowConfig.get();
        if (!cfg.enabled) return;

        // only decorate when nothing solid / liquid sits right on top of the block
        BlockState above = blockView.getBlockState(pos.above());
        if (!(above.isAir() || above.canBeReplaced()) || !above.getFluidState().isEmpty()) return;

        Decor.emit(emitter, blockView, pos, state, random, cullTest, cfg);
    }

    /** Output depends on the position, so tell renderers not to share/cached this geometry between blocks. */
    @Override
    public Object createGeometryKey(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
        return null;
    }
}
