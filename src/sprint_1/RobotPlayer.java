package sprint_1;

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

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);

        if (rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            boolean panicMode = Communications.getPanicMode();

            if(panicMode) {
                PanicController.run(rc);
            }

            int type = Communications.getRatSpawnType();

            if (type == 1) {
                CatKillerController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class PanicController {
        public static void run(RobotController rc) throws GameActionException {
            Clock.yield();
            Clock.yield();
            Clock.yield();
        }
    }
}
