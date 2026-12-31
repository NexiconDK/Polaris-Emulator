package polaris.hotel.rooms;

import java.util.Map;

/**
 * A walk a WIRED box started that the user cannot break off by walking elsewhere (HabHeights' "Make User Walk to
 * Furni"). The lock lives on the room unit and ends when the user arrives, takes another goal, stops getting closer
 * for {@link #STALL_MILLIS} (no way through) or after {@link #MAX_MILLIS}.
 */
public final class RoomUnitWalkLock {
    static final String KEY = "wired.walk_lock";
    static final long MAX_MILLIS = 30_000L;
    static final long STALL_MILLIS = 3_000L;

    private RoomUnitWalkLock() {}

    /** Locks the unit's own walking until it reaches the tile the box sent it to. */
    public static void lock(RoomUnit unit, RoomTile target) {
        Map<String, Object> cache = unit != null ? unit.getCacheable() : null;
        if (cache == null || target == null) return;

        long now = System.currentTimeMillis();
        cache.put(KEY, new Lock(target, now + MAX_MILLIS, unit.getCurrentLocation(), now));
    }

    /** Whether the user's own walk request is refused now; a lock that has run its course is dropped. */
    public static boolean blocks(RoomUnit unit) {
        Map<String, Object> cache = unit != null ? unit.getCacheable() : null;
        if (cache == null || !(cache.get(KEY) instanceof Lock lock)) return false;

        long now = System.currentTimeMillis();
        RoomTile current = unit.getCurrentLocation();
        Lock seen = lock;
        if (current != null && !current.equals(lock.lastTile())) {
            seen = new Lock(lock.target(), lock.until(), current, now);
            cache.put(KEY, seen);
        }

        boolean active = now < seen.until()
                && now - seen.lastMoved() < STALL_MILLIS
                && lock.target().equals(unit.getGoal())
                && !lock.target().equals(current);
        if (!active) cache.remove(KEY);
        return active;
    }

    record Lock(RoomTile target, long until, RoomTile lastTile, long lastMoved) {}
}
