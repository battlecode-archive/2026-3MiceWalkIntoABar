package sprint_1;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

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
    static int read(RobotController rc, int bitIndex, int bitLength) {
        int result = 0;

        try {
            for (int k = 0; k < bitLength; k++) {
                int globalBit = bitIndex + k;

                int wordIndex = globalBit / WORD_LENGTH;
                int bitInWord = globalBit % WORD_LENGTH;

                int actualBit = (WORD_LENGTH - 1) - bitInWord;

                int word = rc.readSharedArray(wordIndex) & WORD_MASK;
                int bit = (word >>> actualBit) & 1;

                result = (result << 1) | bit;
            }
        } catch (GameActionException e) {
        }

        return result;
    }

    // writes "value" into the "bitLength" bits starting at "bitIndex" index
    static void write(RobotController rc, int bitIndex, int bitLength, int value) {
        try {
            for (int k = 0; k < bitLength; k++) {
                int globalBit = bitIndex + k;

                int wordIndex = globalBit / WORD_LENGTH;
                int bitInWord = globalBit % WORD_LENGTH;

                int actualBit = (WORD_LENGTH - 1) - bitInWord;

                int shiftFromValue = (bitLength - 1) - k;
                int bit = (value >>> shiftFromValue) & 1;

                int word = rc.readSharedArray(wordIndex) & WORD_MASK;
                word = (word & ~(1 << actualBit)) | (bit << actualBit);

                rc.writeSharedArray(wordIndex, word & WORD_MASK);
            }
        } catch (GameActionException e) {
        }
    }

    //mine indexes start at 0
    public static int addMine(RobotController rc, int x, int y) {
        if (x < 0 || x >= 60 || y < 0 || y >= 60) return -1;

        int count = read(rc, 634, 6);

        if (count >= 8) return -1;

        int packed = diddleXY(x, y);

        write(rc, count * 12, 12, packed);

        write(rc, 634, 6, count + 1);

        return count;
    }

    public static int addMine(RobotController rc, int diddled) {
        int count = read(rc, 634, 6);

        if (count >= 8) return -1;

        write(rc, count * 12, 12, diddled);

        write(rc, 634, 6, count + 1);

        return count;
    }

    public static int generateMineSqueak( int x, int y) {
        if (x < 0 || x >= 60 || y < 0 || y >= 60) return -1;
        int packed = diddleXY(x, y);
        int squeak = (1<<16) +packed;//TODO make list of OPCodes for SQUEAKS.
        
        return squeak;
    }

    public static MapLocation getMine(RobotController rc, int i) {
        int count = read(rc, 634, 6);
        if (i < 0 || i >= count) return null;

        int packed = read(rc, i * 12, 12);
        return new MapLocation(undiddleX(packed), undiddleY(packed));
    }

    public static int getMineCount(RobotController rc) {
        return read(rc, 634, 6);
    }

    // bits 96 - 108
    public static void setKingLocation(RobotController rc, MapLocation location) {
        write(rc, 96, 6, location.x);
        write(rc, 102, 6, location.y);
    }

    public static MapLocation getKingLocation(RobotController rc) {
        return new MapLocation(read(rc, 96, 6), read(rc, 102, 6));
    }
}