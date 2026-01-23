package sprint_1;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotInfo;
import battlecode.common.Team;

public class Cats {
    public static MapLocation lastSeenLocation;
    public static Direction lastSeenDirection;
    public static int lastSeenId;
    public static int seenTimer = 0;

    public static boolean canSeeCat() throws GameActionException {
        RobotInfo[] cats = Globals.rc.senseNearbyRobots(-1, Team.NEUTRAL);
        if(cats.length > 0) {
            seeCat(cats[0].getLocation(), cats[0].getID());
            lastSeenDirection = cats[0].getDirection();
            return true;
        } else {
            return false;
        }
    }
    public static boolean canHearSqueak() throws GameActionException {
        Message[] squeaks = Globals.rc.readSqueaks(-1);
        for(int i=squeaks.length-1;i>=0;i--) {
            if(squeaks[i].getBytes() >> 28 == 4 ) {
                seeCat(Communications.readCatSqueakLocation(squeaks[i].getBytes()), -1);
                lastSeenDirection = Communications.readCatSqueakDirection(squeaks[i].getBytes());
                return true;
            }
        }

        return false;
    }

    public static void lookForCat() throws GameActionException {
       
        RobotInfo[] cats = Globals.rc.senseNearbyRobots(-1, Team.NEUTRAL);
        
        canHearSqueak();
        if(cats.length > 0) {
            Globals.rc.squeak(Communications.generateCatSqueak(cats[0].getLocation(), cats[0].getDirection()));
            lastSeenDirection = cats[0].getDirection();
            seeCat(cats[0].getLocation(), cats[0].getID());
        }
        
    }

    public static void tick() {
        seenTimer--;

        if(seenTimer <= 0) {
            lastSeenLocation = null;
        }
    }

    private static void seeCat(MapLocation location, int id) {
        Cats.lastSeenLocation = location;
        Cats.lastSeenId = id;
        
        seenTimer = 20;
    }

    public static Direction avoid(Direction direction) throws GameActionException {
        if(direction == null) return null;
        if(direction == Direction.CENTER) return null;

        if(Cats.lastSeenLocation != null) {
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

    public static boolean shouldKillCats() {
        return (Globals.rc.getRoundNum() >= 1800 || (Globals.rc.isCooperation()&& Globals.rc.getRoundNum() >= 400 && Globals.rc.getGlobalCheese() > 800));
    }
}