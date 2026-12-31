package polaris.hotel.items.interactions.wiredofficial;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import polaris.hotel.gameclients.GameClient;
import polaris.hotel.items.FurnitureType;
import polaris.hotel.items.Item;
import polaris.hotel.items.interactions.InteractionWiredEffect;
import polaris.hotel.items.interactions.InteractionWiredTrigger;
import polaris.hotel.items.interactions.wired.WiredInputGuard;
import polaris.hotel.items.interactions.wired.WiredSettings;
import polaris.hotel.rooms.Room;
import polaris.hotel.rooms.RoomUnit;
import polaris.hotel.users.User;
import polaris.hotel.users.UserItem;
import polaris.hotel.wired.WiredEffectType;
import polaris.hotel.wired.core.WiredContext;
import polaris.hotel.wired.core.WiredManager;
import polaris.hotel.wired.core.WiredSourceUtil;
import polaris.messages.ServerMessage;
import polaris.messages.incoming.wired.WiredSaveException;
import polaris.messages.outgoing.rooms.items.AddFloorItemComposer;
import polaris.messages.outgoing.rooms.items.AddWallItemComposer;
import polaris.messages.outgoing.rooms.items.RemoveFloorItemComposer;
import polaris.messages.outgoing.rooms.items.RemoveWallItemComposer;

/**
 * Hides furni from the users a stack runs for, or shows them again (HabHeights' "Hide Furni" and "Unhide Hidden
 * Items"). Only those users' clients are told: the furni stay in the room for everybody else and for the room
 * itself. What a box hid is remembered per visit (the avatar the user has in the room), so a new visit shows
 * everything again, and the show box only brings back furni a hide box took away; without picks it brings back
 * all of them.
 *
 * <p>The box name decides which of the two it is: {@code wf_act_remove_furni_inventory} shows, every other name
 * hides. It uses the chase editor: picked furni (or another furni source) and a delay.
 */
public class WiredEffectFurniVisibility extends InteractionWiredEffect {
    /** The furni names that show furni again; every other name hides. */
    static final Set<String> SHOW_NAMES = Set.of("wf_act_remove_furni_inventory");

    private static final WiredEffectType TYPE = WiredEffectType.CHASE;
    /** Furni a hide box took away from an avatar's view, per visit. */
    private static final Map<RoomUnit, Set<Integer>> HIDDEN = Collections.synchronizedMap(new WeakHashMap<>());

    private final Set<UserItem> items = new CopyOnWriteArraySet<>();
    private int furniSource = WiredSourceUtil.SOURCE_SELECTED;
    private int userSource = WiredSourceUtil.SOURCE_TRIGGER;

    public WiredEffectFurniVisibility(ResultSet set, Item baseItem) throws SQLException {
        super(set, baseItem);
    }

    public WiredEffectFurniVisibility(
            int id, int userId, Item item, String extradata, int limitedStack, int limitedSells) {
        super(id, userId, item, extradata, limitedStack, limitedSells);
    }

    /** True for the show box, false for the hide box. */
    boolean shows() {
        Item base = this.getBaseItem();
        return base != null
                && base.getInteractionType() != null
                && SHOW_NAMES.contains(base.getInteractionType().getName());
    }

    /** Whether a hide box has the furni hidden from this avatar now. */
    static boolean isHiddenFor(RoomUnit unit, int itemId) {
        if (unit == null) return false;
        Set<Integer> hidden = HIDDEN.get(unit);
        return hidden != null && hidden.contains(itemId);
    }

    @Override
    public void execute(WiredContext ctx) {
        Room room = ctx.room();
        if (room == null) return;

        List<UserItem> targets = WiredSourceUtil.resolveItems(ctx, this.furniSource, this.items);
        boolean show = this.shows();

        for (RoomUnit unit : WiredSourceUtil.resolveUsers(ctx, this.userSource)) {
            User user = room.getUser(unit);
            if (user == null || user.getClient() == null) continue;

            if (show) {
                this.showFor(room, user, unit, targets);
            } else {
                this.hideFor(user, unit, targets);
            }
        }
    }

