package com.cobblelife.challenge.data;

import java.util.EnumSet;
import java.util.Set;

/** Logica pura (sin dependencias de Minecraft) para poder probarla de forma aislada. */
public final class PlayerLife {
    public static final int MAX_LIVES = 20;
    public static final int LEAGUE_REWARD = 5;

    public int lives = MAX_LIVES;
    public Region region = Region.KANTO;
    public final Set<Region> completed = EnumSet.noneOf(Region.class);

    public static int clamp(int v) { return Math.max(0, Math.min(MAX_LIVES, v)); }

    public void set(int v) { lives = clamp(v); }
    public void add(int v) { lives = clamp(lives + v); }
    public void remove(int v) { lives = clamp(lives - v); }
    public void loseOne() { remove(1); }

    /** @return false si la region ya habia sido reclamada. No se acumula exceso sobre 20. */
    public boolean claimLeague(Region r) {
        if (completed.contains(r)) return false;
        completed.add(r);
        add(LEAGUE_REWARD);
        return true;
    }

    public void reset() { lives = MAX_LIVES; completed.clear(); }
}
