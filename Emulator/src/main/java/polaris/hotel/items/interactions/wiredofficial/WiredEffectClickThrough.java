package polaris.hotel.items.interactions.wiredofficial;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import polaris.hotel.gameclients.GameClient;
import polaris.hotel.items.Item;
import polaris.hotel.items.interactions.InteractionWiredEffect;
import polaris.hotel.items.interactions.InteractionWiredTrigger;
import polaris.hotel.items.interactions.wired.WiredInputGuard;
import polaris.hotel.items.interactions.wired.WiredSettings;
import polaris.hotel.rooms.Room;
import polaris.hotel.rooms.RoomUnit;
import polaris.hotel.users.User;
import polaris.hotel.wired.WiredEffectType;
import polaris.hotel.wired.core.WiredContext;
import polaris.hotel.wired.core.WiredManager;
import polaris.hotel.wired.core.WiredSourceUtil;
import polaris.messages.ServerMessage;
import polaris.messages.incoming.wired.WiredSaveException;
import polaris.messages.outgoing.wired.WiredClickSettingsComposer;

/**
 * HabHeights' "Click Through On" and "Click Through Off": with it on, a click on an avatar goes through to the
 * floor and opens no menu above its head; off, avatars are clicked as usual. It is the official click settings
 * box with its avatar option fixed ({@link WiredClickSettingsComposer}): the client applies it and forgets it
 * when the user leaves the room. Furni clicks are left as they are by default.
 *
 * <p>The box name decides which of the two it is: {@code wfactclickthroughusereffecton} turns it on, every other
 * name off. It has no settings beyond the delay.
 */
public class WiredEffectClickThrough extends InteractionWiredEffect {
    /** The furni names that turn the switch on; every other name turns it off. */
    static final Set<String> ON_NAMES = Set.of("wfactclickthroughusereffecton");

    private static final WiredEffectType TYPE = WiredEffectType.RESET_TIMERS;

    private int userSource = WiredSourceUtil.SOURCE_TRIGGER;

    public WiredEffectClickThrough(ResultSet set, Item baseItem) throws SQLException {
        super(set, baseItem);
    }

    public WiredEffectClickThrough(
            int id, int userId, Item item, String extradata, int limitedStack, int limitedSells) {
        super(id, userId, item, extradata, limitedStack, limitedSells);
    }

    /** True for the box that turns it on. */
    boolean turnsOn() {
        Item base = this.getBaseItem();
        return base != null
                && base.getInteractionType() != null
                && ON_NAMES.contains(base.getInteractionType().getName());
    }

    @Override
    public void execute(WiredContext ctx) {
        Room room = ctx.room();
        if (room == null) return;

        boolean on = this.turnsOn();
        for (RoomUnit unit : WiredSourceUtil.resolveUsers(ctx, this.userSource)) {
            User user = room.getUser(unit);
            // Bots and pets have neither rights nor a client.
            if (user == null || user.getClient() == null) continue;

            int userMode = on
                    ? WiredClickSettingsComposer.CLICK_USER_PASS_THROUGH
                    : WiredClickSettingsComposer.CLICK_USER_DEFAULT;
            user.getClient()
                    .sendResponse(
                            new WiredClickSettingsComposer(userMode, WiredClickSettingsComposer.CLICK_FURNI_DEFAULT));
        }
    }

    @Override
    public void serializeWiredData(ServerMessage message, Room room) {
        message.appendBoolean(false);
        message.appendInt(0);
        message.appendInt(0);
        message.appendInt(this.getBaseItem().getSpriteId());
        message.appendInt(this.getId());
        message.appendString("");
        message.appendInt(0);
        message.appendInt(0);
        message.appendInt(TYPE.code);
        message.appendInt(this.getDelay());

        List<Integer> invalidTriggers = new ArrayList<>();
        if (this.requiresTriggeringUser() && room != null && room.getRoomSpecialTypes() != null) {
            for (InteractionWiredTrigger trigger : room.getRoomSpecialTypes().getTriggers(this.getX(), this.getY())) {
                if (!trigger.isTriggeredByRoomUnit())
                    invalidTriggers.add(trigger.getBaseItem().getSpriteId());
            }
        }
        message.appendInt(invalidTriggers.size());
        for (int spriteId : invalidTriggers) message.appendInt(spriteId);
    }

    @Override
    public boolean saveData(WiredSettings settings, GameClient gameClient) throws WiredSaveException {
        int delay = settings.getDelay();
        if (delay < 0 || delay > WiredInputGuard.maxDelay()) throw new WiredSaveException("Delay too long");

        this.userSource = settings.userSource(0, WiredSourceUtil.SOURCE_TRIGGER);
        this.setDelay(delay);
        return true;
    }

    @Override
    public String getWiredData() {
        return WiredManager.getGson().toJson(new JsonData(this.getDelay(), this.userSource));
    }

    @Override
    public void loadWiredData(ResultSet set, Room room) throws SQLException {
        this.onPickUp();
        String wiredData = set.getString("wired_data");
        if (wiredData == null || !wiredData.startsWith("{")) return;

        JsonData data;
        try {
            data = WiredManager.getGson().fromJson(wiredData, JsonData.class);
        } catch (RuntimeException exception) {
            return;
        }
        if (data == null) return;

        this.setDelay(Math.max(0, Math.min(data.delay, WiredInputGuard.maxDelay())));
        this.userSource = data.userSource;
    }

    @Override
    public void onPickUp() {
        this.userSource = WiredSourceUtil.SOURCE_TRIGGER;
        this.setDelay(0);
    }

    @Override
    public WiredEffectType getType() {
        return TYPE;
    }

    @Override
    public boolean requiresTriggeringUser() {
        return this.userSource == WiredSourceUtil.SOURCE_TRIGGER;
    }

    @Deprecated
    @Override
    public boolean execute(RoomUnit roomUnit, Room room, Object[] stuff) {
        return false;
    }

    static class JsonData {
        int delay;
        int userSource;

        JsonData(int delay, int userSource) {
            this.delay = delay;
            this.userSource = userSource;
        }
    }
}
