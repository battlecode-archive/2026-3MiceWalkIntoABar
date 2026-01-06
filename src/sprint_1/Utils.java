package sprint_1;

import battlecode.common.Direction;
import battlecode.common.MapLocation;


public class Utils {
    public static boolean nearRatKing(MapLocation location, MapLocation ratKingLocation) {
        return Math.abs(ratKingLocation.x - location.x) <= 2 && Math.abs(ratKingLocation.y - location.y) <= 2;
    }

    public static Direction rotateLeft(Direction direction) {
        if(direction == Direction.NORTH) {
            return Direction.WEST;
        }

        if(direction == Direction.WEST) {
            return Direction.SOUTH;
        }

        if(direction == Direction.SOUTH) {
            return Direction.EAST;
        }

        if(direction == Direction.EAST) {
            return Direction.NORTH;
        }

        return Direction.CENTER;
    }


    public static Direction rotateRight(Direction direction) {
        if(direction == Direction.NORTH) {
            return Direction.EAST;
        }

        if(direction == Direction.WEST) {
            return Direction.NORTH;
        }

        if(direction == Direction.SOUTH) {
            return Direction.WEST;
        }

        if(direction == Direction.EAST) {
            return Direction.SOUTH;
        }

        return Direction.CENTER;
    }

    public static Direction flip(Direction direction) {
        if(direction == Direction.NORTH) {
            return Direction.SOUTH;
        }

        if(direction == Direction.WEST) {
            return Direction.EAST;
        }

        if(direction == Direction.SOUTH) {
            return Direction.NORTH;
        }

        if(direction == Direction.EAST) {
            return Direction.WEST;
        }

        return Direction.CENTER;
    }
}
