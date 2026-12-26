package com.example.minigames;

// общий уровень ботов: 0 легко, 1 средне, 2 сложно
final class Difficulty {
    static int level;

    static String name() {
        return new String[]{"Легко", "Средне", "Сложно"}[level];
    }

    static void next() {
        level = (level + 1) % 3;
    }

    static void raise() {
        level = Math.min(2, level + 1);
    }
}
