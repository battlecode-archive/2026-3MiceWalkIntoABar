package sprint_1;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;


public class Map {
    // bits 0: impassable 1: north impassable 2: east impassable 3: south impassable 4: west impasasble 
    private static char[] data = Constants.nullString4096.toCharArray();

    private static char[] isPermanent = Constants.nullString4096.toCharArray();

    private static char[] temporaryTiles = Constants.nullString4096.toCharArray();
    private static char[] temporaryTilesTicker = Constants.nullString4096.toCharArray();
    private static int temporaryTilesBase = 0;
    private static int temporaryTilesHead1 = 0;
    private static int temporaryTilesHead2 = 0;
    private static int temporaryTilesHead3 = 0;
    private static int temporaryTilesHead4 = 0;
    private static int temporaryTilesHead5 = 0;

    public static void update(MapLocation location, boolean passable) throws GameActionException {
        int x = location.x;
        int y = location.y;
        int access = y * Globals.mapWidth + x;

        isPermanent[access] = (char)1;

        if(passable) {
            data[access] &= 0b11110;

            if(x > 0) { 
                data[access - 1] &= 0b11011;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] &= 0b01111;
            }

            if(y > 0) { 
                data[access - Globals.mapWidth] &= 0b11101;
            }
            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] &= 0b10111;
            }
        } else {
            data[access] |= 0b00001;

            if(x > 0) { 
                data[access - 1] |= 0b00100;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] |= 0b10000;
            }

            if(y > 0) { 
                data[access - Globals.mapWidth] |= 0b00010;
            }

            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] |= 0b01000;
            }
        }

        // if(passable) {
        //     Globals.rc.setIndicatorDot(location, 0, 255, 0); // Green
        // } else {
        //     Globals.rc.setIndicatorDot(location, 255, 0, 0); // Red
        // }
    }

    public static void updateTemporary(MapLocation location, boolean passable) throws GameActionException {
        if(!Globals.rc.onTheMap(location)) return;

        int x = location.x;
        int y = location.y;
        int access = y * Globals.mapWidth + x;
        if(access <0) return;
        if(isPermanent[access] != '\0') return;

        if(passable) {
            data[access] &= 0b11110;

            if(x > 0) { 
                data[access - 1] &= 0b11011;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] &= 0b01111;
            }

            if(y > 0) { 
                data[access - Globals.mapWidth] &= 0b11101;
            }
            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] &= 0b10111;
            }
        } else {
            data[access] |= 0b00001;

            if(x > 0 && access >0) { 
                
                data[access - 1] |= 0b00100;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] |= 0b10000;
            }

            if(y > 0 && access >= Globals.mapWidth ) { 
                
                data[access - Globals.mapWidth] |= 0b00010;
            }

            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] |= 0b01000;
            }

            temporaryTiles[temporaryTilesHead5] = (char)access;
            temporaryTilesHead5++;

            if(temporaryTilesHead5 == 4096) temporaryTilesHead5 = 0;

            temporaryTilesTicker[access]++;
        }

        // if(passable) {
        //     Globals.rc.setIndicatorDot(location, 3, 252, 211); // Teal
        // } else {
        //     Globals.rc.setIndicatorDot(location, 252, 211, 3); // Yellow
        // }
    }

    public static void tick() throws GameActionException {
        int endingIndex = temporaryTilesHead1;

        if(temporaryTilesHead1 < temporaryTilesBase) endingIndex += 4096;

        for(int i = temporaryTilesBase; i < endingIndex; i++) {
            
            int access = temporaryTiles[i % 4096];

            temporaryTilesTicker[access]--;
            
            if(temporaryTilesTicker[access] == 0) {
                int x = access % Globals.mapWidth;
                int y = access / Globals.mapWidth;

                data[access] &= 0b11110;

                if(x > 0) { 
                    data[access - 1] &= 0b11011;
                }

                if(x < Globals.mapWidth - 1) { 
                    data[access + 1] &= 0b01111;
                }

                if(y > 0) { 
                    data[access - Globals.mapWidth] &= 0b11101;
                }
                if(y < Globals.mapHeight - 1) { 
                    data[access + Globals.mapWidth] &= 0b10111;
                }

                // Globals.rc.setIndicatorDot(new MapLocation(x, y), 227, 3, 252); // Purple
            }
        }

        temporaryTilesBase = temporaryTilesHead1;
        temporaryTilesHead1 = temporaryTilesHead2;
        temporaryTilesHead2 = temporaryTilesHead3;
        temporaryTilesHead3 = temporaryTilesHead4;
        temporaryTilesHead4 = temporaryTilesHead5;
    }

    public static boolean passable(MapLocation location) {
        return data[location.y * Globals.mapWidth + location.x] == (char)0;
    }

    public static int get(MapLocation location) {
        int x = location.x;
        int y = location.y;

        int value = data[y * Globals.mapWidth + x];

        if(x == 0) {
            value |= 0b10000;
        }

        if(x == Globals.mapWidth - 1) {
            value |= 0b00100;
        }

        if(y == 0) {
            value |= 0b01000;
        }

        if(y == Globals.mapHeight - 1) {
            value |= 0b00010;
        }

        return value;
    }
}
