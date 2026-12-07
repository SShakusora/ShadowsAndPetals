package com.sshakusora.shadowsandpetals.common.entity;

import com.sshakusora.shadowsandpetals.common.block.seat.AbstractSeatBlock;
import com.sshakusora.shadowsandpetals.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SeatEntity extends Entity {
    private static final double SEARCH_INFLATE = 0.2D;

    public SeatEntity(EntityType<? extends SeatEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        setNoGravity(true);
    }

    @Nullable
    public static SeatEntity getOrCreate(Level level, BlockPos pos, double seatHeight) {
        SeatEntity existingSeat = findSeat(level, pos);
        if (existingSeat != null) {
            return existingSeat;
        }

        SeatEntity seat = ModEntities.SEAT.get().create(level);
        if (seat == null) {
            return null;
        }

        seat.setPos(pos.getX() + 0.5D, pos.getY() + seatHeight, pos.getZ() + 0.5D);
        seat.setYRot(0.0F);
        seat.setXRot(0.0F);
        return level.addFreshEntity(seat) ? seat : null;
    }

    @Nullable
    public static SeatEntity findSeat(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(SeatEntity.class, new AABB(pos).inflate(SEARCH_INFLATE), seat -> seat.blockPosition().equals(pos))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public boolean canBeSatOn() {
        return isAlive() && getPassengers().isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }

        if (!(level().getBlockState(blockPosition()).getBlock() instanceof AbstractSeatBlock)) {
            ejectPassengers();
            discard();
            return;
        }

        if (getPassengers().isEmpty()) {
            discard();
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().isEmpty();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        // Entity.positionRider subtracts the passenger's VEHICLE attachment itself.
        return Vec3.ZERO;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Direction direction = passenger.getDirection();
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = Direction.NORTH;
        }

        int[][] offsets = DismountHelper.offsetsForDirection(direction);
        BlockPos blockPos = blockPosition();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (Pose pose : passenger.getDismountPoses()) {
            AABB bounds = passenger.getLocalBoundsForPose(pose);

            for (int dy : new int[]{0, 1, -1}) {
                for (int[] offset : offsets) {
                    mutableBlockPos.set(blockPos.getX() + offset[0], blockPos.getY() + dy, blockPos.getZ() + offset[1]);
                    double floorHeight = level().getBlockFloorHeight(mutableBlockPos);
                    if (!DismountHelper.isBlockFloorValid(floorHeight)
                            || passenger.getType().isBlockDangerous(level().getBlockState(mutableBlockPos))
                            || passenger.getType().isBlockDangerous(level().getBlockState(mutableBlockPos.below()))) {
                        continue;
                    }

                    Vec3 dismountLocation = Vec3.upFromBottomCenterOf(mutableBlockPos, floorHeight);
                    if (DismountHelper.canDismountTo(level(), passenger, bounds.move(dismountLocation))) {
                        passenger.setPose(pose);
                        return dismountLocation;
                    }
                }
            }
        }

        // If surrounded, stand on the cushion rather than inside the chair.
        return new Vec3(getX(), getY(), getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag input) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag output) {
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return false;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }
}
