package com.onandon.nutrition;

/** When an estimate is a range, the app always reports one number: the higher one. */
public final class CalorieRange {
    private CalorieRange() {
    }

    public static double single(double a, double b) {
        return Math.max(a, b);
    }
}
