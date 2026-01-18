package sprint_1;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;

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

    public static int generateCatSqueak(MapLocation catLocation){
        int packedLocation = diddleXY(catLocation.x, catLocation.y);

        int squeak = (4<<28) + packedLocation;

        return squeak;
    }

    public static MapLocation decodeCatSqueak(int data) {
        int locationData = data - ( 4 << 28 );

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

    public static void setRushMode(boolean panic) throws GameActionException {
        if(panic) {
            // System.out.println("Setting Rush Mode to TRUE");
            write(113, 1, 1);
        } else{
            // System.out.println("Setting Rush Mode to FALSE");
            write(113, 1, 0);
        }
    }

    public static boolean getRushMode() throws GameActionException {
        return read(113, 1) > 0;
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


    public static class MeshComms{
        public static MapLocation mine0;
        public static MapLocation mine1;
        public static MapLocation mine2;
        public static MapLocation mine3;
        public static MapLocation mine4;
        public static MapLocation mine5;
        public static MapLocation mine6;
        public static MapLocation mine7;
        public static int numMines=0;


        public static boolean microSqueakHeard = false;
        public static MapLocation microSqueakSourceLocation = null;
        public static MapLocation microSqueakTargetLocation = null;


        public static int enemyKingSqueak=0;
        public static int microSqueak=0;
        public static int mineSqueak=0;
        public static int catSqueak=0;
        public static int cheeseSqueak=0;
        public static int retreatSqueak=0;
        public static int stuckSqueak=0;

        public static MapLocation enemyKingLocation;
        public static int enemyKingLastSeenTTL=0;


        public static int  numTimesCatSpotted=0;
        public static boolean miceRallyCatAttack = false;

        public static boolean foundMine(MapLocation location)  {
            return location.equals(mine0) || location.equals(mine1) || location.equals(mine2) || location.equals(mine3) || location.equals(mine4) || location.equals(mine5) || location.equals(mine6) || location.equals(mine7);
        }
        public static void addMine(MapLocation location) {
            
            switch (numMines) {
                case 0: mine0 = location; break;
                case 1: mine1 = location; break;
                case 2: mine2 = location; break;
                case 3: mine3 = location; break;
                case 4: mine4 = location; break;
                case 5: mine5 = location; break;
                case 6: mine6 = location; break;
                case 7: mine7 = location; break;
            }
            numMines++;
            
        }
        public static MapLocation getMine(int i) {
            
            switch (i) {
                case 0: return mine0;
                case 1: return mine1;
                case 2: return mine2;
                case 3: return mine3;
                case 4: return mine4;
                case 5: return mine5;
                case 6: return mine6;
                case 7: return mine7;
            }
            return null;
            
        }
        public static MapLocation decodePayloadLocation(int payload){
            return new MapLocation(undiddleX(payload), undiddleY(payload));
        }
        public static void parseMessage(int type, int payload, Message msg){
            
            switch (type) {
                case Squeaks.TYPE_MINE:
                    MapLocation mineLocation = decodePayloadLocation(payload);
                    if (!foundMine(mineLocation)) {
                        addMine(mineLocation);
                        System.out.println("Located Mine via MESH " + mineLocation);
                    }
                    
                    break;
                case Squeaks.TYPE_CHEESE:
                    // Handle cheese message
                    break;
                case Squeaks.TYPE_MICRO:
                    if(msg.getRound()==Globals.rc.getRoundNum()-1){
                        microSqueakHeard = true;
                        microSqueakSourceLocation = msg.getSource();
                        microSqueakTargetLocation = decodePayloadLocation(payload);

                    }

                    break;
                case Squeaks.TYPE_ENEMY_KING:
                    enemyKingLocation = decodePayloadLocation(payload);
                    enemyKingLastSeenTTL=6;
                case Squeaks.TYPE_CAT_SPOTTED:
                    numTimesCatSpotted++;
                    if(numTimesCatSpotted>=5){
                        miceRallyCatAttack=true;
                    }
                    // System.out.println("Found King at "+enemyKingLocation);
                // Add more cases as needed
            }
        }
        public static void parseSqueaks() throws GameActionException {
            Message[] squeaks = Globals.rc.readSqueaks(-1);
            // System.out.println("Mesh : "+Arrays.toString(squeaks));
            int lastBytes = -1;
            int lastSqueakSource = -1;
            
            microSqueakHeard = false;
            microSqueakSourceLocation = null;
            microSqueakTargetLocation = null;
            numTimesCatSpotted=0;
            miceRallyCatAttack = false;
            int limit = Math.max(0,squeaks.length- 10);
            for (int i = squeaks.length-1; i >= limit; i--) {
                    int message = squeaks[i].getBytes();
                    int sourceId = squeaks[i].getSenderID();

                    // For some reason 8 squeaks are detected for every 1 squeak emitted
                    if ((message == lastBytes && sourceId == lastSqueakSource)||sourceId==Globals.rc.getID())
                        continue;

                    lastBytes = message;
                    lastSqueakSource = sourceId;
                    int msgTypeA = Squeaks.getTypeA(message);
                    int msgTypeB = Squeaks.getTypeB(message);
                    int payloadA = Squeaks.getPayloadA(message);
                    int payloadB = Squeaks.getPayloadB(message);
                    int ttl = Squeaks.getTTL(message);
                    parseMessage(msgTypeA, payloadA,squeaks[i]);
                    parseMessage(msgTypeB, payloadB,squeaks[i]);
                    if(ttl>1 && Utils.limmyDistance(squeaks[i].getSource(), Communications.getKingLocation())>Utils.limmyDistance(Globals.rc.getLocation(), Communications.getKingLocation())){
                        addSqueak(msgTypeA, msgTypeB, ttl-1, payloadA, payloadB);
                    }
               



                    // if(msgTypeA == Squeaks.TYPE_MINE||msgTypeB == Squeaks.TYPE_MINE){
                    //     int newSqueak = Squeaks.decTTL(message);
                    //     if(Squeaks.getTTL(newSqueak)>1 && Utils.limmyDistance(squeaks[i].getSource(), Communications.getKingLocation())>Utils.limmyDistance(Globals.rc.getLocation(), Communications.getKingLocation())){
                    //         // if(Cats.lastSeenLocation ==null || Utils.manhatanDistance(Globals.location, Cats.lastSeenLocation) > 4){
                    //             addSqueak
                    //             break;
                    //         // }
                    //     }
                    // }
                        // if((message >> 28) == 1) { //is mine squeak


                    // if((message >> 28) == 1) { //is mine squeak
                    //     MapLocation location = Communications.readMineSqueak(message);

                    //     if (!Communications.foundMine(location)) {
                    //         Communications.addMine(location);

                    //         rc.setTimelineMarker("Located Mine " + location, 0, 0, 255);
                    //     }
                    // }
                }
                if(enemyKingLastSeenTTL>0){
                    enemyKingLastSeenTTL--;
                    Globals.rc.setIndicatorLine(Globals.rc.getLocation(), enemyKingLocation, 0, 0, 128);
                    // System.out.println("Enemy King Loc:"+ enemyKingLocation);
                }else{
                    enemyKingLocation=null;
                }
                


           
        }

        public static void executeSqueak(){
            if(enemyKingSqueak!=0){
                Globals.rc.squeak(enemyKingSqueak);
                
                // System.out.println("Executing Enemy King Squeak");
            }else if(microSqueak!=0){
                Globals.rc.squeak(microSqueak);
                // System.out.println("Micro Squeaking");
                microSqueak=0;
            }else if(mineSqueak!=0){
                Globals.rc.squeak(mineSqueak);
                mineSqueak=0;
            }else if(catSqueak!=0){
                Globals.rc.squeak(catSqueak);
                catSqueak=0;
            }else if(cheeseSqueak!=0){
                Globals.rc.squeak(cheeseSqueak);
                cheeseSqueak=0;
            }else if(retreatSqueak!=0){
                Globals.rc.squeak(retreatSqueak);
                retreatSqueak=0;
            }else if(stuckSqueak!=0){
                Globals.rc.squeak(stuckSqueak);
                stuckSqueak=0;
            }



            // enemyKingSqueak=0;
            // microSqueak=0;
            // mineSqueak=0;
            // catSqueak=0;
            // cheeseSqueak=0;
            // retreatSqueak=0;
            // stuckSqueak=0;
        }

        public static void addSqueak(int typeA, int typeB, int ttl, int payloadA, int payloadB) throws GameActionException {
            int squeak = Squeaks.make(typeA, typeB, ttl, payloadA, payloadB);
            if(typeA == Squeaks.TYPE_ENEMY_KING || typeB == Squeaks.TYPE_ENEMY_KING){
                enemyKingSqueak = squeak;
                
            }else if(typeA == Squeaks.TYPE_MICRO || typeB == Squeaks.TYPE_MICRO){
                microSqueak = squeak;
            }  else if(typeA == Squeaks.TYPE_MINE || typeB == Squeaks.TYPE_MINE){
                mineSqueak = squeak;
            } else if(typeA == Squeaks.TYPE_CAT_SPOTTED || typeB == Squeaks.TYPE_CAT_SPOTTED){
                catSqueak = squeak;
            } else if(typeA == Squeaks.TYPE_CHEESE || typeB == Squeaks.TYPE_CHEESE){
                cheeseSqueak = squeak;
            } else if(typeA == Squeaks.TYPE_RETREAT || typeB == Squeaks.TYPE_RETREAT){
                retreatSqueak = squeak;
            } else if(typeA == Squeaks.TYPE_STUCK || typeB == Squeaks.TYPE_STUCK){
                stuckSqueak = squeak;
            }
        }



    }  
}