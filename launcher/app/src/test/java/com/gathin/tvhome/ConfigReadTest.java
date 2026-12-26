package com.gathin.tvhome;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** A theme file nested deeper than any real theme is refused before Android's recursive JSON parser sees it. */
public class ConfigReadTest {
    @Test public void aRealThemeIsNotTooDeep() {
        assertFalse(Config.tooDeep("{\"dock\":[\"a\",\"b\"],\"live_art\":{\"x.jpg\":{\"sun\":[1,2,3,4]}}}"));
    }

    @Test public void manySiblingsAreNotDepth() {
        StringBuilder flat = new StringBuilder("[");
        for (int i = 0; i < 1000; i++) flat.append("{},");
        assertFalse(Config.tooDeep(flat.append("{}]").toString()));
    }

    @Test public void aFileOfOpenBracketsIsTooDeep() {
        StringBuilder deep = new StringBuilder();
        for (int i = 0; i < 60_000; i++) deep.append('[');
        assertTrue(Config.tooDeep(deep.toString()));
    }
}
