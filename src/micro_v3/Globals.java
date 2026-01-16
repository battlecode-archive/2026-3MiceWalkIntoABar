package micro_v3;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.Team;


public class Globals {
    public static MapLocation location;

    public static int mapWidth;
    public static int mapHeight;

    public static RobotController rc;

    public static Team allyTeam;
    public static Team enemyTeam;

    public static Message[] squeaks;

    public static RobotInfo[] enemyInfos;
    public static RobotInfo[] allyInfos;
    public static RobotInfo[] catInfos;

    public static void init(RobotController rc) {
        location = rc.getLocation();
        mapWidth = rc.getMapWidth();
        mapHeight = rc.getMapHeight();

        allyTeam = rc.getTeam();
        if(allyTeam == Team.A) {
            enemyTeam = Team.B;
        } else {
            enemyTeam = Team.A;
        }
        
        Globals.rc = rc;
    }

    public static void update() {
        location = rc.getLocation();

        squeaks = rc.readSqueaks(rc.getRoundNum() - 1);
    }

    public static void updateLocation() {
        location = rc.getLocation();
    }

    public static void updateSqueaks() {
        squeaks = rc.readSqueaks(rc.getRoundNum() - 1);
    } 

    public static void senseEnemies() throws GameActionException {
        enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);
    }

    public static void senseAllies() throws GameActionException {
        allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);
    }

    public static void senseCats() throws GameActionException {
        catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
    }
}
