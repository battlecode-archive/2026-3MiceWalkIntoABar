package sprint_1_copy;

import java.util.Random;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;
import battlecode.common.Team;

public class Cats {
    public static MapLocation lastSeenLocation;
    public static Direction lastSeenFacing;
    public static int lastSeenId;
    private static int seenTimer = 0;
    private static int avoidLocationTimer = 0;

    public static boolean canSeeCat() throws GameActionException {
        return seenTimer > 0;
    }

    public static void lookForCat() throws GameActionException {
        RobotInfo[] cats = Globals.rc.senseNearbyRobots(-1, Team.NEUTRAL);
        
        if(cats.length == 0) return;

        seeCat(cats[0].getLocation(), cats[0].getDirection(), cats[0].getID());

        Globals.rc.squeak(Communications.generateCatSqueak(cats[0].getLocation(), cats[0].getDirection()));
    }

    public static void tick() {
        seenTimer--;
        avoidLocationTimer--;
    }

    public static void seeCat(MapLocation location, Direction facing, int id) {
        Cats.lastSeenLocation = location;
        Cats.lastSeenFacing = facing;
        Cats.lastSeenId = id;
        
        seenTimer = 4;
        avoidLocationTimer = 20;
    }

    public static Direction avoid(Direction direction) throws GameActionException {
        if(direction == null) return null;
        if(direction == Direction.CENTER) return null;

        if(Cats.avoidLocationTimer > 0) {
            int catDistance = Utils.manhatanDistance(Globals.location, Cats.lastSeenLocation);

            if(catDistance < 6) {
                Direction right = direction.rotateRight().rotateRight();

                Direction catDireciton = Utils.getDirectionTo(Globals.location, lastSeenLocation);
                
                int dot = right.dx * catDireciton.dx + right.dy * catDireciton.dy;

                if(Globals.rc.onTheMap(Globals.location.add(right))) Globals.rc.setIndicatorLine(Globals.location, Globals.location.add(right), 0, 0, 255);

                MapLocation leftLocation = Globals.location.add(direction.rotateLeft());

                if(dot > 0 && Globals.rc.canSenseLocation(leftLocation) && Globals.rc.sensePassability(leftLocation)) {
                    if(Globals.rc.onTheMap(Globals.location.add(catDireciton))) Globals.rc.setIndicatorLine(Globals.location, Globals.location.add(catDireciton), 0, 255, 0);

                    return direction.rotateLeft();
                }

                MapLocation rightLocation = Globals.location.add(direction.rotateRight());

                if(dot < 0 && Globals.rc.canSenseLocation(rightLocation) && Globals.rc.sensePassability(rightLocation)) {
                    if(Globals.rc.onTheMap(Globals.location.add(catDireciton))) Globals.rc.setIndicatorLine(Globals.location, Globals.location.add(catDireciton), 255, 0, 0);

                    return direction.rotateRight();
                }
            }
        }

        return direction;
    }

    public static boolean shouldKillCats(Random random) throws GameActionException {
        boolean endOfGame = Globals.rc.getRoundNum() >= 1800;
        boolean stillCooperation = Globals.rc.isCooperation() && Globals.rc.getRoundNum() >= 400 && Globals.rc.getGlobalCheese() > 800;
        boolean probablySafe = Globals.rc.getRoundNum() >= 1000 && Globals.rc.getGlobalCheese() > 1400 && random.nextInt(2) == 0;
        boolean panicing = Communications.getPanicMode();

        return (endOfGame || stillCooperation || probablySafe || panicing);
    }

    public static boolean adjacentToCat(MapLocation location, MapLocation catLocation) {
        int dx = location.x - catLocation.x;
        int dy = location.y - catLocation.y;

        return dx >= -1 && dx <= 2 && dy >= -1 && dy <= 2;
    } 
}