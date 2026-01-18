package sprint_1;

import java.util.Random;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;


public class Pathfinding {
    public static boolean failed = false;
    public static MapLocation lastLocation;

    private static MapLocation target;
    private static MapLocation closestGoal;
    private static int closestGoalDistance;

    private static Direction moveDirection;

    private static char[] queue;
    private static int queueHead;
    private static int queueBase;
    private static char[] data;

    private static boolean complete;

    private static Direction NORTH = Direction.NORTH;
    private static Direction SOUTH = Direction.SOUTH;
    private static Direction EAST = Direction.EAST;
    private static Direction WEST = Direction.WEST;

    private static Direction NORTHEAST = Direction.NORTHEAST;
    private static Direction NORTHWEST = Direction.NORTHWEST;
    private static Direction SOUTHEAST = Direction.SOUTHEAST;
    private static Direction SOUTHWEST = Direction.SOUTHWEST;

    private static boolean backupMode = false;
    private static int backupModeDistance;
    private static int backupModeTimer;

    private static Random random = new Random();

    private static void addLocationToQueue(MapLocation location, int depth) throws GameActionException {
        queue[queueHead] = (char)location.x;
        queue[queueHead + 1] = (char)location.y;

        data[location.y * Globals.mapWidth + location.x] = (char) (0b1000000000000000 | depth);

        queueHead += 2;

        int distance = location.distanceSquaredTo(target);

        if(closestGoal == null || distance < closestGoalDistance) {
            closestGoal = location;
            closestGoalDistance = distance;
        }

        // Globals.rc.setIndicatorDot(location, (int)(data[location.y * Globals.mapWidth + location.x] & 0b111111111111111) * 9, 0, 0);
    }

    private static MapLocation popLocationFromQueue() {
        queueBase += 2;

        return new MapLocation(queue[queueBase - 2], queue[queueBase - 1]);
    }

    private static boolean hasVisited(MapLocation location) {
        return (data[location.y * Globals.mapWidth + location.x] & 0b1000000000000000) > 0;
    }

    private static int depth(MapLocation location) {
        return data[location.y * Globals.mapWidth + location.x] & 0b0111111111111111;
    }

    public static Direction getNextMove(MapLocation target) throws GameActionException {
        failed = false;

        Globals.rc.setIndicatorLine(Globals.location, target, 0, 255, 0);

        if(target != lastLocation) {
            backupMode = false;
        }

        lastLocation = target;

        if(backupMode) {
            backupModeTimer--;

            if(Globals.location.distanceSquaredTo(target) < backupModeDistance) {
                backupMode = false;
            } else if (backupModeTimer <= 0) {
                failed = true;

                backupMode = false;

                return Bugnav.getNextMove(target);
            } else {
                return Bugnav.getNextMove(target);
            }
        }

        Pathfinding.target = target;
        closestGoal = null;
        closestGoalDistance = 99999999;

        queue = Constants.nullString4096.toCharArray();
        queueHead = 0;
        queueBase = 0;
        data = Constants.nullString4096.toCharArray();

        moveDirection = null;

        complete = false;

        addLocationToQueue(Globals.location, 0);

        iterate(0);

        iterate(1);
        iterate(2);
        iterate(3);
        iterate(4);

        iterate(5);
        iterate(6);
        iterate(7);
        iterate(8);
        iterate(9);
        iterate(10);
        iterate(11);
        iterate(12);

        iterate(13);
        iterate(14);
        iterate(15);
        iterate(16);
        iterate(17);
        iterate(18);
        iterate(19);
        iterate(20);
        iterate(21);
        iterate(22);
        iterate(23);
        iterate(24);
        
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        if(moveDirection == null) {
            backupMode = true;
            backupModeDistance = Globals.location.distanceSquaredTo(target);
            backupModeTimer = 30;

            moveDirection = Bugnav.getNextMove(target);
        }

        return moveDirection;
    }

    public static Direction getNextMoveBfs(MapLocation target) throws GameActionException {
        Globals.rc.setIndicatorLine(Globals.location, target, 0, 255, 0);

        Pathfinding.target = target;
        closestGoal = null;
        closestGoalDistance = 99999999;

        queue = Constants.nullString4096.toCharArray();
        queueHead = 0;
        queueBase = 0;
        data = Constants.nullString4096.toCharArray();

        moveDirection = null;

        complete = false;

        addLocationToQueue(Globals.location, 0);

        iterate(0);

        iterate(1);
        iterate(2);
        iterate(3);
        iterate(4);

        iterate(5);
        iterate(6);
        iterate(7);
        iterate(8);
        iterate(9);
        iterate(10);
        iterate(11);
        iterate(12);

        iterate(13);
        iterate(14);
        iterate(15);
        iterate(16);
        iterate(17);
        iterate(18);
        iterate(19);
        iterate(20);
        iterate(21);
        iterate(22);
        iterate(23);
        iterate(24);
        
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();
        calculatePath();

        return moveDirection;
    }

