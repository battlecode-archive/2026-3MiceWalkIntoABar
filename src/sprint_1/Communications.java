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

        int squeak = (2 << 28) + packedLocation;

        return squeak;
    }

    public static MapLocation readCheeseSqueak(int data) {
        int locationData = data - ( 2 << 28 );

        return new MapLocation(undiddleX(locationData), undiddleY(locationData));
    }

    public static int generateMicroSqueak(MapLocation enemyLocation){
        int packedLocation = diddleXY(enemyLocation.x, enemyLocation.y);

        int squeak = (3 << 28) + packedLocation;

        return squeak;
    }

    public static MapLocation decodeMicroSqueak(int data) {
        int locationData = data - ( 3 << 28 );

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

        if (count >= 16) return -1;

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
    public static void setKingLocation(MapLocation location, int i) throws GameActionException {
        write(296-12*i, 6, location.x);
        write(302-12*i, 6, location.y);
    }

    public static MapLocation getKingLocation(int i) throws GameActionException {
        return new MapLocation(read(296-12*i, 6), read(302-12*i, 6));
    }
    public static MapLocation getClosestKing(MapLocation location) throws GameActionException{
        MapLocation kLocation = getKingLocation(0 );
        MapLocation tLocation = null;
        int mdist = 10000;
        int cdist=0;
        for(int i = 0;i < 5;i++){
            tLocation=Communications.getKingLocation(i);
            if(tLocation.x == 0) continue;
            cdist = Utils.manhatanDistance(location, tLocation);
            
            if(cdist<mdist){
                mdist = cdist;
                kLocation = tLocation;
            }
        }
        // System.out.println(kLocation);
        return kLocation;
    }
    public static int getClosestKingIdx(MapLocation location) throws GameActionException{
        int kLocation = 0;
        MapLocation tLocation = null;
        int mdist = 10000;
        int cdist=0;
        for(int i = 0;i < 5;i++){
            tLocation=Communications.getKingLocation(i);
            if(tLocation.x == 0) continue;
            cdist = Utils.manhatanDistance(location, tLocation);
            
            if(cdist<mdist){
                mdist = cdist;
                kLocation = i;
            }
        }
        // System.out.println(kLocation);
        return kLocation;
    }
    public static int getKingIdx() throws GameActionException{
        MapLocation tLocation = null;
        for(int i = 0;i < 5;i++){
            tLocation=Communications.getKingLocation(i);
            if(tLocation.x == 0) return i;
          
        }
        return 4;
    }

    // bits 108 - 111
    public static void setRatSpawnType(int type) throws GameActionException {
        write(208, 3, type);
    }

    public static int getRatSpawnType() throws GameActionException {
        return read(208, 3);
    }

    // bit 111
    public static void setPanicMode(boolean panic) throws GameActionException {
        if(panic) {
            write(211, 1, 1);
        } else{
            write(211, 1, 0);
        }
    }

    public static boolean getPanicMode() throws GameActionException {
        return read(211, 1) > 0;
    }

    public static void setSpawnNewKing(boolean panic) throws GameActionException {
        if(panic) {
            write(112, 1, 1);
        } else{
            write(112, 1, 0);
        }
    }

    public static boolean getSpawnNewKing() throws GameActionException {
        return read(112, 1) > 0;
    }

    public static void setNextKingLocation(MapLocation location) throws GameActionException {
        write(113, 6, location.x);
        write(119, 6, location.y);
    }
    public static MapLocation getNextKingLocation() throws GameActionException {
        return new MapLocation(read(113, 6), read(119, 6));
    }

    public static void setPriorityMine(int index) throws GameActionException {
        write(126, 6, index);
    }

    public static int getPriorityMine() throws GameActionException {
        return read(126, 6);
    }
}


