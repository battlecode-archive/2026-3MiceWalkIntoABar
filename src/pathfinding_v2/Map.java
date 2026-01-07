package pathfinding_v2;

import battlecode.common.MapLocation;


public class Map {
    // bits 0: impassable 1: north impassable 2: east impassable 3: south impassable 4: west impasasble 
    private static char[] data = Constants.nullString4096.toCharArray();

    public static void update(MapLocation location, boolean passable) {
        int x = location.x;
        int y = location.y;
        int access = y * Globals.mapWidth + x;

        if(passable) {
            data[access] &= 0b11110;

            if(x > 0) { 
                data[access - 1] &= 0b11011;
            }else { 
                data[access] |= 0b10000;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] &= 0b01111;
            }else { 
                data[access] |= 0b00100;
            }

            if(y > 0) { 
                data[access - Globals.mapWidth] &= 0b11101;
            }else { 
                data[access] |= 0b01000;
            }

            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] &= 0b10111;
            }else { 
                data[access] |= 0b00010;
            }
        } else {
            data[access] |= 0b00001;

            if(x > 0) { 
                data[access - 1] |= 0b00100;
            }else { 
                data[access] |= 0b10000;
            }

            if(x < Globals.mapWidth - 1) { 
                data[access + 1] |= 0b10000;
            }else { 
                data[access] |= 0b00100;
            }

            if(y > 0) { 
                data[access - Globals.mapWidth] |= 0b00010;
            }else { 
                data[access] |= 0b01000;
            }

            if(y < Globals.mapHeight - 1) { 
                data[access + Globals.mapWidth] |= 0b01000;
            }else { 
                data[access] |= 0b00010;
            }
        }

        // if(passable) {
        //     try {
        //         Globals.rc.setIndicatorDot(location, 0, 255, 0);
        //     } catch (Exception e) {
        //     }
        // } else {
        //     try {
        //         Globals.rc.setIndicatorDot(location, 255, 0, 0);
        //     } catch (Exception e) {
        //     }
        // }
    }

    public static boolean passable(MapLocation location) {
        return data[location.y * Globals.mapWidth + location.x] == (char)0;
    }

    public static int get(MapLocation location) {
        return data[location.y * Globals.mapWidth + location.x];
    }
}
