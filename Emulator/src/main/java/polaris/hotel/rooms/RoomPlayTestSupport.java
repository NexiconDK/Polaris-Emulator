package polaris.hotel.rooms;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import polaris.hotel.items.FurnitureUsagePolicy;
import polaris.hotel.permissions.Permission;
import polaris.hotel.users.User;
import polaris.hotel.users.UserItem;
import polaris.hotel.users.UserStats;

/**
 * AIR playtest mode (the wired menu preference) on the server. While it is on, the room acts for
 * the user as for a visitor without rights wherever AIR's client refuses it: the controller level
 * reads {@code NOT_CONTROLLER}, moving, rotating, picking up and ejecting furni, pets and bots is
 * refused, and only furni that everybody may use ({@link FurnitureUsagePolicy#EVERYBODY}) can be
 * used. The room's free furni movements mode ({@code ConfigurationItemStates}) lifts the furni
 * checks, as in AIR.
 *
 * <p>Beyond AIR, this hotel also refuses the building rights AIR's playtest check leaves alone (see
 * {@link #isBuildingRefused}).
 *
 * <p>Ownership, staff tools, room settings, kicking and banning and the wired menu (its own
 * permissions) stay as they are.
 *
 * <p>The game mode WIRED boxes turn the same mode on for one visit: it lives on the avatar the user
 * has in the room, so leaving the room ends it, and the free furni movements permission does not lift it
 * (a game cannot be played around by whoever may move furni).
 */
public final class RoomPlayTestSupport {
    /** Avatars a game mode box put in game mode; a new visit is a new avatar, so it starts without. */
    private static final Map<RoomUnit, Boolean> WIRED_GAME_MODE = Collections.synchronizedMap(new WeakHashMap<>());

    private RoomPlayTestSupport() {}

    /** Whether a game mode box has the user in game mode for this visit. */
    public static boolean isWiredGameMode(User user) {
        RoomUnit unit = user != null ? user.getRoomUnit() : null;
        return unit != null && WIRED_GAME_MODE.containsKey(unit);
    }

    /**
     * Turns the game mode boxes' mode on or off for the user's current visit and sends the rights the room
     * now reports. Returns false when nothing changed.
     */
    public static boolean setWiredGameMode(User user, boolean on) {
        RoomUnit unit = user != null ? user.getRoomUnit() : null;
        if (unit == null) {
            return false;
        }
        boolean changed = on ? WIRED_GAME_MODE.put(unit, Boolean.TRUE) == null : WIRED_GAME_MODE.remove(unit) != null;
        if (changed) {
            onPlayTestModeChanged(user);
        }
        return changed;
    }

    /** The user's playtest switch, as the last saved wired menu preferences left it. */
    public static boolean isPlayTestMode(User user) {
        if (user == null) {
            return false;
        }

        UserStats stats = user.getUserStats();
        return (stats != null && stats.isPlayTestMode()) || isWiredGameMode(user);
    }

    /**
     * The room's free furni movements mode for this viewer, which is what {@code
     * ConfigurationItemStates} sends: the {@code acc_moverotate} permission.
     */
    public static boolean hasFreeFurniMovementsMode(User user) {
        return user != null && user.hasPermission(Permission.ACC_MOVEROTATE);
    }

    /** True when playtest refuses moving, rotating, picking up and rights-only use for this user. */
    public static boolean isRestricted(User user) {
        return (isPlayTestMode(user) && !hasFreeFurniMovementsMode(user)) || isWiredGameMode(user);
    }

    /**
     * The hotel's own addition beyond AIR: in playtest the user cannot build either. Placing furni,
     * post-its, paint, pets and bots from the inventory (Builders Club too), the dimmer and the
     * background toner settings, the stack helper height and the build height are refused with the
     * room's usual no-rights answer. The free furni movements mode lifts it, as it lifts the furni
     * checks.
     */
    public static boolean isBuildingRefused(User user) {
        return isRestricted(user);
    }

    /** AIR {@code useObject}: in playtest only furni with usage policy 2 (everybody) can be used. */
    public static boolean mayUse(User user, UserItem item) {
        return !isRestricted(user) || FurnitureUsagePolicy.of(item) >= FurnitureUsagePolicy.EVERYBODY;
    }

    /** The controller level sent to the user: none while playtest is on, as AIR's session reads it. */
    public static RoomRightLevels reportedLevel(User user, RoomRightLevels level) {
        return isPlayTestMode(user) ? RoomRightLevels.NONE : level;
    }

    /**
     * The switch was flipped: the rights the user's room reports change with it, so they are sent
     * again straight away (level 0 when it is on, the real level when it is off).
     */
    public static void onPlayTestModeChanged(User user) {
        if (user == null || user.getUserInfo() == null || user.getRoomUnit() == null) {
            return;
        }

        Room room = user.getUserInfo().getCurrentRoom();

        if (room != null) {
            room.refreshRightsForUser(user);
        }
    }
}
