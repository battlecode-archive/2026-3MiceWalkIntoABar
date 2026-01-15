package sprint_1;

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

        System.out.println("Writing to " + bitIndex + " : " + value);

        for (int wordIndex = firstWord; wordIndex <= lastWord; wordIndex++) {
            int word = 0;

            if(wordIndex == firstWord || wordIndex == lastWord) {
                word |= Globals.rc.readSharedArray(wordIndex);
            }

            System.out.println("Word " + wordIndex + ": " + String.format("%10s", Integer.toBinaryString(word)).replace(' ', '0'));

            int wordBit = wordIndex * WORD_LENGTH;
            int wordWriteOffset = Math.max(0, bitIndex - wordBit);

            int mask = (1 << Math.min((bitIndex + bitLength - wordBit - wordWriteOffset), WORD_LENGTH)) - 1;
            mask = ~(mask << wordWriteOffset);

            System.out.println("Mask " + String.format("%10s", Integer.toBinaryString(mask)).replace(' ', '0'));

            word &= mask;

            word |= ((value >>> Math.max(0, wordBit - bitIndex)) << wordWriteOffset) & WORD_MASK;

            System.out.println("Result " + String.format("%10s", Integer.toBinaryString(word)).replace(' ', '0'));

            Globals.rc.writeSharedArray(wordIndex, word);
        }

        System.out.println("End write");
    }

    public static int generateMineSqueak(MapLocation location) {
        int packed = diddleXY(location.x, location.y);
       
        return (1<<28) + packed;
    }

    public static MapLocation readMineSqueak(int data) {
        int locationData = data - ( 1 << 28 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
    }

    public static int generateCheeseSqueak(MapLocation location){
        int packedLocation = diddleXY(location.x, location.y);

        int squeak = (2<<28) + packedLocation;

        return squeak;
    }

    public static MapLocation readCheeseSqueak(int data) {
        int locationData = data - ( 2 << 28 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
    }

    public static int generateMicroSqueak(MapLocation enemyLocation){
        int packedLocation = diddleXY(enemyLocation.x, enemyLocation.y);

        int squeak = (3<<28) + packedLocation;

        return squeak;
    }

    public static MapLocation decodeMicroSqueak(int data) {
        int locationData = data - ( 3 << 28 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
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

    public static MapLocation getMine(int i) throws GameActionException {
        int count = read(634, 6);
        if (i < 0 || i >= count) return null;

        int packed = read(i * 12, 12);
        return new MapLocation(undiddleX(packed), undiddleY(packed));
    }

    public static boolean foundMine(MapLocation location) throws GameActionException {
        return location.equals(getMine(0)) || location.equals(getMine(1)) || location.equals(getMine(2)) || location.equals(getMine(3)) || location.equals(getMine(4)) || location.equals(getMine(5)) || location.equals(getMine(6)) || location.equals(getMine(7));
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

    // bits 112 - 124
    public static void setPanicKingLocation(MapLocation location) throws GameActionException {
        write(112, 6, location.x);
        write(118, 6, location.y);
    }

    public static MapLocation getPanicKingLocation() throws GameActionException {
        return new MapLocation(read(112, 6), read(118, 6));
    }

    // bit 124
    public static void setDefenseMode(boolean panic) throws GameActionException {
        if(panic) {
            write(124, 1, 1);
        } else{
            write(124, 1, 0);
        }
    }

    public static boolean getDefenseMode() throws GameActionException {
        return read(124, 1) > 0;
    }

    // bits 125 - 137
    public static void setDefenseLocation(MapLocation location) throws GameActionException {
        write(125, 6, location.x);
        write(131, 6, location.y);
    }

    public static MapLocation getDefenseLocation() throws GameActionException {
        return new MapLocation(read(125, 6), read(131, 6));
    }
}