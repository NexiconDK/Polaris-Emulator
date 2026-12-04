package polaris.hotel.modtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * The sanction window always said one day of probation was left: the hours left were sent as a fixed 0, and the
 * client shows them as {@code hours / 24 + 1} days.
 */
class SanctionProbationHoursLeftTest {

    private static final Path COMPOSER =
            Path.of("src/main/java/polaris/messages/outgoing/modtool/ModToolSanctionInfoComposer.java");

    private static final int NOW = 1_796_421_439;
    private static final int HOUR = 3600;
    private static final int DAY = 24 * HOUR;

    @Test
    void theHoursLeftAreCountedToTheEndOfTheProbation() {
        assertEquals(30 * 24, ModToolSanctions.probationHoursLeft(NOW + 30 * DAY, NOW));
        assertEquals(56 * 24 + 3, ModToolSanctions.probationHoursLeft(NOW + 56 * DAY + 3 * HOUR + 1500, NOW));
        assertEquals(1, ModToolSanctions.probationHoursLeft(NOW + HOUR, NOW));
    }

    @Test
    void aStartedHourIsNotCounted() {
        assertEquals(0, ModToolSanctions.probationHoursLeft(NOW + HOUR - 1, NOW));
        assertEquals(23, ModToolSanctions.probationHoursLeft(NOW + DAY - 1, NOW));
    }

    @Test
    void anEndedOrMissingProbationHasNoHoursLeft() {
        assertEquals(0, ModToolSanctions.probationHoursLeft(NOW, NOW));
        assertEquals(0, ModToolSanctions.probationHoursLeft(NOW - DAY, NOW));
        assertEquals(0, ModToolSanctions.probationHoursLeft(0, NOW));
    }

    @Test
    void aProbationFarInTheFutureDoesNotOverflow() {
        assertEquals((Integer.MAX_VALUE - 1) / HOUR, ModToolSanctions.probationHoursLeft(Integer.MAX_VALUE, 1));
    }

    @Test
    void theWindowIsSentTheHoursLeft() throws Exception {
        String source = Files.readString(COMPOSER).replace("\r\n", "\n");

        assertTrue(
                source.contains("ModToolSanctions.probationHoursLeft(item.probationTimestamp, now)"),
                "the hours left come from the probation's end:\n" + source);
        assertTrue(
                source.contains("this.response.appendInt(probationHoursLeft); // probation hours left"),
                "a fixed 0 in their place reads as one day left");
    }
}
