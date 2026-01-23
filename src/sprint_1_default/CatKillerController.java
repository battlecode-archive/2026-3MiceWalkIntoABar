package sprint_1_default;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.Team;
import battlecode.common.UnitType;

public class CatKillerController {
    public static Random random = new Random();

    public static MapLocation spawnLocation;

    public static MapLocation targetLocation;
    public static RobotController rc;

    public static boolean lookLeft = false;

    private static void senseEnvironment() throws GameActionException {
        MapInfo[] mapInfos = rc.senseNearbyMapInfos();

        for(MapInfo mapInfo: mapInfos) {
            if(!mapInfo.isPassable())
                Map.update(mapInfo.getMapLocation(), false);
        }
    }

    public static void moveSmart(Direction direction) throws GameActionException {
        if (direction != null) {
            if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

            if (rc.canMove(direction)) {
                rc.move(direction);
            } else {
                Map.update(Globals.location.add(direction), false);
            }

            if(rc.canTurn()) {
                if(lookLeft) {
                    rc.turn(direction.rotateLeft().rotateLeft());
                } else {
                    rc.turn(direction.rotateRight().rotateRight());
                }

                lookLeft = !lookLeft;
            }
        }
    }

    public static void moveSmartFleeing(Direction direction) throws GameActionException {
        if (direction != null) {
            if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

            if (rc.canMove(direction)) {
                rc.move(direction);
            } else {
                Map.update(Globals.location.add(direction), false);
            }

            if(rc.canTurn()) {
                rc.turn(direction.opposite());
            }
        }
    }

    public static void moveDumb(Direction direction) throws GameActionException {
        if (direction != null) {
            if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

            if (rc.canMove(direction)) {
                rc.move(direction);
            } else {
                Map.update(Globals.location.add(direction), false);
            }
        }
    }

    public static void run(RobotController rc) throws GameActionException {
        random.setSeed(rc.getID());
        
        CatKillerController.rc = rc;

        spawnLocation = Globals.location;

        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));

        while (true) {
            Globals.update();
            Cats.tick();

            boolean panicMode = Communications.getPanicMode();
            MapLocation kingLocation = Communications.getKingLocation();

            if(panicMode && Utils.manhatanDistance(Globals.location, kingLocation) < 6) {
                senseEnvironment();

                if(rc.isMovementReady()) {
                    targetLocation = Utils.clampOnMap(kingLocation.translate((Globals.location.x - kingLocation.x) * 10, (Globals.location.y - kingLocation.y) * 10));

                    rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);

                    Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                    moveSmart(direction);
                }
            } else {
                boolean attacked = false;
                senseEnvironment();
                Cats.lookForCat();

                if(Cats.lastSeenLocation != null) {
                    rc.setIndicatorLine(Globals.location, Cats.lastSeenLocation, 255, 0, 0);

                    targetLocation = Cats.lastSeenLocation;
                }

                RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                for(RobotInfo catInfo: catInfos) {
                    if(attacked) {
                        break;
                    }
                    if(rc.canAttack(catInfo.getLocation())) {
                        rc.attack(catInfo.getLocation());
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                        rc.attack(catInfo.getLocation().translate(1, 0));
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                        rc.attack(catInfo.getLocation().translate(1, 1));
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                        rc.attack(catInfo.getLocation().translate(0, 1));
                        attacked = true;
                        break;
                    }
                }

                if (rc.isMovementReady()) {
                    Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                    if (Pathfinding.failed) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }

                    moveDumb(direction);   
                }

                Globals.update();
                if (!attacked) {
                    catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                    for(RobotInfo catInfo: catInfos) {
                        if(attacked) {
                            break;
                        }
                        if(rc.canAttack(catInfo.getLocation())) {
                            rc.attack(catInfo.getLocation());
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                            rc.attack(catInfo.getLocation().translate(1, 0));
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                            rc.attack(catInfo.getLocation().translate(1, 1));
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                            rc.attack(catInfo.getLocation().translate(0, 1));
                            attacked = true;
                            break;
                        }
                    }
                }
                

                if (Globals.location.equals(targetLocation)) {
                    targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                }
            }

            rc.setIndicatorString("Killing cats");

            Clock.yield();
        }
    }
}
