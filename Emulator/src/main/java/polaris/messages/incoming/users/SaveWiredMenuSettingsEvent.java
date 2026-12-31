package polaris.messages.incoming.users;

import polaris.hotel.rooms.Room;
import polaris.hotel.rooms.RoomPlayTestSupport;
import polaris.hotel.users.User;
import polaris.messages.incoming.MessageHandler;

/**
 * Official wired menu preferences (1226): the whisper switch in its own column, the rest of the
 * menu preferences as one stored text, sent back in the user settings.
 *
 * <p>Switching playtest off also ends a game mode box's mode for whoever may change the room's wired, so the owner
 * and the builders are never locked out of their own room by an "enters room" stack.
 */
public class SaveWiredMenuSettingsEvent extends MessageHandler {
    @Override
    public void handle() throws Exception {
        UserPreferencePackets.WiredMenuPreferences preferences =
                UserPreferencePackets.parseWiredMenuPreferences(this.packet);

        User user = this.client.getUser();
        boolean wasPlayTestMode = user.getUserStats().isPlayTestMode();

        user.getUserStats().setWiredWhisperDisabled(preferences.wiredWhisperDisabled());
        user.getUserStats().setWiredMenuPreferences(preferences.encode());

        Room room = user.getUserInfo() != null ? user.getUserInfo().getCurrentRoom() : null;
        if (!user.getUserStats().isPlayTestMode()
                && room != null
                && room.canModifyWired(user)
                && RoomPlayTestSupport.setWiredGameMode(user, false)) {
            // The rights went out with the game mode.
            return;
        }

        // AIR sends the preferences on every playtest switch; the room applies it at once.
        if (wasPlayTestMode != user.getUserStats().isPlayTestMode()) {
            RoomPlayTestSupport.onPlayTestModeChanged(user);
        }
    }
}
