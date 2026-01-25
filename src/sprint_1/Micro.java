package sprint_1;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.UnitType;

public class Micro {
    public static final int EXHAUSTION_TIME = 25;
    public static final int COMBAT_TIME = 5;
    public static final int COOLDOWN_TIME = 5;

    public static int timer = 0;
    public static int exhaustTimer = 0;
    public static int cooldownTimer = 0;

    public static RobotInfo[] enemyInfos;
    public static RobotInfo[] allyInfos;
    public static RobotInfo[] catInfos;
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

    private static int scoreEnemy(MapLocation location, RobotInfo info) {
        MapLocation enemyLocation = info.location;
        Direction enemyFacing = info.direction;

        if(info.type == UnitType.RAT_KING) return 500;

        if(!location.equals(enemyLocation.add(enemyFacing)) && !location.equals(enemyLocation.add(enemyFacing.rotateLeft())) && !location.equals(enemyLocation.add(enemyFacing.rotateRight()))) return 300 - info.health;

        return 100 - info.health;
    }

    public static void runMicro(RobotInfo[] enemyInfos) throws GameActionException {
        Micro.enemyInfos = enemyInfos;

        timer--;
        exhaustTimer--;

        allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);

        cellHeuristics = Constants.nullString4096.toCharArray();

        RobotInfo carryingUnit = rc.getCarrying();

        if(carryingUnit != null && rc.isActionReady()) {
            updateThrowingMicroAt(-1, -1);
            updateThrowingMicroAt(0, -1);
            updateThrowingMicroAt(1, -1);

            updateThrowingMicroAt(-1, 0);
            updateThrowingMicroAt(1, 0);

            updateThrowingMicroAt(-1, 1);
            updateThrowingMicroAt(0, 1);
            updateThrowingMicroAt(1, 1);

            int value = cellHeuristics[9];
            Direction throwDirection = Direction.SOUTHWEST;

            if (cellHeuristics[10] > value) {
                value = cellHeuristics[10];
                throwDirection = Direction.SOUTH;
            }

            if (cellHeuristics[11] > value) {
                value = cellHeuristics[11];
                throwDirection = Direction.SOUTHEAST;
            }

            if (cellHeuristics[12] > value) {
                value = cellHeuristics[12];
                throwDirection = Direction.WEST;
            }

            if (cellHeuristics[14] > value) {
                value = cellHeuristics[14];
                throwDirection = Direction.EAST;
            }

            if (cellHeuristics[15] > value) {
                value = cellHeuristics[15];
                throwDirection = Direction.NORTHWEST;
            }

            if (cellHeuristics[16] > value) {
                value = cellHeuristics[16];
                throwDirection = Direction.NORTH;
            }

            if (cellHeuristics[17] > value) {
                value = cellHeuristics[17];
                throwDirection = Direction.NORTHEAST;
            }

            if(rc.canTurn(throwDirection)) {
                rc.turn(throwDirection);
                
                if(rc.canThrowRat()) rc.throwRat();

                exhaustTimer = EXHAUSTION_TIME;
            } else {
                if(rc.canThrowRat()) rc.throwRat();

                exhaustTimer = EXHAUSTION_TIME;
            }
        }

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

        MapLocation targetLocation = Globals.location;

        if (moveDirection != Direction.CENTER && rc.canMove(moveDirection)) {
            targetLocation = Globals.location.add(moveDirection);
        }

        RobotInfo closestEnemy = null;
        int closestEnemyDistance = 0;
        int closestEnemyScore = 0;
        MapLocation closestEnemyLocation = null;

        for (RobotInfo info : enemyInfos) {
            MapLocation enemyLocation = info.getLocation();

            if(info.type == UnitType.RAT_KING) enemyLocation = enemyLocation.add(Utils.getDirectionTo(enemyLocation, targetLocation));

            int enemyDistance = Utils.limmyDistance(targetLocation, enemyLocation);
            int enemyScore = scoreEnemy(targetLocation, info);

            if (closestEnemy == null || (enemyDistance < closestEnemyDistance || (enemyDistance == closestEnemyDistance && enemyScore > closestEnemyScore))) {
                closestEnemy = info;
                closestEnemyDistance = enemyDistance;
                closestEnemyScore = enemyScore;
                closestEnemyLocation = enemyLocation;
            }
        }

