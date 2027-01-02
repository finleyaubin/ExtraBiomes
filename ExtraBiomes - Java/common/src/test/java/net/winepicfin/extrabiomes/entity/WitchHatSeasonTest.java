package net.winepicfin.extrabiomes.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WitchHatSeasonTest {
    @Test
    void mobsWearHatsAroundHalloween() {
        assertFalse(WitchHatSeason.wearsWitchHat("Puckoo", LocalDate.of(2027, 10, 23)));
        assertTrue(WitchHatSeason.wearsWitchHat("Puckoo", LocalDate.of(2027, 10, 24)));
        assertTrue(WitchHatSeason.wearsWitchHat("Puckoo", LocalDate.of(2027, 11, 2)));
        assertFalse(WitchHatSeason.wearsWitchHat("Puckoo", LocalDate.of(2027, 11, 3)));
    }

    @Test
    void maclean593WearsTheHatAllYear() {
        assertTrue(WitchHatSeason.wearsWitchHat("maclean593", LocalDate.of(2027, 6, 1)));
        assertFalse(WitchHatSeason.wearsWitchHat("Maclean593", LocalDate.of(2027, 6, 1)));
    }
}
