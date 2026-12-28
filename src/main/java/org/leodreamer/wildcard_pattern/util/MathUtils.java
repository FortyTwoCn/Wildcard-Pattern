package org.leodreamer.wildcard_pattern.util;

public class MathUtils {
    public static int saturatedCast(long number) {
        if (number > 2147483647L) {
            return Integer.MAX_VALUE;
        } else {
            return number < -2147483648L ? Integer.MIN_VALUE : (int)number;
        }
    }
}