        if (moveDirection != Direction.CENTER) {
            boolean dontTurn = false;

            if (closestEnemy != null && closestEnemyDistance == 1 && (!targetLocation.add(moveDirection).equals(closestEnemyLocation) || !targetLocation.add(moveDirection.rotateLeft()).equals(closestEnemyLocation) || !targetLocation.add(moveDirection.rotateRight()).equals(closestEnemyLocation))) {
                dontTurn = true;
            }

            if(rc.canThrowRat()) dontTurn = true;

            if (!dontTurn && rc.canTurn())
                rc.turn(moveDirection);

            if (rc.canMove(moveDirection))
                rc.move(moveDirection);
        }

        Globals.update(); 

        Direction facing = rc.getDirection();

        if(rc.canTurn() && closestEnemy != null) {
            rc.turn(Utils.getDirectionTo(Globals.location, closestEnemyLocation));
        }

        if (closestEnemy != null) {
            BabyController.pickupClosestCheese();

            if (rc.canCarryRat(closestEnemyLocation)) {
                rc.carryRat(closestEnemyLocation);

                exhaustTimer = EXHAUSTION_TIME;
            }

            if (rc.canAttack(closestEnemyLocation)) {
                rc.attack(closestEnemyLocation, rc.getRawCheese());

                exhaustTimer = EXHAUSTION_TIME;
            }

            if(Utils.limmyDistance(Globals.location, closestEnemyLocation) == 2 && rc.canPlaceRatTrap(rc.getLocation().add(rc.getDirection()))) {
                rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
            }
        } else {
            for(int x = -1; x <= 1; x++) {
                for(int y = -1; y <= 1; y++) {
                    MapLocation location = Globals.location.translate(x, y);

                    if(rc.canAttack(location)) {
                        rc.attack(location);

                        if(rc.canTurn()) rc.turn(Utils.getDirectionTo(Globals.location, location));
                    }
                }
            }

            if(rc.getCarrying() != null) timer = 0;
        }

        if(rc.canTurn()) rc.turn(facing.opposite());

        if(closestEnemy != null) {
            rc.squeak(Communications.generateMicroSqueak(closestEnemy.getLocation()));
        }

        if(exhaustTimer <= 0) {
            cooldownTimer = COOLDOWN_TIME;

            timer = 0;
        }

