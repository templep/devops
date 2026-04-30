package fr.istic.tlc.services;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    private final Utils utils = Utils.getInstance();

    // --- generateSlug ---

    @Test
    void getInstance_shouldReturnSameInstance() {
        assertSame(Utils.getInstance(), Utils.getInstance());
    }

    @Test
    void generateSlug_shouldReturnCorrectLength() {
        String slug = utils.generateSlug(24);
        assertEquals(24, slug.length());
    }

    @Test
    void generateSlug_differentLength_shouldRespectLength() {
        assertEquals(12, utils.generateSlug(12).length());
        assertEquals(0,  utils.generateSlug(0).length());
    }

    @Test
    void generateSlug_shouldOnlyContainAllowedChars() {
        String allowed = "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNOPQRSTUVWXYZ234567890";
        String slug = utils.generateSlug(100);
        for (char ch : slug.toCharArray()) {
            assertTrue(allowed.indexOf(ch) >= 0, "Unexpected char: " + ch);
        }
    }

    @Test
    void generateSlug_twoCalls_shouldNotBeEqual() {
        // Probabilistically very unlikely to be equal for length 24
        assertNotEquals(utils.generateSlug(24), utils.generateSlug(24));
    }

    // --- intersect ---

    @Test
    void intersect_overlapping_shouldReturnTrue() {
        Date s1 = new Date(0);
        Date e1 = new Date(100);
        Date s2 = new Date(50);
        Date e2 = new Date(150);
        assertTrue(utils.intersect(s1, e1, s2, e2));
    }

    @Test
    void intersect_nonOverlapping_shouldReturnFalse() {
        Date s1 = new Date(0);
        Date e1 = new Date(50);
        Date s2 = new Date(100);
        Date e2 = new Date(200);
        assertFalse(utils.intersect(s1, e1, s2, e2));
    }

    @Test
    void intersect_adjacent_shouldReturnFalse() {
        // e1 == s2 → not strictly overlapping (after/before are strict)
        Date s1 = new Date(0);
        Date e1 = new Date(100);
        Date s2 = new Date(100);
        Date e2 = new Date(200);
        assertFalse(utils.intersect(s1, e1, s2, e2));
    }

    @Test
    void intersect_contained_shouldReturnTrue() {
        Date s1 = new Date(0);
        Date e1 = new Date(200);
        Date s2 = new Date(50);
        Date e2 = new Date(100);
        assertTrue(utils.intersect(s1, e1, s2, e2));
    }

    @Test
    void intersect_nullStart1_shouldReturnFalse() {
        assertFalse(utils.intersect(null, new Date(100), new Date(0), new Date(200)));
    }

    @Test
    void intersect_nullEnd1_shouldReturnFalse() {
        assertFalse(utils.intersect(new Date(0), null, new Date(0), new Date(200)));
    }

    @Test
    void intersect_nullStart2_shouldReturnFalse() {
        assertFalse(utils.intersect(new Date(0), new Date(100), null, new Date(200)));
    }

    @Test
    void intersect_nullEnd2_shouldReturnFalse() {
        assertFalse(utils.intersect(new Date(0), new Date(100), new Date(0), null));
    }

    @Test
    void intersect_reverseOverlap_shouldReturnTrue() {
        Date s1 = new Date(50);
        Date e1 = new Date(150);
        Date s2 = new Date(0);
        Date e2 = new Date(100);
        assertTrue(utils.intersect(s1, e1, s2, e2));
    }
}
