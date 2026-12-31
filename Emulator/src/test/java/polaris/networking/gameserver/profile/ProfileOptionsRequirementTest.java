package polaris.networking.gameserver.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.gson.JsonObject;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import polaris.hotel.users.User;
import polaris.hotel.users.infostand.InfostandBackgroundManager;
import polaris.hotel.users.infostand.InfostandBackgroundManager.Category;
import polaris.hotel.users.infostand.InfostandBackgroundManager.Entry;

/** The customiser options name what each pick asks of anyone, so VIP picks can be marked for VIP players too. */
class ProfileOptionsRequirementTest {

    private static Entry rank(int minRank) {
        return new Entry(minRank, false, false);
    }

    private static String requirementOf(int minRank, boolean hc, boolean ambassador) {
        return ProfileImageHttpHandler.requirement(new Entry(minRank, hc, ambassador));
    }

    @Test
    @DisplayName("a VIP pick is named for a player who may use it")
    void requirementsForEveryone() {
        InfostandBackgroundManager manager = mock(InfostandBackgroundManager.class);
        Map<Integer, Entry> banners = Map.of(5, rank(2), 6, rank(1), 7, new Entry(0, true, false));
        when(manager.isEnforced()).thenReturn(true);
        when(manager.entries(any())).thenReturn(Map.of());
        when(manager.entries(Category.BANNER)).thenReturn(banners);
        when(manager.denialReason(any(), any(), anyInt())).thenReturn(null);

        JsonObject body = ProfileImageHttpHandler.options(manager, mock(User.class));
        JsonObject required = body.getAsJsonObject("requirements").getAsJsonObject(Category.BANNER.dbValue);
        JsonObject listed = body.getAsJsonObject("categories").getAsJsonObject(Category.BANNER.dbValue);

        assertEquals("rank", required.get("5").getAsString());
        assertEquals("hc", required.get("7").getAsString());
        assertFalse(required.has("6"), "rank 1 is every player's rank");
        assertEquals("", listed.get("5").getAsString());
    }

    @Test
    @DisplayName("what an id asks: hc, ambassador, a rank above 1, or nothing")
    void requirement() {
        assertEquals("hc", requirementOf(0, true, false));
        assertEquals("ambassador", requirementOf(0, false, true));
        assertEquals("rank", requirementOf(3, false, false));
        assertNull(requirementOf(1, false, false));
        assertNull(ProfileImageHttpHandler.requirement(null));
    }

    @Test
    @DisplayName("an open table sends empty requirements")
    void notEnforced() {
        JsonObject body = ProfileImageHttpHandler.options(null, null);

        assertEquals(0, body.getAsJsonObject("requirements").size());
    }
}
