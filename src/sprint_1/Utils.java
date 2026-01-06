package sprint_1;

import battlecode.common.Direction;


public class Utils {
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
