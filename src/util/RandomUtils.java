package util;

import java.util.Random;

public class RandomUtils {
    private static final Random RANDOM = new Random();

    private RandomUtils() {
    }

    public static long exponentialTimeMillis(double lambdaPerSecond) {
        if (lambdaPerSecond <= 0) {
            throw new IllegalArgumentException("lambdaPerSecond deve essere > 0");
        }

        double u = RANDOM.nextDouble();
        double valueSeconds = -Math.log(1.0 - u) / lambdaPerSecond;
        long millis = (long) (valueSeconds * 1000.0);

        return Math.max(millis, 1L);
    }

    public static long uniformTimeMillis(long min, long max) {
        if (min < 0 || max < 0 || max < min) {
            throw new IllegalArgumentException("Intervallo non valido per uniformTimeMillis");
        }

        if (min == max) {
            return min;
        }

        long bound = max - min + 1;
        long value = min + (long) (RANDOM.nextDouble() * bound);
        return Math.min(value, max);
    }
}