    private static void iterate(int depth) throws GameActionException {
        if(complete) return;

        if(queueBase == queueHead) return;

        MapLocation location = popLocationFromQueue();

        // Globals.rc.setIndicatorDot(location, depth * 9, 0, 0);
        
        if(location.equals(target)) {
            complete = true;
            
            return;
        }

        int data = Map.get(location);

        MapLocation north = location.add(NORTH);
        MapLocation south = location.add(SOUTH);
        MapLocation east = location.add(EAST);
        MapLocation west = location.add(WEST);

        switch(data) {
            // full empty
            case 0b00000:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            // one side impassable
            case 0b00010:
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            case 0b00100:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            case 0b10000:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                break;
            
            case 0b01000:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                break;

            // parallel sides impassable
            case 0b10100:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                break;

            case 0b01010:
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            // corners impassable
            case 0b00110:
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            case 0b10010:
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                break;

            case 0b01100:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;

            case 0b11000:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                break;

            // three sides
            case 0b11100:
                if(!hasVisited(north)) addLocationToQueue(north, depth + 1);
                break;

            case 0b11010:
                if(!hasVisited(east)) addLocationToQueue(east, depth + 1);
                break;

            case 0b10110:
                if(!hasVisited(south)) addLocationToQueue(south, depth + 1);
                break;

            case 0b01110:
                if(!hasVisited(west)) addLocationToQueue(west, depth + 1);
                break;
            
            // full boxed
            case 0b11110:
                System.out.println("\n\nStuck\n");
                // Globals.rc.setTimelineMarker("Stuck " + data, 255, 125, 0);
                break;

            default:
                if ((data & 0b1) == 0) {
                    System.out.println("\n\nUnhandled edge case " + data + "\n");
                    // Globals.rc.setTimelineMarker("Unhandled edge case " + data, 255, 0, 0);
                }
        }
    }

    public static void calculatePath() {
        int depth = depth(closestGoal);

        if(depth == 0) return;

        MapLocation north = closestGoal.add(NORTH);
        MapLocation south = closestGoal.add(SOUTH);
        MapLocation east = closestGoal.add(EAST);
        MapLocation west = closestGoal.add(WEST);
        MapLocation northEast = closestGoal.add(NORTHEAST);
        MapLocation northWest = closestGoal.add(NORTHWEST);
        MapLocation southEast = closestGoal.add(SOUTHEAST);
        MapLocation southWest = closestGoal.add(SOUTHWEST);

        int x = closestGoal.x;
        int y = closestGoal.y;

        boolean westEdge = x == 0;
        boolean eastEdge = x == Globals.mapWidth - 1;
        boolean southEdge = y == 0;
        boolean northEdge = y == Globals.mapHeight - 1;

        if(!northEdge && hasVisited(north)) {
            int northDepth = depth(north);

            if(northDepth < depth) {
                closestGoal = north;
                depth = northDepth;
                moveDirection = SOUTH;
            }
        }

        if(!southEdge && hasVisited(south)) {
            int southDepth = depth(south);

            if(southDepth < depth) {
                closestGoal = south;
                depth = southDepth;
                moveDirection = NORTH;
            }
        }

        if(!eastEdge && hasVisited(east)) {
            int eastDepth = depth(east);

            if(eastDepth < depth) {
                closestGoal = east;
                depth = eastDepth;
                moveDirection = WEST;
            }
        }

        if(!westEdge && hasVisited(west)) {
            int westDepth = depth(west);

            if(westDepth < depth) {
                closestGoal = west;
                depth = westDepth;
                moveDirection = EAST;
            }
        }

        if(!northEdge && !eastEdge && hasVisited(northEast)) {
            int northEastDepth = depth(northEast);

            if(northEastDepth < depth) {
                closestGoal = northEast;
                depth = northEastDepth;
                moveDirection = SOUTHWEST;
            }
        }

        if(!northEdge && !westEdge && hasVisited(northWest)) {
            int northWestDepth = depth(northWest);

            if(northWestDepth < depth) {
                closestGoal = northWest;
                depth = northWestDepth;
                moveDirection = SOUTHEAST;
            }
        }

        if(!southEdge && !eastEdge && hasVisited(southEast)) {
            int southEastDepth = depth(southEast);

            if(southEastDepth < depth) {
                closestGoal = southEast;
                depth = southEastDepth;
                moveDirection = NORTHWEST;
            }
        }

        if(!southEdge && !westEdge && hasVisited(southWest)) {
            int southWestDepth = depth(southWest);

            if(southWestDepth < depth) {
                closestGoal = southWest;
                // depth = southWestDepth;
                moveDirection = NORTHEAST;
            }
        }
    }
}
