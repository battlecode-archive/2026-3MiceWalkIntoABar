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
    public static void moveBait(Direction direction) throws GameActionException {
        if (direction != null) {
            if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

            if (rc.canMove(direction)) {
                rc.move(direction);
            } else {
                Map.update(Globals.location.add(direction), false);
            }

            if(rc.canTurn()) rc.turn(direction.opposite());
        }
    }

    private static void tryAttackCat(RobotInfo[] catInfos) throws GameActionException {
        for(RobotInfo catInfo: catInfos) {
            if(!rc.isActionReady()) break;
            int cheeseAmt = rc.getGlobalCheese() > 1000 ? 2 : 0;
            if(rc.canAttack(catInfo.getLocation())) {
                rc.attack(catInfo.getLocation(),cheeseAmt);

                break;
            }

            if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                rc.attack(catInfo.getLocation().translate(1, 0),cheeseAmt);

                break;
            }

            if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                rc.attack(catInfo.getLocation().translate(1, 1),cheeseAmt);

                break;
            }

            if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                rc.attack(catInfo.getLocation().translate(0, 1),cheeseAmt);

                break;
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

            MapLocation catLocation = Cats.lastSeenLocation;
            Direction catFacing = Cats.lastSeenFacing;
            MapLocation location = Globals.location;

            boolean shouldBait =
                catLocation.add(catFacing).equals(location)
                || catLocation.translate(1, 0).add(catFacing).equals(location)
                || catLocation.translate(0, 1).add(catFacing).equals(location)
                || catLocation.translate(1, 1).add(catFacing).equals(location);

            if (shouldBait) targetLocation = Utils.clampOnMap(location.add(catFacing));         
            
            rc.setIndicatorLine(location, Cats.lastSeenLocation, 255, 0, 0);

            if(!rc.isCooperation() || !shouldBait) tryAttackCat(rc.senseNearbyRobots(-1, Team.NEUTRAL));

            if(!shouldBait && Cats.adjacentToCat(Globals.location, Cats.lastSeenLocation)) {
                Direction direction = Utils.getDirectionTo(location, Cats.lastSeenLocation);
                
                if(rc.canTurn(direction)) rc.turn(direction);
            } else {
                if (rc.isMovementReady()) {
                    Direction direction = Pathfinding.getNextMove(targetLocation);

                    if(shouldBait){
                        moveBait(direction);
                    }else{
                        moveDumb(direction);
                    }
                }

                Globals.update();
            }

            if(shouldBait && rc.canPlaceCatTrap(Globals.location.add(rc.getDirection()))){
                rc.placeCatTrap(Globals.location.add(rc.getDirection()));
            }

            tryAttackCat(rc.senseNearbyRobots(-1, Team.NEUTRAL));

            if(rc.getRoundNum() - spawnRound > 50 || rc.getHealth() <= 40) return;

            rc.setIndicatorString("We, the unwilling, led by the unqualified, have done so much, with so little, for so long, that we now achieve the impossible with nothing.");
            
            Clock.yield();
        }
    }
}