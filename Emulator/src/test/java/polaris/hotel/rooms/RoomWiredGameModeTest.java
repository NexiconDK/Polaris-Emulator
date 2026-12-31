package polaris.hotel.rooms;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import polaris.hotel.permissions.Permission;
import polaris.hotel.users.User;
import polaris.hotel.users.UserInfo;
import polaris.hotel.users.UserStats;

/**
 * The game mode WIRED boxes put one user in the playtest restrictions for the current visit; the free
 * furni movements permission does not lift them, and a new visit (a new avatar) starts without.
 */
class RoomWiredGameModeTest {

    private static User user(RoomUnit unit, Room room, boolean freeMovements) {
        User user = mock(User.class);
        UserInfo info = mock(UserInfo.class);
        UserStats stats = mock(UserStats.class);
        when(user.getUserInfo()).thenReturn(info);
        when(user.getUserStats()).thenReturn(stats);
        when(user.getRoomUnit()).thenReturn(unit);
        when(user.hasPermission(Permission.ACC_MOVEROTATE)).thenReturn(freeMovements);
        when(info.getCurrentRoom()).thenReturn(room);
        return user;
    }

    @Test
    @DisplayName("on restricts the user and refreshes rights; off lifts it again")
    void onAndOff() {
        Room room = mock(Room.class);
        User user = user(mock(RoomUnit.class), room, false);

        assertFalse(RoomPlayTestSupport.isRestricted(user));
        assertTrue(RoomPlayTestSupport.setWiredGameMode(user, true));
        assertTrue(RoomPlayTestSupport.isWiredGameMode(user));
        assertTrue(RoomPlayTestSupport.isPlayTestMode(user));
        assertTrue(RoomPlayTestSupport.isRestricted(user));

        assertFalse(RoomPlayTestSupport.setWiredGameMode(user, true), "already on: nothing changes");
        assertTrue(RoomPlayTestSupport.setWiredGameMode(user, false));
        assertFalse(RoomPlayTestSupport.isRestricted(user));
        assertFalse(RoomPlayTestSupport.setWiredGameMode(user, false), "already off: nothing changes");

        verify(room, times(2)).refreshRightsForUser(user);
    }

    @Test
    @DisplayName("the free furni movements permission does not lift game mode")
    void freeMovementsDoNotLiftIt() {
        User user = user(mock(RoomUnit.class), mock(Room.class), true);

        RoomPlayTestSupport.setWiredGameMode(user, true);
        try {
            assertTrue(RoomPlayTestSupport.isRestricted(user));
        } finally {
            RoomPlayTestSupport.setWiredGameMode(user, false);
        }
    }

    @Test
    @DisplayName("a new visit is a new avatar and starts without game mode")
    void endsWithTheVisit() {
        Room room = mock(Room.class);
        User first = user(mock(RoomUnit.class), room, false);
        RoomPlayTestSupport.setWiredGameMode(first, true);

        try {
            User again = user(mock(RoomUnit.class), room, false);
            assertFalse(RoomPlayTestSupport.isWiredGameMode(again));
            assertFalse(RoomPlayTestSupport.isRestricted(again));
        } finally {
            RoomPlayTestSupport.setWiredGameMode(first, false);
        }
    }

    @Test
    @DisplayName("a user without an avatar is left alone")
    void noAvatar() {
        Room room = mock(Room.class);
        User user = user(null, room, false);

        assertFalse(RoomPlayTestSupport.setWiredGameMode(user, true));
        assertFalse(RoomPlayTestSupport.isWiredGameMode(user));
        verify(room, never()).refreshRightsForUser(user);
    }
}
