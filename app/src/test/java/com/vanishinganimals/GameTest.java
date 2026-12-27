package com.vanishinganimals;

import static org.junit.Assert.*;

import java.util.Random;
import org.junit.Test;

public class GameTest {
    private static Game game(int r, int g, int b) {
        Game game = new Game();
        game.newRound(new Random(1));
        game.target[0] = r;
        game.target[1] = g;
        game.target[2] = b;
        return game;
    }

    @Test public void scoreRewardsPrecision() {
        Game g = game(100, 100, 100);
        assertEquals(100, g.score(new int[] {100, 100, 100}));
        assertEquals(98, g.score(new int[] {101, 100, 100}));
        assertEquals(94, g.score(new int[] {101, 99, 101}));
        assertEquals(80, g.score(new int[] {110, 90, 110}));
        assertEquals(0, game(0, 0, 0).score(new int[] {255, 255, 255}));
    }

    @Test public void levelsAreClamped() {
        Game g = game(0, 0, 0);
        g.setLevel(0, 300);
        g.setLevel(1, -5);
        assertArrayEquals(new int[] {255, 0, 255}, g.mix);
    }

    @Test public void firstCompareLocksTheScoreUntilNextRound() {
        Game g = game(0, 0, 0);
        assertNull(g.lockedMix);
        g.lockScore();
        g.setLevel(0, 0);
        g.lockScore();
        assertEquals(0, g.score(g.lockedMix));
        assertEquals(33, g.score(g.mix));
        g.newRound(new Random(2));
        assertNull(g.lockedMix);
    }

    @Test public void workIsUnscoredFromFirstColorChangeUntilCompare() {
        Game g = game(0, 0, 0);
        assertFalse(g.hasUnscoredWork());
        g.setLevel(0, 255);
        assertTrue(g.hasUnscoredWork());
        g.lockScore();
        assertFalse(g.hasUnscoredWork());
        g.setLevel(0, 10);
        assertFalse(g.hasUnscoredWork());
        g.newRound(new Random(2));
        assertFalse(g.hasUnscoredWork());
    }

    @Test public void newRoundsKeepColorChangeAnimalAndStartFarAway() {
        Game g = new Game();
        Random random = new Random(3);
        g.newRound(random);
        assertArrayEquals(new int[] {255, 255, 255}, g.mix);
        g.setLevel(1, 120);
        for (int i = 0; i < 1000; i++) {
            Game.Animal previous = g.animal;
            g.newRound(random);
            assertNotEquals(previous, g.animal);
            assertArrayEquals(new int[] {255, 120, 255}, g.mix);
            assertTrue(g.off(g.mix, 0) + g.off(g.mix, 1) + g.off(g.mix, 2) >= 128);
        }
    }
}
