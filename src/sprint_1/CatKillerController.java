package sprint_1;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.Team;

public class CatKillerController {
    public static Random random = new Random();

    public static MapLocation spawnLocation;

    public static MapLocation targetLocation;
    public static RobotController rc;

    public static boolean lookLeft = false;

    private static void senseEnvironment() throws GameActionException {
        MapInfo[] mapInfos = rc.senseNearbyMapInfos();

        for(MapInfo mapInfo: mapInfos) {
            if(mapInfo.isWall()) {
                Map.update(mapInfo.getMapLocation(), false);
            } else if(!mapInfo.isPassable() && (!mapInfo.isDirt() || rc.getRoundNum() < 20)) {
                Map.updateTemporary(mapInfo.getMapLocation(), false);
            }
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
    public static void moveTrap(Direction direction) throws GameActionException {
        if (direction != null) {
            if (rc.canMove(direction)) {
                rc.move(direction);
            } else {
                Map.update(Globals.location.add(direction), false);
            }
        }
    }

    public static void run(RobotController rc) throws GameActionException {
        CatKillerController.rc = rc;

        spawnLocation = Globals.location;

        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));

        int spawnRound = rc.getRoundNum();
        
        while (true) {
            Globals.update();
            Globals.updateSqueaks();

            Cats.tick();
            Map.tick();

            for (Message message : Globals.squeaks) {
                int data = message.getBytes();

                if(data >> 28 == 4) { // is cat squeak
                    Cats.seeCat(Communications.readCatSqueakLocation(data), Communications.readCatSqueakDirection(data), -1);
                }
            }

            for (Message message : Globals.immediateSqueaks) {
                int data = message.getBytes();

                if(data >> 28 == 4) { // is cat squeak
                    Cats.seeCat(Communications.readCatSqueakLocation(data), Communications.readCatSqueakDirection(data), -1);
                }
            }

            Cats.lookForCat();

            if(!Cats.canSeeCat()) BabyController.run(rc);
            
            senseEnvironment();

            boolean panicMode = Communications.getPanicMode();
            MapLocation kingLocation = Communications.getKingLocation();
            boolean shouldCatTrap = false;

            if(panicMode && Utils.manhatanDistance(Globals.location, kingLocation) < 6) {
                if(rc.isMovementReady()) {
                    targetLocation = Utils.clampOnMap(kingLocation.translate((Globals.location.x - kingLocation.x) * 10, (Globals.location.y - kingLocation.y) * 10));

                    rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);

                    Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                    moveSmart(direction);
                }
            } else {
                boolean attacked = false;

                if(Cats.lastSeenLocation != null) {
                    int randomValue = random.nextInt(4);
                    Direction behind = Cats.lastSeenFacing.opposite();

                    switch(randomValue){
                        case 0:
                            targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.add(behind));
                            break;
                        case 1:
                            targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.translate(1, 0).add(behind));
                            break;
                        case 2:
                            targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.translate(0, 1).add(behind));
                            break;
                        case 3:
                            targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.translate(1, 1).add(behind));
                            break;
                    }

                    Direction catDir = Cats.lastSeenFacing;
                    MapLocation me = Globals.location;
                    MapLocation base = Cats.lastSeenLocation;

                    boolean inFront =
                        base.directionTo(me) == catDir
                        || base.translate(1, 0).directionTo(me) == catDir
                        || base.translate(0, 1).directionTo(me) == catDir
                        || base.translate(1, 1).directionTo(me) == catDir;

                    int minDist =
                        Math.min(
                            Math.min(
                                Utils.limmyDistance(me, base),
                                Utils.limmyDistance(me, base.translate(1, 0))
                            ),
                            Math.min(
                                Utils.limmyDistance(me, base.translate(0, 1)),
                                Utils.limmyDistance(me, base.translate(1, 1))
                            )
                        );

                    if (inFront && minDist <= 2) {
                        targetLocation = Utils.clampOnMap(me.add(catDir));
                        shouldCatTrap = true;
                    }                    
                }else{
                    return;
                }

                RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                int cheeseToUse = rc.getGlobalCheese()>400||rc.getRawCheese()>2?2:0;

                for(RobotInfo catInfo: catInfos) {
                    if(attacked || shouldCatTrap) {
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation())) {
                        rc.attack(catInfo.getLocation(), cheeseToUse);
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                        rc.attack(catInfo.getLocation().translate(1, 0), cheeseToUse);
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                        rc.attack(catInfo.getLocation().translate(1, 1), cheeseToUse);
                        attacked = true;
                        break;
                    }

                    if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                        rc.attack(catInfo.getLocation().translate(0, 1), cheeseToUse);
                        attacked = true;
                        break;
                    }
                }

                if (rc.isMovementReady()) {
                    Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                    if (Pathfinding.failed) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }
                    if(!shouldCatTrap){
                        moveDumb(direction);
                    }else{
                        moveTrap(direction);
                    }
                    
                    if(shouldCatTrap&&!attacked){
                        if(rc.canPlaceCatTrap(Globals.location)){
                            rc.placeCatTrap(Globals.location);
                            attacked=true;
                        }
                    }

                }

                Globals.update();

                if (!attacked) {
                    catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                    for(RobotInfo catInfo: catInfos) {
                        if(attacked) {
                            break;
                        }
                        // if(rc.canPlaceCatTrap(rc.getLocation())){
                        //     rc.placeCatTrap(rc.getLocation());
                        //     attacked = true;
                        //     break;
                        // }
                        if(rc.canAttack(catInfo.getLocation())) {
                            rc.attack(catInfo.getLocation(), cheeseToUse);
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                            rc.attack(catInfo.getLocation().translate(1, 0), cheeseToUse);
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                            rc.attack(catInfo.getLocation().translate(1, 1), cheeseToUse);
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                            rc.attack(catInfo.getLocation().translate(0, 1), cheeseToUse);
                            attacked = true;
                            break;
                        }
                    }
                }
                

                if (Globals.location.equals(targetLocation)) {
                    targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                }
            }

            if(rc.getRoundNum() - spawnRound > 150 || rc.getHealth()<=40){
                return;
            }

            rc.setIndicatorString("We, the unwilling, led by the unqualified, have done so much, with so little, for so long, that we now achieve the impossible with nothing.");
            
            Clock.yield();
        }
    }
}