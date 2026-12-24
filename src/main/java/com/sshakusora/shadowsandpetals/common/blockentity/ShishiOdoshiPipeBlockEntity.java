package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.api.shishiodoshi.ShishiOdoshiFluidRegistry;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiPipeBlock;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jetbrains.annotations.Nullable;

public class ShishiOdoshiPipeBlockEntity extends BlockEntity {
    private static final long SPLASH_INTERVAL_TICKS = 5L;
    private static final double CLIP_START_EPSILON = 1.0E-4D;

    private @Nullable BlockPos cachedShishiOdoshiPos;
    private long nextConnectionCheckTick = Long.MIN_VALUE;
    private @Nullable Vec3 cachedImpactPosition;
    private long nextImpactCheckTick = Long.MIN_VALUE;
    private long nextLengthCheckTick = Long.MIN_VALUE;
    private @Nullable Fluid sourceFluid;
    private long nextSourceCheckTick = Long.MIN_VALUE;
    private long lastSplashTick = Long.MIN_VALUE;

    public ShishiOdoshiPipeBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.SHISHI_ODOSHI_PIPE.get(), pos, blockState);
    }

    public @Nullable ShishiOdoshiBlockEntity getConnectedShishiOdoshi() {
        Level level = getLevel();
        if (level == null) {
            return null;
        }

        long gameTime = level.getGameTime();
        if (gameTime >= nextConnectionCheckTick) {
            cachedShishiOdoshiPos = ShishiOdoshiPipeBlock.findShishiOdoshiBelow(level, getBlockPos());
            nextConnectionCheckTick = gameTime + ShishiOdoshiPipeBlock.CONNECTION_RECHECK_INTERVAL_TICKS;
        }

        if (cachedShishiOdoshiPos == null) {
            return null;
        }
        if (level.getBlockEntity(cachedShishiOdoshiPos) instanceof ShishiOdoshiBlockEntity shishiOdoshi) {
            return shishiOdoshi;
        }

        cachedShishiOdoshiPos = null;
        nextConnectionCheckTick = gameTime;
        return null;
    }

    /**
     * The fluid behind the pipe, as of the last periodic check.
     */
    public @Nullable Fluid getSourceFluid() {
        return sourceFluid;
    }

    /**
     * Where the stream lands. Only meaningful without a connected shishi-odoshi.
     */
    public @Nullable Vec3 getImpactPosition() {
        Level level = getLevel();
        if (level == null) {
            return null;
        }

        long gameTime = level.getGameTime();
        if (gameTime >= nextImpactCheckTick) {
            cachedImpactPosition = findImpactPosition(level);
            nextImpactCheckTick = gameTime + ShishiOdoshiPipeBlock.CONNECTION_RECHECK_INTERVAL_TICKS;
        }
        return cachedImpactPosition;
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, ShishiOdoshiPipeBlockEntity blockEntity
    ) {
        blockEntity.updateSourceFluid(level, pos, state);

        long gameTime = level.getGameTime();
        if (gameTime < blockEntity.nextLengthCheckTick) {
            return;
        }

        blockEntity.nextLengthCheckTick = gameTime + ShishiOdoshiPipeBlock.CONNECTION_RECHECK_INTERVAL_TICKS;
        BlockState updatedState = ShishiOdoshiPipeBlock.updatePipeLength(level, pos, state);
        if (updatedState != state) {
            level.setBlock(pos, updatedState, Block.UPDATE_CLIENTS);
        }
    }

    public static void clientTick(
            Level level, BlockPos pos, BlockState state, ShishiOdoshiPipeBlockEntity blockEntity
    ) {
        blockEntity.updateSourceFluid(level, pos, state);

        long gameTime = level.getGameTime();
        if (blockEntity.sourceFluid != Fluids.WATER
                || (blockEntity.lastSplashTick != Long.MIN_VALUE
                && gameTime - blockEntity.lastSplashTick < SPLASH_INTERVAL_TICKS)
                || blockEntity.getConnectedShishiOdoshi() != null) {
            return;
        }
        Vec3 impactPosition = blockEntity.getImpactPosition();
        if (impactPosition == null) {
            return;
        }

        blockEntity.lastSplashTick = gameTime;
        spawnWaterSplash(level, impactPosition);
    }

    private void updateSourceFluid(Level level, BlockPos pos, BlockState state) {
        long gameTime = level.getGameTime();
        if (gameTime < nextSourceCheckTick) {
            return;
        }

        nextSourceCheckTick = gameTime + ShishiOdoshiPipeBlock.CONNECTION_RECHECK_INTERVAL_TICKS;
        Direction facing = state.getValue(ShishiOdoshiPipeBlock.FACING);
        BlockPos sourcePos = pos.relative(facing.getOpposite());
        sourceFluid = ShishiOdoshiFluidRegistry.findSourceFluid(level, sourcePos);
        int lightEmission = sourceFluid != null ? sourceFluid.getFluidType().getLightLevel() : 0;
        AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
        if (lightManager != null) {
            lightManager.setLightAt(pos, lightEmission);
        }
    }

    private @Nullable Vec3 findImpactPosition(Level level) {
        BlockState state = getBlockState();
        ShishiOdoshiPipeBlock.PipeLength length = state.getValue(ShishiOdoshiPipeBlock.LENGTH);
        Direction facing = state.getValue(ShishiOdoshiPipeBlock.FACING);
        float angle = (-facing.toYRot() + 180.0F) * Mth.DEG_TO_RAD;
        double relativeX = length.outletX() - 0.5D;
        double relativeZ = length.outletZ() - 0.5D;
        double cos = Mth.cos(angle);
        double sin = Mth.sin(angle);
        double outletX = getBlockPos().getX() + 0.5D + cos * relativeX + sin * relativeZ;
        double outletZ = getBlockPos().getZ() + 0.5D - sin * relativeX + cos * relativeZ;
        double startY = getBlockPos().getY() - CLIP_START_EPSILON;
        double endY = Math.max(
                level.getMinBuildHeight(),
                getBlockPos().getY() - ShishiOdoshiPipeBlock.MAX_VERTICAL_CONNECTION_DISTANCE
        );

        BlockHitResult hit = level.clip(new ClipContext(
                new Vec3(outletX, startY, outletZ),
                new Vec3(outletX, endY, outletZ),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()
        ));
        return hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : null;
    }

    private static void spawnWaterSplash(Level level, Vec3 impactPosition) {
        var random = level.getRandom();
        for (int i = 0; i < 7; i++) {
            level.addParticle(
                    ParticleTypes.SPLASH,
                    impactPosition.x + (random.nextDouble() - 0.5D) * 2.0D / 16.0D,
                    impactPosition.y + 0.01D,
                    impactPosition.z + (random.nextDouble() - 0.5D) * 2.0D / 16.0D,
                    (random.nextDouble() - 0.5D) * 0.08D,
                    0.06D + random.nextDouble() * 0.06D,
                    (random.nextDouble() - 0.5D) * 0.08D
            );
        }
    }
}