        if(cellHeuristics == null) {
            rc.setIndicatorString("Micro timer: " + timer + " exhaust: " + exhaustTimer);
        } else {
            rc.setIndicatorString("Micro timer: " + timer + " exhaust: " + exhaustTimer + " SW: " + (int)cellHeuristics[0] + " S: " + (int)cellHeuristics[1] + " SE: " + (int)cellHeuristics[2] + " W: " + (int)cellHeuristics[3] + " C: " + (int)cellHeuristics[4] + " E: " + (int)cellHeuristics[5] + " NW: " + (int)cellHeuristics[6] + " N: " + (int)cellHeuristics[7] + " NE: " + (int)cellHeuristics[8]);
        }
    }

    private static void updateMicroAt(int dx, int dy) throws GameActionException {
        int access = (dy + 1) * 3 + (dx + 1);

        cellHeuristics[access] = (char) 2000;

        Direction facing = rc.getDirection();

        if (dx == facing.dx && dy == facing.dy)
            cellHeuristics[access] = (char) 2001;

        MapLocation location = Globals.location.translate(dx, dy);
        Direction direction = Direction.fromDelta(dx, dy);

        if ((dx != 0 || dy != 0) && !rc.canMove(direction)) {
            cellHeuristics[access] = 0;
            
            return;
        }

        RobotInfo closestEnemy = null;
        int closestEnemyDistance = 9999;

        int enemyActors = 0;

        for (RobotInfo info : enemyInfos) {
            MapLocation enemyLocation = info.getLocation();

            int distance = Utils.limmyDistance(location, enemyLocation);

            if(distance < closestEnemyDistance) {
                closestEnemy = info;
                closestEnemyDistance = distance;
            }

            // cellHeuristics[access] += -distance * 3;

            Direction enemyFacing = info.getDirection();

            if(distance <= 2) {
                enemyActors++;
            }

            if(location.isAdjacentTo(enemyLocation) && !location.equals(enemyLocation.add(enemyFacing))) {
                cellHeuristics[access] += 5;
            }

            if(location.isAdjacentTo(enemyLocation) && !location.equals(enemyLocation.add(enemyFacing)) && !location.equals(enemyLocation.add(enemyFacing.rotateLeft())) && !location.equals(enemyLocation.add(enemyFacing.rotateRight()))) {
                cellHeuristics[access] += 30;
            }

            if(location.isAdjacentTo(enemyLocation) && (location.equals(enemyLocation.add(enemyFacing)) || location.equals(enemyLocation.add(enemyFacing.rotateLeft())) || location.equals(enemyLocation.add(enemyFacing.rotateRight()))) && (location.x != enemyLocation.x && location.y != enemyLocation.y)) {
                cellHeuristics[access] += 10;
            }

            if(distance == 2 && info.type == UnitType.BABY_RAT) {
                cellHeuristics[access] -= 30;
            }
        }

        if(enemyActors > 1) cellHeuristics[access] -= enemyActors * 50;

        if(closestEnemy != null) {
            if(rc.isActionReady()) {
                cellHeuristics[access] += -closestEnemyDistance * 3;
            } else {
                cellHeuristics[access] += closestEnemyDistance * 2;
            }
        }

        RobotInfo closestAlly = null;
        int closestAllyDistance = 9999;
 
        for (RobotInfo info : allyInfos) {
            int distance = Utils.limmyDistance(location, info.getLocation());

            if(distance < closestAllyDistance) {
                closestAlly = info;
                closestAllyDistance = distance;
            }
        }

        if(closestAlly != null) {
            cellHeuristics[access] += -closestAllyDistance * 2;
        }

        for (Message message : Globals.squeaks) {
            int data = message.getBytes();

            if(data >> 28 == 3) { // is micro squeak
                MapLocation enemyLocation = Communications.decodeMicroSqueak(data);
                MapLocation allyLocation = message.getSource();

                cellHeuristics[access] += -Utils.limmyDistance(location, enemyLocation) * 3;
                cellHeuristics[access] += -Utils.limmyDistance(location, allyLocation) * 2;
            }
        }

        MapLocation ratKingLocation = Communications.getKingLocation();
        Direction awayFromKing = Utils.flip(Utils.getDirectionTo(Globals.location, ratKingLocation));
        cellHeuristics[access] -= Math.min(Math.sqrt(location.distanceSquaredTo(Globals.location.add(awayFromKing))), 10);
        cellHeuristics[access] -= Math.min(Utils.limmyDistance(location, Globals.location.add(awayFromKing)), 10);

        // if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && rc.senseRobotAtLocation(location) != null)
        //     cellHeuristics[access] += -30;
        // if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && !rc.sensePassability(location))
        //     cellHeuristics[access] = (char) 0;
        // if (!rc.onTheMap(location))
        //     cellHeuristics[access] = (char) 0;
    }

    private static void updateThrowingMicroAt(int dx, int dy) throws GameActionException {
        int access = (dy + 1) * 3 + (dx + 1) + 9;

        cellHeuristics[access] = (char) 200;

        Direction facing = rc.getDirection();

        if (dx == facing.dx && dy == facing.dy)
            cellHeuristics[access] = (char) 201;

        MapLocation location = Globals.location.translate(dx, dy);

        for (RobotInfo info : enemyInfos) {
            MapLocation enemyLocation = info.getLocation();

            if(info.getType() == UnitType.RAT_KING) {
                if(Utils.limmyDistance(Globals.location.translate(dx * 3, dy * 3), enemyLocation) <= 1) {
                    cellHeuristics[access] += 60;
                }
            } else {
                if(enemyLocation == Globals.location.translate(dx * 2, dy * 2)) {
                    cellHeuristics[access] += 10;
                    
                    rc.setIndicatorLine(Globals.location, enemyLocation, 255, 0, 0);
                }

                if(enemyLocation == Globals.location.translate(dx * 3, dy * 3)) {
                    cellHeuristics[access] += 4;
                    
                    rc.setIndicatorLine(Globals.location, enemyLocation, 255, 0, 0);
                }

                if(enemyLocation == Globals.location.translate(dx * 4, dy * 4)) {
                    cellHeuristics[access] += 1;
                    
                    rc.setIndicatorLine(Globals.location, enemyLocation, 255, 0, 0);
                }
            }
        }

        for (RobotInfo info : allyInfos) {
            MapLocation allyLocation = info.getLocation();

            if(allyLocation == Globals.location.translate(dx * 2, dy * 2)) {
                cellHeuristics[access] -= 10;
                
                rc.setIndicatorLine(Globals.location, allyLocation, 0, 255, 0);
            }

            if(allyLocation == Globals.location.translate(dx * 3, dy * 3)) {
                cellHeuristics[access] -= 4;
                
                rc.setIndicatorLine(Globals.location, allyLocation, 0, 255, 0);
            }

            if(allyLocation == Globals.location.translate(dx * 4, dy * 4)) {
                cellHeuristics[access] -= 1;
                
                rc.setIndicatorLine(Globals.location, allyLocation, 0, 255, 0);
            }
        }

        if(!rc.onTheMap(Globals.location.translate(dx * 2, dy * 2)) || !Map.passable(Globals.location.translate(dx * 2, dy * 2))) {
            cellHeuristics[access] += 40;                
        }

        if(!rc.onTheMap(Globals.location.translate(dx * 3, dy * 3)) || !Map.passable(Globals.location.translate(dx * 3, dy * 3))) {
            cellHeuristics[access] += 30;                
        }

        if(!rc.onTheMap(Globals.location.translate(dx * 4, dy * 4)) || !Map.passable(Globals.location.translate(dx * 4, dy * 4))) {
            cellHeuristics[access] += 20;                
        }

        if(!rc.onTheMap(Globals.location.translate(dx * 5, dy * 5)) || !Map.passable(Globals.location.translate(dx * 5, dy * 5))) {
            cellHeuristics[access] += 10;                
        }

        if(!rc.onTheMap(Globals.location.translate(dx * 6, dy * 6)) || !Map.passable(Globals.location.translate(dx * 6, dy * 6))) {
            cellHeuristics[access] += 10;                
        }

        MapLocation ratKingLocation = Communications.getKingLocation();

        if(Utils.limmyDistance(Globals.location.translate(dx * 3, dy * 3), ratKingLocation) <= 1) cellHeuristics[access] = 0;

        if(rc.isMovementReady()) {
            if(!rc.canMove(Direction.fromDelta(dx, dy))) cellHeuristics[access] = 0;
        } else if (!rc.onTheMap(location)) {
                cellHeuristics[access] = (char) 0;
        } else {
            if (!rc.canSenseLocation(location))
                cellHeuristics[access] -= 20;

            if (rc.canSenseLocation(location) && rc.senseRobotAtLocation(location) != null)
                cellHeuristics[access] = 0;

            if (rc.canSenseLocation(location) && !rc.sensePassability(location))
                cellHeuristics[access] = (char) 0;
        }
    }

    public static void runDefensiveMicro(RobotInfo[] enemyInfos) throws GameActionException {
        Micro.enemyInfos = enemyInfos;

        timer--;
        exhaustTimer--;

        allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);

        cellHeuristics = Constants.nullString4096.toCharArray();

        RobotInfo carryingUnit = rc.getCarrying();

        if(carryingUnit != null && rc.isActionReady()) {
            updateThrowingMicroAt(-1, -1);
            updateThrowingMicroAt(0, -1);
            updateThrowingMicroAt(1, -1);

            updateThrowingMicroAt(-1, 0);
            updateThrowingMicroAt(1, 0);

            updateThrowingMicroAt(-1, 1);
            updateThrowingMicroAt(0, 1);
            updateThrowingMicroAt(1, 1);

            int value = cellHeuristics[9];
            Direction throwDirection = Direction.SOUTHWEST;

            if (cellHeuristics[10] > value) {
                value = cellHeuristics[10];
                throwDirection = Direction.SOUTH;
            }

            if (cellHeuristics[11] > value) {
                value = cellHeuristics[11];
                throwDirection = Direction.SOUTHEAST;
            }

            if (cellHeuristics[12] > value) {
                value = cellHeuristics[12];
                throwDirection = Direction.WEST;
            }

            if (cellHeuristics[14] > value) {
                value = cellHeuristics[14];
                throwDirection = Direction.EAST;
            }

            if (cellHeuristics[15] > value) {
                value = cellHeuristics[15];
                throwDirection = Direction.NORTHWEST;
            }

            if (cellHeuristics[16] > value) {
                value = cellHeuristics[16];
                throwDirection = Direction.NORTH;
            }

            if (cellHeuristics[17] > value) {
                value = cellHeuristics[17];
                throwDirection = Direction.NORTHEAST;
            }

            if(rc.canTurn(throwDirection)) {
                rc.turn(throwDirection);
                
                if(rc.canThrowRat()) rc.throwRat();

                exhaustTimer = EXHAUSTION_TIME;
            } else {
                if(rc.canThrowRat()) rc.throwRat();

                exhaustTimer = EXHAUSTION_TIME;
            }
        }

        updateDefensiveMicroAt(-1, 0);
        updateDefensiveMicroAt(-1, 1);
        updateDefensiveMicroAt(-1, -1);

        updateDefensiveMicroAt(0, 0);
        updateDefensiveMicroAt(0, 1);
        updateDefensiveMicroAt(0, -1);

        updateDefensiveMicroAt(1, 0);
        updateDefensiveMicroAt(1, 1);
        updateDefensiveMicroAt(1, -1);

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

        MapLocation targetLocation = Globals.location;

        if (moveDirection != Direction.CENTER && rc.canMove(moveDirection)) {
            targetLocation = Globals.location.add(moveDirection);
        }

        RobotInfo closestEnemy = null;
        int closestEnemyDistance = 0;
        int closestEnemyScore = 0;
        MapLocation closestEnemyLocation = null;

        for (RobotInfo info : enemyInfos) {
            MapLocation enemyLocation = info.getLocation();

            if(info.type == UnitType.RAT_KING) enemyLocation = enemyLocation.add(Utils.getDirectionTo(enemyLocation, targetLocation));

            int enemyDistance = Utils.limmyDistance(targetLocation, enemyLocation);
            int enemyScore = scoreEnemy(targetLocation, info);

            if (closestEnemy == null || (enemyDistance < closestEnemyDistance || (enemyDistance == closestEnemyDistance && enemyScore > closestEnemyScore))) {
                closestEnemy = info;
                closestEnemyDistance = enemyDistance;
                closestEnemyScore = enemyScore;
                closestEnemyLocation = enemyLocation;
            }
        }

        if (moveDirection != Direction.CENTER) {
            boolean dontTurn = false;

            if (closestEnemy != null && closestEnemyDistance == 1 && (!targetLocation.add(moveDirection).equals(closestEnemyLocation) || !targetLocation.add(moveDirection.rotateLeft()).equals(closestEnemyLocation) || !targetLocation.add(moveDirection.rotateRight()).equals(closestEnemyLocation))) {
                dontTurn = true;
            }

            if(rc.canThrowRat()) dontTurn = true;

            if (!dontTurn && rc.canTurn())
                rc.turn(moveDirection);

            if (rc.canMove(moveDirection))
                rc.move(moveDirection);
        }

        Globals.update(); 

        Direction facing = rc.getDirection();

        if(rc.canTurn() && closestEnemy != null) {
            rc.turn(Utils.getDirectionTo(Globals.location, closestEnemyLocation));
        }

        if (closestEnemy != null) {
            BabyController.pickupClosestCheese();

            if (rc.canCarryRat(closestEnemyLocation)) {
                rc.carryRat(closestEnemyLocation);

                exhaustTimer = EXHAUSTION_TIME;
            }

            if (rc.canAttack(closestEnemyLocation)) {
                rc.attack(closestEnemyLocation);

                exhaustTimer = EXHAUSTION_TIME;
            }

            if(Utils.limmyDistance(Globals.location, closestEnemyLocation) == 2 && rc.canPlaceRatTrap(rc.getLocation().add(rc.getDirection()))) {
                rc.placeRatTrap(rc.getLocation().add(rc.getDirection()));
            }
        } else {
            for(int x = -1; x <= 1; x++) {
                for(int y = -1; y <= 1; y++) {
                    MapLocation location = Globals.location.translate(x, y);

                    if(rc.canAttack(location)) {
                        rc.attack(location);

                        if(rc.canTurn()) rc.turn(Utils.getDirectionTo(Globals.location, location));
                    }
                }
            }
        }

        if(rc.canTurn()) rc.turn(facing.opposite());

        if(closestEnemy != null) {
            rc.squeak(Communications.generateMicroSqueak(closestEnemy.getLocation()));
        }

        if(exhaustTimer <= 0) {
            cooldownTimer = COOLDOWN_TIME;

            timer = 0;
        }

        if(cellHeuristics == null) {
            rc.setIndicatorString("Def Micro timer: " + timer + " exhaust: " + exhaustTimer);
        } else {
            rc.setIndicatorString("Def Micro timer: " + timer + " exhaust: " + exhaustTimer + " SW: " + (int)cellHeuristics[9] + " S: " + (int)cellHeuristics[10] + " SE: " + (int)cellHeuristics[11] + " W: " + (int)cellHeuristics[12] + " C: " + (int)cellHeuristics[13] + " E: " + (int)cellHeuristics[14] + " NW: " + (int)cellHeuristics[15] + " N: " + (int)cellHeuristics[16] + " NE: " + (int)cellHeuristics[17]);
        }
    }

    private static void updateDefensiveMicroAt(int dx, int dy) throws GameActionException {
        int access = (dy + 1) * 3 + (dx + 1);

        cellHeuristics[access] = (char) 200;

        Direction facing = rc.getDirection();

        if (dx == facing.dx && dy == facing.dy)
            cellHeuristics[access] = (char) 201;

        MapLocation location = Globals.location.translate(dx, dy);

        for (RobotInfo info : enemyInfos) {
            MapLocation enemyLocation = info.getLocation();

            int distance = Utils.limmyDistance(location, enemyLocation);

            cellHeuristics[access] += -distance * 3;

            Direction enemyFacing = info.getDirection();

            if(location.isAdjacentTo(enemyLocation) && !location.equals(enemyLocation.add(enemyFacing))) {
                cellHeuristics[access] += 5;
            }

            if(location.isAdjacentTo(enemyLocation) && !location.equals(enemyLocation.add(enemyFacing)) && !location.equals(enemyLocation.add(enemyFacing.rotateLeft())) && !location.equals(enemyLocation.add(enemyFacing.rotateRight()))) {
                cellHeuristics[access] += 30;
            }

            if(location.isAdjacentTo(enemyLocation) && (location.equals(enemyLocation.add(enemyFacing)) || location.equals(enemyLocation.add(enemyFacing.rotateLeft())) || location.equals(enemyLocation.add(enemyFacing.rotateRight()))) && (location.x != enemyLocation.x && location.y != enemyLocation.y)) {
                cellHeuristics[access] += 10;
            }

            if(distance == 2 && info.type == UnitType.BABY_RAT) {
                cellHeuristics[access] -= 30;
            }

            // rc.setIndicatorLine(Globals.location, enemyLocation, 0, 0, 0);
        }

        for (RobotInfo info : allyInfos) {
            cellHeuristics[access] += -Utils.limmyDistance(location, info.getLocation()) * 2;

            // if(info.getLocation().isAdjacentTo(location)) {
            //     cellHeuristics[access] -= 15;
            // }

            // rc.setIndicatorLine(Globals.location, info.location, 50, 50, 50);
        }

        for (Message message : Globals.squeaks) {
            int data = message.getBytes();

            if(data >> 28 == 3) { // is micro squeak
                MapLocation enemyLocation = Communications.decodeMicroSqueak(data);
                MapLocation allyLocation = message.getSource();

                cellHeuristics[access] += -Utils.limmyDistance(location, enemyLocation) * 3;
                cellHeuristics[access] += -Utils.limmyDistance(location, allyLocation) * 2;

                // rc.setIndicatorLine(Globals.location, enemyLocation, 0, 0, 0);
                // rc.setIndicatorLine(Globals.location, allyLocation, 50, 50, 50);
            }
        }

        if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && rc.senseRobotAtLocation(location) != null)
            cellHeuristics[access] += -30;
        if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && !rc.sensePassability(location))
            cellHeuristics[access] = (char) 0;
        if (!rc.onTheMap(location))
            cellHeuristics[access] = (char) 0;
    }

    public static void runKingMicro(RobotInfo[] enemyInfos, RobotInfo[] catInfos) throws GameActionException {
        Micro.enemyInfos = enemyInfos;
        Micro.catInfos = catInfos;

        timer--;

        allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);

        cellHeuristics = Constants.nullString4096.toCharArray();

        updateKingMicroAt(-1, 0);
        updateKingMicroAt(-1, 1);
        updateKingMicroAt(-1, -1);

        updateKingMicroAt(0, 0);
        updateKingMicroAt(0, 1);
        updateKingMicroAt(0, -1);

        updateKingMicroAt(1, 0);
        updateKingMicroAt(1, 1);
        updateKingMicroAt(1, -1);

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

        if (rc.canMove(moveDirection)) rc.move(moveDirection);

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

        if (closestEnemy != null) {
            MapLocation closestEnemyLocation = closestEnemy.getLocation();
            Direction closestEnemyDirection = Utils.getDirectionTo(Globals.location, closestEnemyLocation);

            MapLocation inFrontOfClosestEnemyLocation = closestEnemyLocation.add(closestEnemy.getDirection());
            MapLocation towardsEnemyLocation = Globals.location.add(closestEnemyDirection).add(closestEnemyDirection);
            MapLocation rightEnemyLocation = Globals.location.add(closestEnemyDirection.rotateRight()).add(closestEnemyDirection.rotateRight());
            MapLocation leftEnemyLocation = Globals.location.add(closestEnemyDirection.rotateLeft()).add(closestEnemyDirection.rotateLeft());

            if (closestEnemy.getType() != UnitType.RAT_KING) {
                if (rc.canPlaceRatTrap(inFrontOfClosestEnemyLocation)) {
                    rc.placeRatTrap(inFrontOfClosestEnemyLocation);
                } else if (rc.canPlaceRatTrap(towardsEnemyLocation)) {
                    rc.placeRatTrap(towardsEnemyLocation);
                } else if (rc.canPlaceRatTrap(rightEnemyLocation)) {
                    rc.placeRatTrap(rightEnemyLocation);
                } else if (rc.canPlaceRatTrap(leftEnemyLocation)) {
                    rc.placeRatTrap(leftEnemyLocation);
                }
            }

            if(rc.canAttack(closestEnemyLocation)) rc.attack(closestEnemyLocation);
        }
        
        if(cellHeuristics == null) {
            rc.setIndicatorString("Micro timer: " + timer + " Cheese: " + rc.getAllCheese());
        } else {
            rc.setIndicatorString("Micro timer: " + " SW: " + (int)cellHeuristics[0] + " S: " + (int)cellHeuristics[1] + " SE: " + (int)cellHeuristics[2] + " W: " + (int)cellHeuristics[3] + " C: " + (int)cellHeuristics[4] + " E: " + (int)cellHeuristics[5] + " NW: " + (int)cellHeuristics[6] + " N: " + (int)cellHeuristics[7] + " NE: " + (int)cellHeuristics[9] + " Cheese: " + rc.getAllCheese());
        }
    }

    private static void updateKingMicroAt(int dx, int dy) throws GameActionException {
        int access = (dy + 1) * 3 + (dx + 1);

        cellHeuristics[access] = (char) 200;

        if (dx == 0 && dy == 0)
            cellHeuristics[access] = (char) 201;

        MapLocation location = Globals.location.translate(dx * 2, dy * 2);

        for (RobotInfo info : enemyInfos) {
            cellHeuristics[access] += Math.sqrt(location.distanceSquaredTo(info.getLocation())) * 3;
        }

        for (RobotInfo info : catInfos) {
            cellHeuristics[access] += Math.sqrt(location.distanceSquaredTo(info.getLocation())) * 7;
        }

        for (Message message : Globals.squeaks) {
            int data = message.getBytes();

            if(data >> 28 == 3) { // is micro squeak
                MapLocation enemyLocation = Communications.decodeMicroSqueak(data);

                cellHeuristics[access] += Math.sqrt(location.distanceSquaredTo(enemyLocation)) * 3;
            }
        }



        // (-1,-1)=0  (-1,0)=1  (-1,1)=2
        // ( 0,-1)=3  ( 0,0)=4  ( 0,1)=5
        // ( 1,-1)=6  ( 1,0)=7  ( 1,1)=8
        int key = (dx + 1) * 3 + (dy + 1);

        if (dx != 0 || dy != 0) {
            switch (key) {

                //(0,1)
                case 5:
                    if (!clear(-1, 2) || !clear(0, 2) || !clear(1, 2))
                        cellHeuristics[access] = 0;
                    break;

                //(0,-1)
                case 3:
                    if (!clear(-1, -2) || !clear(0, -2) || !clear(1, -2))
                        cellHeuristics[access] = 0;
                    break;

                //(1,0)
                case 7:
                    if (!clear(2, -1) || !clear(2, 0) || !clear(2, 1))
                        cellHeuristics[access] = 0;
                    break;

                //(-1,0)
                case 1:
                    if (!clear(-2, -1) || !clear(-2, 0) || !clear(-2, 1))
                        cellHeuristics[access] = 0;
                    break;

                //(1,1)
                case 8:
                    if (!clear(0, 2) || !clear(1, 2) || !clear(2, 2)
                    || !clear(2, 0) || !clear(2, 1))
                        cellHeuristics[access] = 0;
                    break;

                //(-1,1)
                case 2:
                    if (!clear(0, 2) || !clear(-1, 2) || !clear(-2, 2)
                    || !clear(-2, 0) || !clear(-2, 1))
                        cellHeuristics[access] = 0;
                    break;

                //(1,-1)
                case 6:
                    if (!clear(0, -2) || !clear(1, -2) || !clear(2, -2)
                    || !clear(2, 0) || !clear(2, -1))
                        cellHeuristics[access] = 0;
                    break;

                //(-1,-1)
                case 0:
                    if (!clear(0, -2) || !clear(-1, -2) || !clear(-2, -2)
                    || !clear(-2, 0) || !clear(-2, -1))
                        cellHeuristics[access] = 0;
                    break;
            }
        }
        
    }

    // checks for king if the relative location is clear for movement
    private static boolean clear(int x, int y) throws GameActionException {
        MapLocation m = Globals.location.translate(x, y);
        return rc.onTheMap(m) && rc.sensePassability(m) && rc.senseRobotAtLocation(m) == null;
    }
}
