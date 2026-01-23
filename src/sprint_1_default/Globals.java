package sprint_1_default;

import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.Team;


public class Globals {
    public static MapLocation location;
    public static int mapWidth;
    public static int mapHeight;
    public static RobotController rc;
    public static Team allyTeam;
    public static Team enemyTeam;
    public static Message[] squeaks;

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
}
