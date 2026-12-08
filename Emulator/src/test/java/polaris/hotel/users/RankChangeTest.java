package polaris.hotel.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class RankChangeTest {
    @Test
    void theAlertNamesTheNewRankWithoutPercentSigns() {
        assertEquals(
                "Your rank has been updated. Your rank is now VIP",
                UserManager.rankChangedText("Your rank has been updated. Your rank is now %id%", "VIP"));
    }

    @Test
    void theAlertLeavesOtherLettersAlone() {
        // "id" inside a word is not the placeholder
        assertEquals(
                "Din rang er ændret i tide. Du er nu VIP.",
                UserManager.rankChangedText("Din rang er ændret i tide. Du er nu %id%.", "VIP"));
    }

    @Test
    void anOfflineUserLosesTheOldRanksBadgeAndGetsTheNewOne() {
        UserManager.RankBadges change = UserManager.rankBadges("VIP", "");

        assertEquals(List.of("VIP"), change.remove());
        assertEquals(List.of(), change.add());

        change = UserManager.rankBadges("", "VIP");
        assertEquals(List.of(), change.remove());
        assertEquals(List.of("VIP"), change.add());

        change = UserManager.rankBadges("VIP", "ADM");
        assertEquals(List.of("VIP"), change.remove());
        assertEquals(List.of("ADM"), change.add());
    }

    @Test
    void theSameBadgeOnBothRanksIsKept() {
        UserManager.RankBadges change = UserManager.rankBadges("STAFF", "staff");

        assertEquals(List.of(), change.remove());
        assertEquals(List.of("staff"), change.add());
    }

    @Test
    void setRankChangesTheBadgesOfAnOfflineUser() throws Exception {
        String manager = Files.readString(Path.of("src/main/java/polaris/hotel/users/UserManager.java"));
        int setRank = manager.indexOf(
                "public void setRank(int userId, int rankId, int actorId, String actorName, String via)");
        int offline = manager.indexOf("storeOfflineRankBadges(userId,", setRank);

        assertTrue(setRank > -1 && offline > setRank);
    }
}
