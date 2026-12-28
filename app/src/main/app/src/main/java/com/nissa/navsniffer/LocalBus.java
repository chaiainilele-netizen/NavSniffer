package com.nissa.navsniffer;

import java.util.ArrayList;
import java.util.List;

public class LocalBus {
    public interface Listener { void onLog(String s); }
    private static final List<Listener> listeners = new ArrayList<>();

    public static void subscribe(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public static void unsubscribe(Listener l) {
        listeners.remove(l);
    }

    public static void publish(String s) {
        ArrayList<Listener> copy = new ArrayList<>(listeners);
        for (Listener l : copy) {
            try { l.onLog(s); } catch (Exception ignored) {}
        }
    }
}
