package com.twitter.dto.timeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.twitter.exception.InvalidCursorException;

class TimelineCursorTest {

    @Test
    void aCursorSurvivesAnEncodeDecodeRoundTrip() {
        TimelineCursor cursor = new TimelineCursor(Instant.parse("2026-12-03T09:17:47.365123Z"), 42L);

        assertEquals(cursor, TimelineCursor.decode(cursor.encode()));
    }

    @Test
    void aMissingOrBlankCursorMeansTheFirstPage() {
        assertEquals(TimelineCursor.START, TimelineCursor.decode(null));
        assertEquals(TimelineCursor.START, TimelineCursor.decode(""));
        assertEquals(TimelineCursor.START, TimelineCursor.decode("   "));
    }

    @Test
    void garbageIsRejected() {
        assertThrows(InvalidCursorException.class, () -> TimelineCursor.decode("garbage"));
        assertThrows(InvalidCursorException.class, () -> TimelineCursor.decode("_42"));
        assertThrows(InvalidCursorException.class, () -> TimelineCursor.decode("not-a-time_42"));
        assertThrows(InvalidCursorException.class, () -> TimelineCursor.decode("2026-12-03T09:17:47Z_abc"));
    }
}
