package com.cobblelife.challenge.data;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerLifeTest {
    @Test void A_initial() { assertEquals(20, new PlayerLife().lives); }
    @Test void B_individualLoss() { var a = new PlayerLife(); var b = new PlayerLife(); a.loseOne(); assertEquals(19, a.lives); assertEquals(20, b.lives); }
    @Test void C_threeLosses() { var a = new PlayerLife(); var b = new PlayerLife(); a.loseOne(); for (int i = 0; i < 3; i++) a.loseOne(); assertEquals(16, a.lives); assertEquals(20, b.lives); } // continua desde B (19 -> 16)
    @Test void D_rewardAtMax() { var a = new PlayerLife(); assertTrue(a.claimLeague(Region.KANTO)); assertEquals(20, a.lives); }
    @Test void E_rewardFrom13() { var a = new PlayerLife(); a.set(13); a.claimLeague(Region.JOHTO); assertEquals(18, a.lives); }
    @Test void F_noAccumulation() { var a = new PlayerLife(); a.claimLeague(Region.KANTO); a.remove(7); assertEquals(13, a.lives); a.claimLeague(Region.JOHTO); assertEquals(18, a.lives); }
    @Test void G_duplicate() { var a = new PlayerLife(); a.set(5); assertTrue(a.claimLeague(Region.KANTO)); assertFalse(a.claimLeague(Region.KANTO)); assertEquals(10, a.lives); }
    @Test void H_independentProgress() { var a = new PlayerLife(); var b = new PlayerLife(); a.claimLeague(Region.KANTO); assertTrue(b.claimLeague(Region.KANTO)); }
    @Test void K_limits() {
        var a = new PlayerLife(); a.set(19); a.add(5); assertEquals(20, a.lives);
        a.set(0); a.loseOne(); assertEquals(0, a.lives); a.remove(99); assertEquals(0, a.lives); a.set(-3); assertEquals(0, a.lives);
        int[][] t = {{20,20},{19,20},{18,20},{15,20},{13,18},{10,15},{8,13},{5,10},{0,5}};
        for (int[] r : t) { var p = new PlayerLife(); p.set(r[0]); p.claimLeague(Region.HOENN); assertEquals(r[1], p.lives); }
    }
    @Test void reset() { var a = new PlayerLife(); a.claimLeague(Region.KANTO); a.set(3); a.reset(); assertEquals(20, a.lives); assertTrue(a.completed.isEmpty()); }
}
