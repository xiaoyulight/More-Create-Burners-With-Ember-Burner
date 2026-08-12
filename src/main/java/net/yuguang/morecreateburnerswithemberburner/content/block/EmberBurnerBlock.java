package net.yuguang.morecreateburnerswithemberburner.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.yuguang.morecreateburnerswithemberburner.MoreCreateBurnersWithEmberBurner;
import net.yuguang.morecreateburnerswithemberburner.content.block.entity.EmberBurnerBlockEntity;
import org.jetbrains.annotations.NotNull;

public class EmberBurnerBlock extends net.dragonegg.moreburners.content.block.BaseBurnerBlock {

    public static final MapCodec<EmberBurnerBlock> CODEC = simpleCodec(EmberBurnerBlock::new);
    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0,7.0,1.0,15.0,10.0,15.0),
            Block.box(2.0,0.0,2.0,14.0,3.0,14.0),
            Block.box(0.0,3.0,0.0,16.0,7.0,16.0),
            Block.box(0.0,10.0,0.0,16.0,15.0,16.0),
            Block.box(1.0, 15.0, 1.0,15.0, 16.0, 15.0),
            Block.box(0.0, 6.0, 6.0,16.0, 10.0, 10.0),
            Block.box(6.0, 6.0, 0.0,10.0, 10.0, 16.0)
    );

    public EmberBurnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EmberBurnerBlockEntity(pos,state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, MoreCreateBurnersWithEmberBurner.EMBER_BURNER_ENTITY.get(),
                (level1, pos, state1, entity) -> entity.tick(level1, pos, state1)
        );
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter reader, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

}
