package com.patchnote.visualswap.client.tracker;

import java.util.ArrayList;
import java.util.List;

/// Every hotbar slot requested through {@code Inventory.setSelectedSlot} since the last end-of-tick consume. When a
/// player presses two hotbar keys in one tick the first request is overwritten by the later one; those overwritten
/// (locked-out) requests are what the tick-lockout visual reports.
public final class HotbarRequestSignal
{
    private static final List<Integer> requests = new ArrayList<>(4);

    private HotbarRequestSignal() { }

    public static void mark(int slot)
    {
        if (!requests.contains(slot)) requests.add(slot);
    }

    public static List<Integer> consume()
    {
        if (requests.isEmpty()) return List.of();
        List<Integer> copy = List.copyOf(requests);
        requests.clear();
        return copy;
    }

    public static void clear() { requests.clear(); }
}
