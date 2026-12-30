package dev.shavne.client;

import java.util.ArrayDeque;

public final class Clicks {
    private static final ArrayDeque<Long> times = new ArrayDeque<>();
    public static void add() { times.add(System.currentTimeMillis()); cps(); }
    public static int cps() {
        long limit = System.currentTimeMillis() - 1000;
        while (!times.isEmpty() && times.peek() < limit) times.poll();
        return times.size();
    }
}
