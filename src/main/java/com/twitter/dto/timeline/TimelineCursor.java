package com.twitter.dto.timeline;

import java.time.Instant;
import java.time.format.DateTimeParseException;

import com.twitter.exception.InvalidCursorException;

public record TimelineCursor(Instant createdAt, long id) {

    public static final TimelineCursor START =
            new TimelineCursor(Instant.parse("9999-12-31T00:00:00Z"), Long.MAX_VALUE);

    public String encode() {
        return createdAt + "_" + id;
    }

    public static TimelineCursor decode(String value) {
        if (value == null || value.isBlank()) {
            return START;
        }
        int split = value.lastIndexOf('_');
        if (split < 1) {
            throw new InvalidCursorException();
        }
        try {
            return new TimelineCursor(
                    Instant.parse(value.substring(0, split)),
                    Long.parseLong(value.substring(split + 1)));
        } catch (DateTimeParseException | NumberFormatException ex) {
            throw new InvalidCursorException();
        }
    }
}