    private void hideFor(User user, RoomUnit unit, List<UserItem> targets) {
        Set<Integer> hidden = HIDDEN.computeIfAbsent(unit, ignored -> Collections.synchronizedSet(new HashSet<>()));
        for (UserItem item : targets) {
            if (item == null || item.getBaseItem() == null || !hidden.add(item.getId())) continue;

            if (item.getBaseItem().getType() == FurnitureType.WALL) {
                user.getClient().sendResponse(new RemoveWallItemComposer(item, true));
            } else {
                user.getClient().sendResponse(new RemoveFloorItemComposer(item, true, true));
            }
        }
    }

    private void showFor(Room room, User user, RoomUnit unit, List<UserItem> targets) {
        Set<Integer> hidden = HIDDEN.get(unit);
        if (hidden == null || hidden.isEmpty()) return;

        // No picks: everything the hide boxes took away comes back.
        List<UserItem> shown = new ArrayList<>();
        if (this.items.isEmpty() && this.furniSource == WiredSourceUtil.SOURCE_SELECTED) {
            for (Integer id : new ArrayList<>(hidden)) {
                UserItem item = room.getUserItem(id);
                if (item != null) shown.add(item);
            }
            hidden.clear();
        } else {
            for (UserItem item : targets) {
                if (item != null && hidden.remove(item.getId())) shown.add(item);
            }
        }

        for (UserItem item : shown) {
            if (item.getBaseItem() == null || item.getRoomId() != room.getId()) continue;

            String owner = room.getFurniOwnerName(item.getUserId());
            if (item.getBaseItem().getType() == FurnitureType.WALL) {
                user.getClient().sendResponse(new AddWallItemComposer(item, owner));
            } else {
                user.getClient().sendResponse(new AddFloorItemComposer(item, owner));
            }
        }
    }

    @Override
    public void serializeWiredData(ServerMessage message, Room room) {
        List<UserItem> valid = new ArrayList<>();
        for (UserItem item : this.items) {
            if (room != null && room.getUserItem(item.getId()) != null) valid.add(item);
        }
        this.items.retainAll(valid);

        message.appendBoolean(false);
        message.appendInt(WiredManager.MAXIMUM_FURNI_SELECTION);
        message.appendInt(valid.size());
        for (UserItem item : valid) message.appendInt(item.getId());
        message.appendInt(this.getBaseItem().getSpriteId());
        message.appendInt(this.getId());
        message.appendString("");
        message.appendInt(0);
        message.appendInt(0);
        message.appendInt(TYPE.code);
        message.appendInt(this.getDelay());

        List<Integer> invalidTriggers = new ArrayList<>();
        if (room != null && room.getRoomSpecialTypes() != null) {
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

        int[] ids = settings.getFurniIds();
        if (ids.length > WiredManager.MAXIMUM_FURNI_SELECTION) throw new WiredSaveException("Too many furni selected");

        Room room = settings.getRoom() != null ? settings.getRoom() : this.getRoom();
        this.items.clear();
        if (room != null) {
            for (int id : ids) {
                UserItem item = room.getUserItem(id);
                if (item != null) this.items.add(item);
            }
        }
        this.furniSource = settings.furniSource(0, WiredSourceUtil.SOURCE_SELECTED);
        this.userSource = settings.userSource(0, WiredSourceUtil.SOURCE_TRIGGER);
        this.setDelay(delay);
        return true;
    }

    @Override
    public String getWiredData() {
        List<Integer> ids = new ArrayList<>();
        for (UserItem item : this.items) ids.add(item.getId());
        return WiredManager.getGson().toJson(new JsonData(this.getDelay(), ids, this.furniSource, this.userSource));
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
        this.furniSource = data.furniSource;
        this.userSource = data.userSource;
        if (data.itemIds != null && room != null) {
            for (Integer id : data.itemIds) {
                if (id == null) continue;
                UserItem item = room.getUserItem(id);
                if (item != null) this.items.add(item);
            }
        }
    }

    @Override
    public void onPickUp() {
        this.items.clear();
        this.furniSource = WiredSourceUtil.SOURCE_SELECTED;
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
        List<Integer> itemIds;
        int furniSource;
        int userSource;

        JsonData(int delay, List<Integer> itemIds, int furniSource, int userSource) {
            this.delay = delay;
            this.itemIds = itemIds;
            this.furniSource = furniSource;
            this.userSource = userSource;
        }
    }
}
