package com.bodilima;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** One giant oak per chunk. Nothing reaches more than 15 blocks from the trunk. */
public class GiantOakFeature extends Feature<DefaultFeatureConfig> {
    public GiantOakFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        int x = (context.getOrigin().getX() & ~15) + 5 + random.nextInt(6);
        int z = (context.getOrigin().getZ() & ~15) + 5 + random.nextInt(6);
        BlockPos base = new BlockPos(x, world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, x, z), z);

        if (!world.getBiome(base).matchesKey(Bodilima.FOREST)) return false;
        if (!world.getBlockState(base.down()).isIn(BlockTags.DIRT)) return false;

        int height = random.nextInt(10) == 0 ? 100 + random.nextInt(51) : 50 + random.nextInt(40);
        height = Math.min(height, world.getTopY() - base.getY() - 8);
        if (height < 30) return false;

        // Trunk: thick at the bottom, thinner near the top
        for (int y = -2; y < height; y++) {
            int radius = y < height / 3 ? 3 : (y < height * 2 / 3 ? 2 : 1);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius + 1) {
                        place(world, base.add(dx, y, dz), Blocks.OAK_LOG.getDefaultState());
                    }
                }
            }
        }

        // Giant roots
        for (Direction dir : Direction.Type.HORIZONTAL) {
            int length = 6 + random.nextInt(5);
            for (int i = 3; i <= length; i++) {
                int y = Math.max(0, (length - i) / 2);
                BlockPos root = base.offset(dir, i).up(y);
                place(world, root, Blocks.OAK_WOOD.getDefaultState());
                place(world, root.down(), Blocks.OAK_WOOD.getDefaultState());
            }
        }

        // Branches with leaf clumps on the upper half
        for (int y = height / 2; y < height - 4; y += 7 + random.nextInt(4)) {
            Direction dir = Direction.Type.HORIZONTAL.random(random);
            int length = 5 + random.nextInt(5);
            BlockState log = Blocks.OAK_LOG.getDefaultState().with(PillarBlock.AXIS, dir.getAxis());
            for (int i = 1; i <= length; i++) {
                place(world, base.up(y + i / 3).offset(dir, i), log);
            }
            leaves(world, base.up(y + length / 3 + 1).offset(dir, length), 5);
        }

        // Crown
        leaves(world, base.up(height - 4), 12);
        leaves(world, base.up(height + 1), 8);
        return true;
    }

    private void leaves(StructureWorldAccess world, BlockPos center, int radius) {
        BlockState state = Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -2; dy <= 2; dy++) {
                    if (dx * dx + dz * dz + dy * dy * 6 <= radius * radius) {
                        BlockPos pos = center.add(dx, dy, dz);
                        if (world.getBlockState(pos).isAir()) world.setBlockState(pos, state, 2);
                    }
                }
            }
        }
    }

    private void place(StructureWorldAccess world, BlockPos pos, BlockState state) {
        if (pos.getY() >= world.getTopY()) return;
        BlockState old = world.getBlockState(pos);
        if (old.isReplaceable() || old.isIn(BlockTags.LEAVES) || old.isIn(BlockTags.DIRT)) {
            world.setBlockState(pos, state, 2);
        }
    }
}
