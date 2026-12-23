package com.sshakusora.shadowsandpetals.common.block.seat.sofa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Local connection rules for sofas.
 *
 * <p>A placed sofa picks its shape from its four neighbours without breaking
 * any of their connections. Everything else follows from each sofa reacting
 * to a single changed neighbour, so vanilla shape updates carry the changes
 * along a row.</p>
 */
final class SofaConnections {
    /**
     * Fixed order used to choose between shapes with equally many connections.
     */
    private static final Direction[] TIE_BREAK_BEFORE_SELF = {Direction.WEST, Direction.NORTH};
    private static final Direction[] TIE_BREAK_AFTER_SELF = {Direction.SOUTH, Direction.EAST};

    private SofaConnections() {
    }

    static SofaBlock.SofaShape shapeForPlacement(BlockGetter level, BlockPos pos, Direction facing) {
        Map<Direction, Section> neighbours = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Section neighbour = Section.of(level.getBlockState(pos.relative(direction)));
            if (neighbour != null) {
                neighbours.put(direction, neighbour);
            }
        }
        return shapeForPlacement(facing, neighbours);
    }

    /**
     * Returns the shape with the most connections that every affected
     * neighbour can accept while keeping its own existing ports.
     */
    static SofaBlock.SofaShape shapeForPlacement(Direction facing, Map<Direction, Section> neighbours) {
        SofaBlock.SofaShape best = SofaBlock.SofaShape.SINGLE;
        int bestConnections = 0;
        int bestTieKey = 0;
        for (SofaBlock.SofaShape shape : SofaBlock.SofaShape.values()) {
            Map<Direction, Section> result = connect(facing, shape, neighbours);
            if (result == null) {
                continue;
            }
            int connections = SofaConnectionGeometry.worldPorts(facing, shape).size();
            int tieKey = tieKey(shape, result);
            if (connections > bestConnections
                    || connections == bestConnections && connections > 0 && tieKey < bestTieKey) {
                best = shape;
                bestConnections = connections;
                bestTieKey = tieKey;
            }
        }
        return best;
    }

    /**
     * Matches the port on one side to the neighbour there: a port the
     * neighbour offers is adopted when representable, and a port it no longer
     * offers is closed.
     */
    static SofaBlock.SofaShape shapeAfterNeighbourChange(
            Section section,
            Direction side,
            @Nullable Section neighbour
    ) {
        SofaPort current = section.portAt(side);
        SofaPort offered = neighbour == null ? null : neighbour.portAt(side.getOpposite());
        SofaPort wanted = offered == null ? null : offered.counterpart();
        if (current == null ? wanted == null : current.equals(wanted)) {
            return section.shape();
        }

        Set<SofaPort> ports = new HashSet<>(section.ports());
        ports.remove(current);
        if (wanted != null) {
            SofaBlock.SofaShape connected = shapeWith(section.facing(), ports, wanted);
            if (connected != null) {
                return connected;
            }
        }
        // A corner cannot keep its turning port once its lateral port is closed.
        SofaBlock.SofaShape remaining = SofaConnectionGeometry.shapeForPorts(section.facing(), ports);
        return remaining == null ? SofaBlock.SofaShape.SINGLE : remaining;
    }

    /**
     * Returns the neighbours after connecting to the given shape, or null if
     * any of its ports would stay open.
     */
    private static @Nullable Map<Direction, Section> connect(
            Direction facing,
            SofaBlock.SofaShape shape,
            Map<Direction, Section> neighbours
    ) {
        Map<Direction, Section> result = new EnumMap<>(Direction.class);
        result.putAll(neighbours);
        for (SofaPort port : SofaConnectionGeometry.worldPorts(facing, shape)) {
            Section neighbour = neighbours.get(port.face());
            if (neighbour == null) {
                return null;
            }
            SofaBlock.SofaShape connected = shapeWith(
                    neighbour.facing(), neighbour.ports(), port.counterpart());
            if (connected == null) {
                return null;
            }
            result.put(port.face(), new Section(neighbour.facing(), connected));
        }
        return result;
    }

    private static SofaBlock.@Nullable SofaShape shapeWith(
            Direction facing,
            Set<SofaPort> ports,
            SofaPort added
    ) {
        Set<SofaPort> combined = new HashSet<>(ports);
        combined.add(added);
        return SofaConnectionGeometry.shapeForPorts(facing, combined);
    }

    private static int tieKey(SofaBlock.SofaShape shape, Map<Direction, Section> neighbours) {
        int key = 0;
        for (Direction direction : TIE_BREAK_BEFORE_SELF) {
            key = appendShape(key, neighbours.get(direction));
        }
        key = key * SofaBlock.SofaShape.values().length + shape.ordinal();
        for (Direction direction : TIE_BREAK_AFTER_SELF) {
            key = appendShape(key, neighbours.get(direction));
        }
        return key;
    }

    private static int appendShape(int key, @Nullable Section section) {
        return key * SofaBlock.SofaShape.values().length + (section == null ? 0 : section.shape().ordinal());
    }

    /**
     * The connection-relevant part of a sofa block state.
     */
    record Section(Direction facing, SofaBlock.SofaShape shape) {
        static @Nullable Section of(BlockState state) {
            return state.getBlock() instanceof SofaBlock
                    ? new Section(state.getValue(SofaBlock.FACING), state.getValue(SofaBlock.SHAPE))
                    : null;
        }

        Set<SofaPort> ports() {
            return SofaConnectionGeometry.worldPorts(facing, shape);
        }

        @Nullable SofaPort portAt(Direction face) {
            for (SofaPort port : ports()) {
                if (port.face() == face) {
                    return port;
                }
            }
            return null;
        }
    }
}
