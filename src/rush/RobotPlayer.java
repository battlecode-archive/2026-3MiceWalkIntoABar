package rush;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.UnitType;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);

        if (rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            int type = Communications.getRatSpawnType();

            if (type == 1) {
                NothingController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class KingController {
        public static int minNumMice = 12;

        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            // if(rc.canBuildRat(Globals.location.add(Direction.EAST).add(Direction.EAST)))
            // {
            // Communications.setRatSpawnType(0);

            // rc.buildRat(Globals.location.add(Direction.EAST).add(Direction.EAST));
            // }

            int count = 0;

            while (true) {
                if (rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4)) {
                    if (rc.canBuildRat(Globals.location.translate(2, 0))) {
                        Communications.setRatSpawnType(0);

                        rc.buildRat(Globals.location.translate(2, 0));
                    }

                    if (rc.canBuildRat(Globals.location.translate(-2, 0))) {
                        Communications.setRatSpawnType(0);

                        rc.buildRat(Globals.location.translate(-2, 0));
                    }

                    if (rc.canBuildRat(Globals.location.translate(0, 2))) {
                        Communications.setRatSpawnType(0);

                        rc.buildRat(Globals.location.translate(0, 2));
                    }

                    if (rc.canBuildRat(Globals.location.translate(0, -2))) {
                        Communications.setRatSpawnType(0);

                        rc.buildRat(Globals.location.translate(0, -2));
                    }
                }

                Clock.yield();

                count++;
            }
        }
    }

    public class BabyController {
        public static Random random = new Random();

        public static MapLocation spawnLocation;

        public static MapLocation targetLocation;
        public static RobotController rc;

        private static MapLocation enemyRatKingLocation;
        private static boolean foundEnemyRatKing;

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos(0);
            if (mapInfos.length > 0 && !mapInfos[0].isPassable())
                Map.update(mapInfos[0].getMapLocation(), false);
            if (mapInfos.length > 1 && !mapInfos[1].isPassable())
                Map.update(mapInfos[1].getMapLocation(), false);
            if (mapInfos.length > 2 && !mapInfos[2].isPassable())
                Map.update(mapInfos[2].getMapLocation(), false);
            if (mapInfos.length > 3 && !mapInfos[3].isPassable())
                Map.update(mapInfos[3].getMapLocation(), false);
            if (mapInfos.length > 4 && !mapInfos[4].isPassable())
                Map.update(mapInfos[4].getMapLocation(), false);
            if (mapInfos.length > 5 && !mapInfos[5].isPassable())
                Map.update(mapInfos[5].getMapLocation(), false);
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x, Globals.mapHeight - spawnLocation.y);

            while (true) {
                Globals.update(rc);

                senseEnvironment();

                RobotInfo[] robotInfos = rc.senseNearbyRobots(-1);

                for (RobotInfo info : robotInfos) {
                    if (info.getTeam() != rc.getTeam() && info.getType() == UnitType.RAT_KING) {
                        foundEnemyRatKing = true;
                        enemyRatKingLocation = info.getLocation();

                        break;
                    }
                }

                if (foundEnemyRatKing) {
                    if (Utils.nearRatKing(Globals.location, enemyRatKingLocation)) {
                        Direction direction = Utils.getDirectionTo(Globals.location, enemyRatKingLocation);

                        if (rc.canTurn())
                            rc.turn(direction);
                        if (rc.canAttack(Globals.location.add(direction))) {
                            rc.attack(Globals.location.add(direction));
                        }
                    } else {
                        if (rc.isMovementReady()) {
                            Direction direction = Pathfinding.getNextMove(enemyRatKingLocation);

                            if (direction != null) {
                                if (rc.canTurn())
                                    rc.turn(direction);

                                if (rc.canMove(direction)) {
                                    rc.move(direction);
                                } else {
                                    Map.update(Globals.location.add(direction), false);
                                }
                            }
                        }
                    }
                } else {
                    if (rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if (direction != null) {
                            if (rc.canTurn())
                                rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }
                }

                rc.squeak(0);

                Clock.yield();
            }
        }
    }

    public class NothingController {
        public static void run(RobotController rc) throws GameActionException {
            while (true) {
                if (rc.canMove(Direction.EAST)) {
                    rc.move(Direction.EAST);
                }

                if (rc.canMove(Direction.SOUTH)) {
                    rc.move(Direction.SOUTH);
                }

                rc.setIndicatorString("doing nothing...");

                Clock.yield();
            }
        }
    }
}
