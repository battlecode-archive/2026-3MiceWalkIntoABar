package sprint_1;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.TrapType;
import battlecode.common.UnitType;

public class Micro {
    public static final int EXHAUSTION_TIME = 12;
    public static final int COMBAT_TIME = 6;
    public static final int COOLDOWN_TIME = 5;

    public static int timer = 0;
    public static int exhaustTimer = 0;
    public static int cooldownTimer = 0;

    public static RobotInfo[] enemyInfos;
    public static RobotInfo[] allyInfos;
    public static char[] cellHeuristics;

    private static RobotController rc;

    public static void init(RobotController rc) {
        Micro.rc = rc;
    }

    public static void enterMicro() {
        if(!inMicro()) exhaustTimer = EXHAUSTION_TIME;

        timer = COMBAT_TIME;
    }

    public static boolean inMicro() {
        return timer > 0;
    }

    public static void tickCooldown() {
        cooldownTimer--;
    }

    public static void runMicro(RobotInfo[] enemyInfos) throws GameActionException {
        Micro.enemyInfos = enemyInfos;

        timer--;
        exhaustTimer--;

        if (rc.isMovementReady()) {
            allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);

            cellHeuristics = Constants.nullString4096.toCharArray();

            updateMicroAt(-1, 0);
            updateMicroAt(-1, 1);
            updateMicroAt(-1, -1);

            updateMicroAt(0, 0);
            updateMicroAt(0, 1);
            updateMicroAt(0, -1);

            updateMicroAt(1, 0);
            updateMicroAt(1, 1);
            updateMicroAt(1, -1);

            int value = cellHeuristics[4];
            Direction moveDirection = Direction.CENTER;

            if (cellHeuristics[0] > value) {
                value = cellHeuristics[0];
                moveDirection = Direction.SOUTHWEST;
            }

            if (cellHeuristics[1] > value) {
                value = cellHeuristics[1];
                moveDirection = Direction.SOUTH;
            }

            if (cellHeuristics[2] > value) {
                value = cellHeuristics[2];
                moveDirection = Direction.SOUTHEAST;
            }

            if (cellHeuristics[3] > value) {
                value = cellHeuristics[3];
                moveDirection = Direction.WEST;
            }

            if (cellHeuristics[5] > value) {
                value = cellHeuristics[5];
                moveDirection = Direction.EAST;
            }

            if (cellHeuristics[6] > value) {
                value = cellHeuristics[6];
                moveDirection = Direction.NORTHWEST;
            }

            if (cellHeuristics[7] > value) {
                value = cellHeuristics[7];
                moveDirection = Direction.NORTH;
            }

            if (cellHeuristics[8] > value) {
                value = cellHeuristics[8];
                moveDirection = Direction.NORTHEAST;
            }

            if (moveDirection != Direction.CENTER) {
                if (rc.canTurn() && rc.canMove(moveDirection)) {
                    MapLocation targetSquare = Globals.location.add(moveDirection);

                    Direction turnForBetterMicro = null;

                    for (RobotInfo info : enemyInfos) {
                        MapLocation enemyLocation = info.getLocation();

                        if (enemyLocation.isAdjacentTo(targetSquare)) {
                            turnForBetterMicro = Utils.getDirectionTo(targetSquare, enemyLocation);

                            break;
                        }
                    }

                    if (turnForBetterMicro != null) {
                        rc.turn(turnForBetterMicro);
                    }
                }

                if (rc.canTurn())
                    rc.turn(moveDirection);

                if (rc.canMove(moveDirection))
                    rc.move(moveDirection);
            }

            Globals.update();

            RobotInfo closestEnemy = null;
            int closestEnemyDistance = 0;

            for (RobotInfo info : enemyInfos) {
                MapLocation enemyLocation = info.getLocation();
                int enemyDistance = Globals.location.distanceSquaredTo(enemyLocation);

                if (closestEnemy == null || enemyDistance < closestEnemyDistance) {
                    closestEnemy = info;
                    closestEnemyDistance = enemyDistance;
                }
            }

            if (rc.canThrowRat()) {
                rc.throwRat();

                exhaustTimer = EXHAUSTION_TIME;
            } else {
                if (closestEnemy != null) {
                    MapLocation closestEnemyLocation = closestEnemy.getLocation();
                    Direction closestEnemyDirection = Utils.getDirectionTo(Globals.location, closestEnemyLocation);

                    MapLocation inFrontOfClosestEnemyLocation = closestEnemyLocation.add(closestEnemy.getDirection());
                    MapLocation towardsEnemyLocation = Globals.location.add(closestEnemyDirection);
                    MapLocation rightEnemyLocation = Globals.location.add(closestEnemyDirection.rotateRight());
                    MapLocation leftEnemyLocation = Globals.location.add(closestEnemyDirection.rotateLeft());

                    MapInfo[] mapInfos = rc.senseNearbyMapInfos(Globals.location);
                    int nearbyTrapCount = 0;

                    for (MapInfo info : mapInfos) {
                        if (info.getTrap() == TrapType.RAT_TRAP)
                            nearbyTrapCount++;
                    }

                    if (closestEnemy.getType() != UnitType.RAT_KING && nearbyTrapCount < 2 && rc.getAllCheese() > 500) {
                        if (rc.canPlaceRatTrap(inFrontOfClosestEnemyLocation)) {
                            rc.placeRatTrap(inFrontOfClosestEnemyLocation);

                            exhaustTimer = EXHAUSTION_TIME;
                        } else if (rc.canPlaceRatTrap(towardsEnemyLocation)) {
                            rc.placeRatTrap(towardsEnemyLocation);

                            exhaustTimer = EXHAUSTION_TIME;
                        } else if (rc.canPlaceRatTrap(rightEnemyLocation)) {
                            rc.placeRatTrap(rightEnemyLocation);

                            exhaustTimer = EXHAUSTION_TIME;
                        } else if (rc.canPlaceRatTrap(leftEnemyLocation)) {
                            rc.placeRatTrap(leftEnemyLocation);

                            exhaustTimer = EXHAUSTION_TIME;
                        }
                    }

                    for (RobotInfo info : enemyInfos) {
                        MapLocation enemyLocation = info.getLocation();

                        if (enemyLocation.isAdjacentTo(Globals.location) || (info.getType() == UnitType.RAT_KING
                                && Utils.nearRatKing(Globals.location, enemyLocation))) {
                            Direction enemyDirection = Utils.getDirectionTo(Globals.location, enemyLocation);
                            MapLocation enemyDirectionLocation = Globals.location.add(enemyDirection);

                            if (rc.canCarryRat(enemyLocation)) {
                                rc.carryRat(enemyLocation);

                                exhaustTimer = EXHAUSTION_TIME;

                                break;
                            } else if (rc.canAttack(enemyDirectionLocation)) {
                                rc.attack(enemyDirectionLocation);

                                exhaustTimer = EXHAUSTION_TIME;

                                break;
                            }
                        }
                    }
                }
            }

            if(closestEnemy != null) {
                rc.squeak(Communications.generateMicroSqueak(closestEnemy.getLocation()));
            }
        }

