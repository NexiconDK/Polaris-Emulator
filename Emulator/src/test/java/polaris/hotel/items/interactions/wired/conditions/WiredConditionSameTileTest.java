package polaris.hotel.items.interactions.wired.conditions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import polaris.hotel.users.UserItem;

/**
 * The "selected furni share the same location" box (wf_cnd_select_furni_state) reuses the height
 * condition's dialog but compares tiles: all on one tile, or any two on the same tile.
 */
class WiredConditionSameTileTest {

    private static UserItem at(int x, int y) {
        UserItem item = mock(UserItem.class);
        when(item.getX()).thenReturn((short) x);
        when(item.getY()).thenReturn((short) y);
        return item;
    }

    @Test
    @DisplayName("all: every target has to stand on the same tile")
    void allWantsOneTile() {
        assertTrue(WiredConditionSameHeight.allShareTile(Arrays.asList(at(3, 4), at(3, 4), at(3, 4))));
        assertFalse(WiredConditionSameHeight.allShareTile(Arrays.asList(at(3, 4), at(3, 4), at(4, 3))));
    }

    @Test
    @DisplayName("any: two targets on one tile is enough")
    void anyWantsOnePair() {
        assertTrue(WiredConditionSameHeight.anyPairShareTile(Arrays.asList(at(1, 1), at(5, 2), at(5, 2))));
        assertFalse(WiredConditionSameHeight.anyPairShareTile(Arrays.asList(at(1, 1), at(1, 2), at(2, 1))));
    }

    @Test
    @DisplayName("a lone target satisfies all and never any; a null target is skipped")
    void edges() {
        assertTrue(WiredConditionSameHeight.allShareTile(Collections.singletonList(at(1, 1))));
        assertFalse(WiredConditionSameHeight.anyPairShareTile(Collections.singletonList(at(1, 1))));
        assertTrue(WiredConditionSameHeight.allShareTile(Arrays.asList(null, at(2, 2), at(2, 2))));
        assertTrue(WiredConditionSameHeight.anyPairShareTile(Arrays.asList(null, at(2, 2), at(2, 2))));
    }
}
