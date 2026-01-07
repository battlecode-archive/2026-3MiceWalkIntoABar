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
    static int read(int bitIndex, int bitLength) {
        int result = 0;

        try {
            for (int k = 0; k < bitLength; k++) {
                int globalBit = bitIndex + k;

                int wordIndex = globalBit / WORD_LENGTH;
                int bitInWord = globalBit % WORD_LENGTH;

                int actualBit = (WORD_LENGTH - 1) - bitInWord;

                int word = Globals.rc.readSharedArray(wordIndex) & WORD_MASK;
                int bit = (word >>> actualBit) & 1;

                result = (result << 1) | bit;
            }
        } catch (GameActionException e) {
        }

        return result;
    }

    // writes "value" into the "bitLength" bits starting at "bitIndex" index
    static void write(int bitIndex, int bitLength, int value) {
        try {
            for (int k = 0; k < bitLength; k++) {
                int globalBit = bitIndex + k;

                int wordIndex = globalBit / WORD_LENGTH;
                int bitInWord = globalBit % WORD_LENGTH;

                int actualBit = (WORD_LENGTH - 1) - bitInWord;

                int shiftFromValue = (bitLength - 1) - k;
                int bit = (value >>> shiftFromValue) & 1;

                int word = Globals.rc.readSharedArray(wordIndex) & WORD_MASK;
                word = (word & ~(1 << actualBit)) | (bit << actualBit);

                Globals.rc.writeSharedArray(wordIndex, word & WORD_MASK);
            }
        } catch (GameActionException e) {
        }
    }

    //mine indexes start at 0
    public static int addMine(int x, int y) {
        if (x < 0 || x >= 60 || y < 0 || y >= 60) return -1;

        int count = read(634, 6);

        if (count >= 8) return -1;

        int packed = diddleXY(x, y);

        write(count * 12, 12, packed);

        write(634, 6, count + 1);

        return count;
    }

    public static int addMine(int diddled) {
        int count = read(634, 6);

        if (count >= 8) return -1;

        write(count * 12, 12, diddled);

        write(634, 6, count + 1);

        return count;
    }
    // x,y location of mine, rx,ry location of sqeaker
    public static int generateMineSqueak( int x, int y, int rx,int ry) {
        if (x < 0 || x >= 60 || y < 0 || y >= 60) return -1;
        int packed = diddleXY(x, y);
       
        return generateMineSqueak(packed, rx, ry);
    }
    public static int generateMineSqueak( int packed, int rx,int ry) {
        
        
        int packedr = diddleXY(rx, ry);
        int squeak = (1<<28)+(packedr<<12) +packed;
        
        return squeak;
    }
        // x,y location of mine, rx,ry location of sqeaker
    public static MapLocation getMineSqueakOrigin(int data) {
        int locdata = ((data - (1<<28))>>12);

        return new MapLocation(undiddleX(locdata), undiddleY(locdata));
        
    }
    

    public static MapLocation getMine(int i) {
        int count = read(634, 6);
        if (i < 0 || i >= count) return null;

        int packed = read(i * 12, 12);
        return new MapLocation(undiddleX(packed), undiddleY(packed));
    }

    public static int getMineCount() {
        return read(634, 6);
    }

    // bits 96 - 108
    public static void setKingLocation(MapLocation location) {
        write(96, 6, location.x);
        write(102, 6, location.y);
    }

    public static MapLocation getKingLocation() {
        return new MapLocation(read(96, 6), read(102, 6));
    }

    // bits 108 - 111
    public static void setRatSpawnType(int type) {
        write(108, 3, type);
    }

    public static int getRatSpawnType() {
        return read(108, 3);
    }
}