        if(exhaustTimer <= 0) {
            cooldownTimer = COOLDOWN_TIME;

            timer = 0;
        }

        rc.setIndicatorString("Micro timer: " + timer + " exhaust: " + exhaustTimer + " NW: " + (int)cellHeuristics[0] + " N: " + (int)cellHeuristics[1] + " NE: " + (int)cellHeuristics[2] + " W: " + (int)cellHeuristics[3] + " C: " + (int)cellHeuristics[4] + " E: " + (int)cellHeuristics[5] + " SW: " + (int)cellHeuristics[6] + " S: " + (int)cellHeuristics[7] + " SE: " + (int)cellHeuristics[9]);
    }

    private static void updateMicroAt(int dx, int dy) throws GameActionException {
        int access = (dy + 1) * 3 + (dx + 1);

        cellHeuristics[access] = (char) 200;

        if (dx == 0 && dy == 0)
            cellHeuristics[access] = (char) 201;

        MapLocation location = Globals.location.translate(dx, dy);

        int health = Globals.rc.getHealth();

        for (RobotInfo info : enemyInfos) {
            if(health - info.health >= -10 || info.getType() == UnitType.RAT_KING) {
                cellHeuristics[access] += -Math.sqrt(location.distanceSquaredTo(info.getLocation())) * 3;
            } else {
                cellHeuristics[access] += Math.sqrt(location.distanceSquaredTo(info.getLocation())) * 3;
            }
        }

        for (RobotInfo info : allyInfos) {
            cellHeuristics[access] += -Math.sqrt(location.distanceSquaredTo(info.getLocation())) * 2;

            if(info.getLocation().isAdjacentTo(location)) {
                cellHeuristics[access] -= 40;
            }
        }

        for (Message message : Globals.squeaks) {
            int data = message.getBytes();

            if(data >> 28 == 3) { // is micro squeak
                MapLocation enemyLocation = Communications.decodeMicroSqueak(data);
                MapLocation allyLocation = message.getSource();

                cellHeuristics[access] += -Math.sqrt(location.distanceSquaredTo(enemyLocation)) * 3;
                cellHeuristics[access] += -Math.sqrt(location.distanceSquaredTo(allyLocation)) * 2;
            }
        }

        MapLocation ratKingLocation = Communications.getKingLocation();
        Direction awayFromKing = Utils.flip(Utils.getDirectionTo(Globals.location, ratKingLocation));
        cellHeuristics[access] -= Math.min(Math.sqrt(location.distanceSquaredTo(Globals.location.add(awayFromKing))),
                10);

        if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && rc.senseRobotAtLocation(location) != null)
            cellHeuristics[access] += -30;
        if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && !rc.sensePassability(location))
            cellHeuristics[access] = (char) 0;
        if (!rc.onTheMap(location))
            cellHeuristics[access] = (char) 0;

        int displayValue = Math.max(((int) cellHeuristics[access] - 150) * 5, 0);
        if (rc.onTheMap(location))
            rc.setIndicatorDot(location, displayValue, displayValue, displayValue);
    }
}
