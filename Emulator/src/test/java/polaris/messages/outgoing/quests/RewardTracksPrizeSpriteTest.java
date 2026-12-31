package polaris.messages.outgoing.quests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import polaris.messages.outgoing.Outgoing;

/** A prize's product item type travels as a short: a furni whose sprite id does not fit must not break the packet. */
class RewardTracksPrizeSpriteTest {

    @Test
    void aSpriteIdThatFitsTravelsAsItIs() {
        assertEquals(1234, productItemTypeIdOf(prize(1234)));
    }

    @Test
    void aSpriteIdAboveTheShortRangeTravelsAsZeroWithItsName() {
        ByteBuf payload = compose(prize(600234));

        assertEquals(0, readProductItemTypeId(payload), "the client then finds the furni by the name in extraParams");
        assertEquals("furni", readString(payload));
        assertEquals("s:valentine_rare", readString(payload));
    }

    @Test
    void aSpriteIdBetweenTheSignedAndUnsignedLimitAlsoTravelsAsZero() {
        // The client reads a signed short, so 40000 would arrive as a negative id.
        assertEquals(0, productItemTypeIdOf(prize(40000)));
    }

    private static RewardTracksComposer.Prize prize(int productItemTypeId) {
        return new RewardTracksComposer.Prize(
                "p1", 10, productItemTypeId, "furni", "s:valentine_rare", 1, false, true, false);
    }

    private static int productItemTypeIdOf(RewardTracksComposer.Prize prize) {
        return readProductItemTypeId(compose(prize));
    }

    private static ByteBuf compose(RewardTracksComposer.Prize prize) {
        RewardTracksComposer.Track track = new RewardTracksComposer.Track(
                "season_1", "blue", 0, false, 0, 0, 0, 0, false, false, false, List.of(), List.of(prize));
        ByteBuf payload =
                new RewardTracksComposer(false, List.of(track), false).compose().get();

        payload.skipBytes(4);
        assertEquals(Outgoing.RewardTracksComposer, payload.readUnsignedShort());
        payload.readBoolean();
        assertEquals(1, payload.readInt());
        assertEquals("season_1", readString(payload));
        assertEquals("blue", readString(payload));
        payload.readInt();
        payload.readBoolean();
        payload.readBoolean();
        payload.readBoolean();
        payload.readBoolean();
        assertEquals(0, payload.readInt(), "tasks");
        assertEquals(1, payload.readInt(), "prizes");
        assertEquals("p1", readString(payload));
        assertEquals(10, payload.readInt());
        return payload;
    }

    private static int readProductItemTypeId(ByteBuf payload) {
        return payload.readShort();
    }

    private static String readString(ByteBuf payload) {
        int length = payload.readUnsignedShort();
        return payload.readCharSequence(length, StandardCharsets.UTF_8).toString();
    }
}
