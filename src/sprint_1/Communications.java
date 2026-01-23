package sprint_1;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class Communications {

    static final int WORD_LENGTH = 10;
    static final int WORD_MASK = (1 << WORD_LENGTH) - 1;

    static int diddleXY(int x, int y) {
        return (x << 6) | y;
    }

    static int undiddleX(int diddled) {
        return diddled >>> 6;
    }

    static int undiddleY(int diddled) {
        return diddled & 63;
    }

    // reads the "bitLength" bits starting at "bitIndex" index as an int
    static int read(int bitIndex, int bitLength) throws GameActionException {
        int result = 0;

        int firstWord = bitIndex / WORD_LENGTH;
        int lastWord = (bitIndex + bitLength - 1) / WORD_LENGTH;

        for (int wordIndex = firstWord; wordIndex <= lastWord; wordIndex++) {
            int word = Globals.rc.readSharedArray(wordIndex);

            int wordBit = wordIndex * WORD_LENGTH;

            if(wordIndex == lastWord) {
                int maskBits = WORD_LENGTH - (bitIndex + bitLength - wordBit);

                word = ((word << maskBits) & WORD_MASK) >>> maskBits;
            }
            
            if(wordIndex == firstWord) {
                word = word >>> (bitIndex - wordBit);
            }

            result |= word << Math.max(0, (wordBit - bitIndex));
        }

        return result;
    }

    // writes "value" into the "bitLength" bits starting at "bitIndex" index
    static void write(int bitIndex, int bitLength, int value) throws GameActionException {
        int firstWord = bitIndex / WORD_LENGTH;
        int lastWord = (bitIndex + bitLength - 1) / WORD_LENGTH;

        for (int wordIndex = firstWord; wordIndex <= lastWord; wordIndex++) {
            int word = 0;

            if(wordIndex == firstWord || wordIndex == lastWord) {
                word |= Globals.rc.readSharedArray(wordIndex);
            }

            int wordBit = wordIndex * WORD_LENGTH;
            int wordWriteOffset = Math.max(0, bitIndex - wordBit);

            int mask = (1 << Math.min((bitIndex + bitLength - wordBit - wordWriteOffset), WORD_LENGTH)) - 1;
            mask = ~(mask << wordWriteOffset);

            word &= mask;

            word |= ((value >>> Math.max(0, wordBit - bitIndex)) << wordWriteOffset) & WORD_MASK;

            Globals.rc.writeSharedArray(wordIndex, word);
        }
    }

    public static int generateMineSqueak(int cheese,MapLocation targetLocation,MapLocation location) {
        int packed = diddleXY(location.x, location.y);
        int packedTarget = diddleXY(targetLocation.x, targetLocation.y);
        cheese = cheese/20;
        cheese = cheese <= 31 ? cheese:31;
        return (1 << 29)        // bits 31–29
        | (packed << 17)          // bits 28–17
        | (packedTarget << 5)        // bits 16–5
        | (cheese);            // bits 4–0;
    }

    public static MapLocation readMineSqueak(int data) {
        int packed = (data >>> 17) & 0xFFF;

        return new MapLocation(undiddleX(packed), undiddleY(packed));
    }
    public static MapLocation readMineSqueakTarget(int data) {
        int packedTarget = (data >>> 5) & 0xFFF; 

        return new MapLocation(undiddleX(packedTarget), undiddleY(packedTarget));
    }
    public static int readMineSqueakCheese(int data) {
        return data & 0x1F; 
    }

    public static int generateCheeseSqueak(MapLocation location){
        int packedLocation = diddleXY(location.x, location.y);

        int squeak = (2 << 29) + packedLocation;

        return squeak;
    }

    public static MapLocation readCheeseSqueak(int data) {
        int locationData = data - ( 2 << 29 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
    }

    public static int generateMicroSqueak(MapLocation enemyLocation){
        int packedLocation = diddleXY(enemyLocation.x, enemyLocation.y);

        int squeak = (3 << 29) + packedLocation;

        return squeak;
    }

    public static MapLocation decodeMicroSqueak(int data) {
        int locationData = data - ( 3 << 29 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
    }

    public static int generateCatSqueak(MapLocation catLocation, Direction catDirection) {
        int packedLocation = diddleXY(catLocation.x, catLocation.y); 
        int packedDir = catDirection.ordinal() << 12;                

        return (4 << 28) | packedDir | packedLocation;
    }

    public static MapLocation readCatSqueakLocation(int data) {
        int payload = data & ((1 << 15) - 1); 
        int locBits = payload & ((1 << 12) - 1);

        return new MapLocation(undiddleX(locBits), undiddleY(locBits));
    }

    public static Direction readCatSqueakDirection(int data) {
        int payload = data & ((1 << 15) - 1);
        int dirBits = (payload >>> 12) & 7;

        return Direction.values()[dirBits];
    }

    //mine indexes start at 0
    public static int addMine(MapLocation location) throws GameActionException {
        int x = location.x;
        int y = location.y;

        int count = read(634, 6);

        if (count >= 8) return -1;

        int packed = diddleXY(x, y);

        write(count * 12, 12, packed);

        write(634, 6, count + 1);

        return count;
    }
    public static void updateLoad(MapLocation mine, int cheese) throws GameActionException {
        int id = getMineId(mine);
        if (id < 0) return;

        int bitPos = 634 - ((id + 1) << 3); 

        int cur = read(bitPos, 8);
        int next = cur + cheese;

        if (next > 255) next = 255;
        else if (next < 0) next = 0;

        write(bitPos, 8, next);
    }
    public static int getLoad(MapLocation mine) throws GameActionException {
        int id = getMineId(mine);
        if (id < 0) return 0; 

        int bitPos = 634 - ((id + 1) << 3);

        return read(bitPos, 8); 
    }
    public static void decrementAllLoads() throws GameActionException {
        int count = read(634, 6); // number of mines
        if (count <= 0) return;

        // Process each mine individually
        if (count > 0) {
            int bit0 = 634 - ((0 + 1) << 3);
            int load0 = read(bit0, 8);
            if (load0 > 0) write(bit0, 8, load0 - 1);
        }
        if (count > 1) {
            int bit1 = 634 - ((1 + 1) << 3);
            int load1 = read(bit1, 8);
            if (load1 > 0) write(bit1, 8, load1 - 1);
        }
        if (count > 2) {
            int bit2 = 634 - ((2 + 1) << 3);
            int load2 = read(bit2, 8);
            if (load2 > 0) write(bit2, 8, load2 - 1);
        }
        if (count > 3) {
            int bit3 = 634 - ((3 + 1) << 3);
            int load3 = read(bit3, 8);
            if (load3 > 0) write(bit3, 8, load3 - 1);
        }
        if (count > 4) {
            int bit4 = 634 - ((4 + 1) << 3);
            int load4 = read(bit4, 8);
            if (load4 > 0) write(bit4, 8, load4 - 1);
        }
        if (count > 5) {
            int bit5 = 634 - ((5 + 1) << 3);
            int load5 = read(bit5, 8);
            if (load5 > 0) write(bit5, 8, load5 - 1);
        }
        if (count > 6) {
            int bit6 = 634 - ((6 + 1) << 3);
            int load6 = read(bit6, 8);
            if (load6 > 0) write(bit6, 8, load6 - 1);
        }
        if (count > 7) {
            int bit7 = 634 - ((7 + 1) << 3);
            int load7 = read(bit7, 8);
            if (load7 > 0) write(bit7, 8, load7 - 1);
        }
    }


    public static MapLocation getMine(int i) throws GameActionException {
        int count = read(634, 6);
        if (i < 0 || i >= count) return null;

        int packed = read(i * 12, 12);
        return new MapLocation(undiddleX(packed), undiddleY(packed));
    }

    public static boolean foundMine(MapLocation location) throws GameActionException {
        return location.equals(getMine(0)) || location.equals(getMine(1)) || location.equals(getMine(2)) || location.equals(getMine(3)) || location.equals(getMine(4)) || location.equals(getMine(5)) || location.equals(getMine(6)) || location.equals(getMine(7));
    }
    public static int getMineId(MapLocation location) throws GameActionException{
        
        if (location.equals(getMine(0))) return 0;
        if (location.equals(getMine(1))) return 1;
        if (location.equals(getMine(2))) return 2;
        if (location.equals(getMine(3))) return 3;
        if (location.equals(getMine(4))) return 4;
        if (location.equals(getMine(5))) return 5;
        if (location.equals(getMine(6))) return 6;
        if (location.equals(getMine(7))) return 7;
        return -1;
    }


    public static int getMineCount() throws GameActionException {
        return read(634, 6);
    }

    // bits 96 - 108
    public static void setKingLocation(MapLocation location) throws GameActionException {
        write(96, 6, location.x);
        write(102, 6, location.y);
    }

    public static MapLocation getKingLocation() throws GameActionException {
        return new MapLocation(read(96, 6), read(102, 6));
    }

    // bits 108 - 111
    public static void setRatSpawnType(int type) throws GameActionException {
        write(108, 3, type);
    }

    public static int getRatSpawnType() throws GameActionException {
        return read(108, 3);
    }

    // bit 111
    public static void setPanicMode(boolean panic) throws GameActionException {
        if(panic) {
            write(111, 1, 1);
        } else{
            write(111, 1, 0);
        }
    }

    public static boolean getPanicMode() throws GameActionException {
        return read(111, 1) > 0;
    }
}