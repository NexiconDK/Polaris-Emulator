package polaris.messages.incoming.hotelview;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

/**
 * The slot types are a {@code Set.of}: one name listed twice stops the class from initialising, and the
 * save packet then drops the client instead of saving the slot.
 */
class HotelViewLandingSaveEventTest {

    @Test
    void theHandlerClassInitialises() {
        assertDoesNotThrow(() -> Class.forName(
                HotelViewLandingSaveEvent.class.getName(), true, HotelViewLandingSaveEventTest.class.getClassLoader()));
    }
}
