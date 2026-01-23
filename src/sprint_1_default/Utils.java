package sprint_1_default;

import battlecode.common.Direction;
import battlecode.common.MapLocation;


public class Utils {
    public static int limmyDistance(MapLocation from, MapLocation to) {
        return Math.max(Math.abs(to.x - from.x), Math.abs(to.y - from.y));
    }
    
    public static int manhatanDistance(MapLocation from, MapLocation to) {
        return Math.abs(to.x - from.x) + Math.abs(to.y - from.y);
    }

    public static boolean touchingRatKing(MapLocation location, MapLocation ratKingLocation) {
        return Math.abs(ratKingLocation.x - location.x) <= 2 && Math.abs(ratKingLocation.y - location.y) <= 2;
    }

    public static boolean nearRatKing(MapLocation location, MapLocation ratKingLocation) {
        return location.distanceSquaredTo(ratKingLocation) < 25;
    }

    public static Direction getDirectionTo(MapLocation from, MapLocation to) {
        if(Math.abs(to.x - from.x) > Math.abs(to.y - from.y)) {
            if(to.x - from.x >= 0) {
                return Direction.EAST;
            } else {
                return Direction.WEST;
            }
        } else if(Math.abs(to.y - from.y) > Math.abs(to.x - from.x)) {
            if(to.y - from.y >= 0) {
                return Direction.NORTH;
            } else {
                return Direction.SOUTH;
            }
        } else {
            if(to.x - from.x >= 0) {
                if(to.y - from.y >= 0) {
                    return Direction.NORTHEAST;
                } else {
                    return Direction.SOUTHEAST;
                }
            } else {
                if(to.y - from.y >= 0) {
                    return Direction.NORTHWEST;
                } else {
                    return Direction.SOUTHWEST;
                }
            }
        }
    }

    public static Direction rotateLeft(Direction direction) {
        switch(direction) {
            case Direction.NORTH:
                return Direction.NORTHWEST;
            case Direction.NORTHWEST:
                return Direction.WEST;
            case Direction.WEST:
                return Direction.SOUTHWEST;
            case Direction.SOUTHWEST:
                return Direction.SOUTH;
            case Direction.SOUTH:
                return Direction.SOUTHEAST;
            case Direction.SOUTHEAST:
                return Direction.EAST;
            case Direction.EAST:
                return Direction.NORTHEAST;
            case Direction.NORTHEAST:
                return Direction.NORTH;
        }

        return Direction.CENTER;
    }


    public static Direction rotateRight(Direction direction) {
        switch(direction) {
            case Direction.NORTH:
                return Direction.NORTHEAST;
            case Direction.NORTHWEST:
                return Direction.NORTH;
            case Direction.WEST:
                return Direction.NORTHWEST;
            case Direction.SOUTHWEST:
                return Direction.WEST;
            case Direction.SOUTH:
                return Direction.SOUTHWEST;
            case Direction.SOUTHEAST:
                return Direction.SOUTH;
            case Direction.EAST:
                return Direction.SOUTHEAST;
            case Direction.NORTHEAST:
                return Direction.EAST;
        }

        return Direction.CENTER;
    }

    public static Direction flip(Direction direction) {
        switch(direction) {
            case Direction.NORTH:
                return Direction.SOUTH;
            case Direction.NORTHWEST:
                return Direction.SOUTHEAST;
            case Direction.WEST:
                return Direction.EAST;
            case Direction.SOUTHWEST:
                return Direction.NORTHEAST;
            case Direction.SOUTH:
                return Direction.NORTH;
            case Direction.SOUTHEAST:
                return Direction.NORTHWEST;
            case Direction.EAST:
                return Direction.WEST;
            case Direction.NORTHEAST:
                return Direction.SOUTHWEST;
        }

        return Direction.CENTER;
    }

    public static MapLocation clampOnMap(MapLocation location) {
        return new MapLocation(Math.clamp(location.x, 0, Globals.mapWidth - 1), Math.clamp(location.y, 0, Globals.mapHeight - 1));
    }
}
