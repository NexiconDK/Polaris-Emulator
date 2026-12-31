package polaris.hotel.rooms;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The walk lock of HabHeights' "Make User Walk to Furni": on the way the user's own walks are refused. */
class RoomUnitWalkLockTest {

    private static RoomUnit unit(Map<String, Object> cache, RoomTile at, RoomTile goal) {
        RoomUnit unit = mock(RoomUnit.class);
        when(unit.getCacheable()).thenReturn(cache);
        when(unit.getCurrentLocation()).thenReturn(at);
        when(unit.getGoal()).thenReturn(goal);
        return unit;
    }

    @Test
    @DisplayName("on the way to the box's tile the user's own walks are refused")
    void blocksOnTheWay() {
        RoomTile target = mock(RoomTile.class);
        RoomUnit unit = unit(new HashMap<>(), mock(RoomTile.class), target);

        RoomUnitWalkLock.lock(unit, target);

        assertTrue(RoomUnitWalkLock.blocks(unit));
    }

    @Test
    @DisplayName("arriving ends the lock")
    void arrivingEndsIt() {
        RoomTile target = mock(RoomTile.class);
        Map<String, Object> cache = new HashMap<>();
        RoomUnit unit = unit(cache, target, target);

        RoomUnitWalkLock.lock(unit, target);

        assertFalse(RoomUnitWalkLock.blocks(unit));
        assertFalse(cache.containsKey(RoomUnitWalkLock.KEY));
    }

    @Test
    @DisplayName("another goal (a teleport, another box) ends the lock")
    void anotherGoalEndsIt() {
        RoomTile target = mock(RoomTile.class);
        RoomUnit unit = unit(new HashMap<>(), mock(RoomTile.class), mock(RoomTile.class));

        RoomUnitWalkLock.lock(unit, target);

        assertFalse(RoomUnitWalkLock.blocks(unit));
    }

    @Test
    @DisplayName("a stuck walk lets the user go after a few seconds")
    void stallEndsIt() {
        RoomTile target = mock(RoomTile.class);
        RoomTile at = mock(RoomTile.class);
        Map<String, Object> cache = new HashMap<>();
        RoomUnit unit = unit(cache, at, target);
        long past = System.currentTimeMillis() - RoomUnitWalkLock.STALL_MILLIS - 1;
        long until = past + RoomUnitWalkLock.MAX_MILLIS;
        cache.put(RoomUnitWalkLock.KEY, new RoomUnitWalkLock.Lock(target, until, at, past));

        assertFalse(RoomUnitWalkLock.blocks(unit));
    }

    @Test
    @DisplayName("no lock, no unit: nothing is refused")
    void nothingToRefuse() {
        assertFalse(RoomUnitWalkLock.blocks(null));
        assertFalse(RoomUnitWalkLock.blocks(unit(new HashMap<>(), mock(RoomTile.class), null)));
    }
}
