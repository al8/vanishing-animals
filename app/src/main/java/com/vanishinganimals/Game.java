package com.vanishinganimals;

import java.util.Random;

/** Rules and state of one game. Colors are {red, green, blue} levels from 0 to 255. */
final class Game {
    enum Animal { ELEPHANT, WHALE, CAT, BIRD }

    static final int MAX = 255;
    private static final int MIN_START_DISTANCE = 128;

    /** The background, which the player changes. */
    final int[] mix = {MAX, MAX, MAX};
    /** The animal's color, fixed for the round. */
    final int[] target = new int[3];
    Animal animal;
    /** The player's color when Compare was first pressed this round, or null before that. */
    int[] lockedMix;
    private boolean touched;

    /** Keeps the background; picks a different animal, in a color that is not already close to it. */
    void newRound(Random random) {
        Animal previous = animal;
        do {
            animal = Animal.values()[random.nextInt(Animal.values().length)];
        } while (animal == previous);
        do {
            for (int i = 0; i < 3; i++) target[i] = random.nextInt(MAX + 1);
        } while (off(mix, 0) + off(mix, 1) + off(mix, 2) < MIN_START_DISTANCE);
        lockedMix = null;
        touched = false;
    }

    void setLevel(int color, int level) {
        touched = true;
        mix[color] = Math.max(0, Math.min(MAX, level));
    }

    void lockScore() {
        if (lockedMix == null) lockedMix = mix.clone();
    }

    /** Whether starting a new round would throw away mixing that has not been scored yet. */
    boolean hasUnscoredWork() {
        return touched && lockedMix == null;
    }

    int off(int[] color, int i) {
        return Math.abs(color[i] - target[i]);
    }

    /** Square root makes the last few levels matter most: 10 off costs 20 points, 1 off costs 6. */
    int points(int[] color, int i) {
        return (int) Math.round(100 - 100 * Math.sqrt(off(color, i) / (double) MAX));
    }

    int score(int[] color) {
        return (points(color, 0) + points(color, 1) + points(color, 2)) / 3;
    }
}
