package org.example.steamlib.common.protocol;

/** Единая шкала личной оценки (звёзды в интерфейсе, CHECK в schema.sql, проверка на сервере). */
public final class RatingScale {
    public static final int MIN = 1;
    public static final int MAX = 5;

    private RatingScale() {
    }

    public static boolean isValid(int rating) {
        return rating >= MIN && rating <= MAX;
    }
}
