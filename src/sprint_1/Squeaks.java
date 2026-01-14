package sprint_1;

public class Squeaks {

    
    public static final int TYPE_MINE = 1;
    public static final int TYPE_MICRO = 3;
    public static final int TYPE_CHEESE = 2;
    public static final int TYPE_CAT_SPOTTED = 4;
    public static final int TYPE_ENEMY_KING = 5;
    public static final int TYPE_RETREAT = 6;
    public static final int TYPE_STUCK = 7;
    // public static final int TYPE_CLEAR = 7;




    private static final int SHIFT_TYPE_A = 30;
    private static final int SHIFT_TYPE_B = 27;
    private static final int SHIFT_TTL  = 24;
    private static final int SHIFT_A    = 12;

    private static final int MASK_TYPE_A = 0x3;
    private static final int MASK_TYPE_B = 0x7;
    private static final int MASK_TTL  = 0x1F;
    private static final int MASK_12   = 0xFFF;



    /**
     * Generates a squeak message.
     * @param typea message type (0–3)
     * @param typeb message type (0–7)
     * @param ttl  time-to-live (0–7)
     * @param a    12-bit payload A
     * @param b    12-bit payload B
     */
    public static int make(int typea, int typeb, int ttl, int a, int b) {
        return ((typea & MASK_TYPE_A) << SHIFT_TYPE_A)
             | ((typeb & MASK_TYPE_B) << SHIFT_TYPE_B)
             | ((ttl  & MASK_TTL)  << SHIFT_TTL)
             | ((a    & MASK_12)   << SHIFT_A)
             |  (b    & MASK_12);
    }

    // ========= READERS =========

    public static int getTypeA(int squeak) {
            return (squeak >>> SHIFT_TYPE_A) & MASK_TYPE_A;
    }

    public static int getTypeB(int squeak) {
            return (squeak >>> SHIFT_TYPE_B) & MASK_TYPE_B;
    }

    public static int getTTL(int squeak) {
        return (squeak >>> SHIFT_TTL) & MASK_TTL;
    }

    public static int getPayloadA(int squeak) {
        return (squeak >>> SHIFT_A) & MASK_12;
    }

    public static int getPayloadB(int squeak) {
        return squeak & MASK_12;
    }

    // ========= TTL UPDATE =========

    /** Returns squeak with TTL decremented by 1 (not clamped) */
    public static int decTTL(int squeak) {
        int ttl = getTTL(squeak) - 1;
        if (ttl < 0) ttl = 0;

        return make(
            getTypeA(squeak),
            getTypeB(squeak),
            ttl,
            getPayloadA(squeak),
            getPayloadB(squeak)
        );
    }



}
