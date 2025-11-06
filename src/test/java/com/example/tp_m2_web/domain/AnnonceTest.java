package com.example.tp_m2_web.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class AnnonceTest {
    @Nested
    class Creation {
        @Test
        void cannotCreateWithoutName() {
            assertThrows(IllegalArgumentException.class,() -> new Annonce(null, null));
            assertThrows(IllegalArgumentException.class,() -> new Annonce("Lampe", null));
            assertThrows(IllegalArgumentException.class,() -> new Annonce("    ", "Lampe de chevet"));
        }
    }

}
