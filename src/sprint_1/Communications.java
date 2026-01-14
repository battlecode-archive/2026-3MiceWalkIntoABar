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

        for (int wordIndex = firstWord; wordIndex <= lastWord; wordIndex++) {
            int word = 0;

            if(wordIndex == firstWord || wordIndex == lastWord) {
                word |= Globals.rc.readSharedArray(wordIndex);
            }

            int wordBit = wordIndex * WORD_LENGTH;

            int mask = (1 << Math.min((bitIndex + bitLength - wordBit), WORD_LENGTH)) - 1;
            mask = mask << Math.max(0, bitIndex - wordBit);

            word &= ~mask;

            word |= ((value >>> Math.max(0, wordBit - bitIndex)) << Math.max(0, bitIndex - wordBit)) & WORD_MASK;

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

    public static int generateMeshUpdateSqueak(int lifetime){
        int packedLocation = diddleXY(Globals.location.x, Globals.location.y);

        int squeak = (4<<28) + (lifetime << 24) + packedLocation;

        return squeak;
    }

    public static class MeshUpdate {
        public int lifetime;
        public MapLocation location; 

        public MeshUpdate(int lifetime, MapLocation location) {
            this.lifetime = lifetime;
            this.location = location;
        }
    }

    public static MeshUpdate decodeMeshUpdateSqueak(int data) {
        int packet = data - ( 4 << 28 );
        int lifetime = packet >>> 24;
        int locationData = packet - lifetime << 24;

        return new MeshUpdate(lifetime, new MapLocation(undiddleX(locationData), undiddleY(locationData)));
    }

    public static int generateMeshMineUpdateSqueak(MapLocation location, MapLocation mine, int lifetime){
        int packedLocation = diddleXY(location.x, location.y);
        int packedMineLocation = diddleXY(mine.x, mine.y);

        int squeak = (5<<28) + (lifetime << 24) + (packedLocation << 12) + packedMineLocation;

        return squeak;
    }

    public static class MeshMineUpdate {
        public int lifetime;
        public MapLocation location; 
        public MapLocation mine; 

        public MeshMineUpdate(int lifetime, MapLocation location, MapLocation mine) {
            this.lifetime = lifetime;
            this.location = location;
            this.mine = mine;
        }
    }

    public static MeshMineUpdate decodeMeshMineUpdateSqueak(int data) {
        int packet = data - ( 5 << 28 );
        int lifetime = packet >>> 24;
        int locationData = (packet - (lifetime << 24)) >>> 12;
        int mineData = packet - (lifetime << 24) - (locationData << 12);

        return new MeshMineUpdate(lifetime, new MapLocation(undiddleX(locationData), undiddleY(locationData)), new MapLocation(undiddleX(mineData), undiddleY(mineData)));
    }

    public static int generateMeshMicroUpdateSqueak(MapLocation enemy){
        int packedLocation = diddleXY(Globals.location.x, Globals.location.y);
        int packedEnemyLocation = diddleXY(enemy.x, enemy.y);

        int squeak = (6 << 28) + (6 << 24) + packedLocation << 12 + packedEnemyLocation;

        return squeak;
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
}