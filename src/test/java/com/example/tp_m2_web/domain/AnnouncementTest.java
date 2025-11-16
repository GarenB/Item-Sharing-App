package com.example.tp_m2_web.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class AnnouncementTest {
    @Nested
    class Creation {
        @Test
        void cannotCreateWithoutName() {
            UUID id = UUID.randomUUID();
            assertThrows(IllegalArgumentException.class,() -> new Announcement(id, null, null));
            assertThrows(IllegalArgumentException.class,() -> new Announcement(id, "Lampe", null));
            assertThrows(IllegalArgumentException.class,() -> new Announcement(id, "    ", "Lampe de chevet"));
        }
    }

}
