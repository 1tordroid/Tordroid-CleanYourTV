package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PersonalLineTest {
    @Test
    public void nullAndBlankAreEmpty() {
        assertEquals("", PersonalLine.clean(null));
        assertEquals("", PersonalLine.clean("   \n\t "));
        assertEquals("", PersonalLine.cleanEmoji(null));
        assertEquals("", PersonalLine.compose(null, null));
        assertFalse(PersonalLine.shows(true, "  ", ""));
    }

    @Test
    public void offNeverShows() {
        assertFalse(PersonalLine.shows(false, "Love you always", "♥"));
        assertTrue(PersonalLine.shows(true, "Love you always", ""));
        assertTrue(PersonalLine.shows(true, "", "♥"));
    }

    @Test
    public void oneLineWithSingleSpaces() {
        assertEquals("Love you always", PersonalLine.clean("  Love\n you\u0000\t\talways  "));
    }

    @Test
    public void longLinesStopAtFortyCharacters() {
        String long50 = "abcdefghij".repeat(5);
        assertEquals(40, PersonalLine.clean(long50).length());
        // Forty emoji are forty characters, not eighty UTF-16 units, and none is cut in half.
        String hearts = "💕".repeat(50);
        String kept = PersonalLine.clean(hearts);
        assertEquals(40, kept.codePointCount(0, kept.length()));
        assertFalse(Character.isHighSurrogate(kept.charAt(kept.length() - 1)));
    }

    @Test
    public void bidiControlsAreDropped() {
        assertEquals("abc", PersonalLine.clean("a" + (char) 0x202E + "b" + (char) 0x2066 + "c" + (char) 0x200F));
    }

    @Test
    public void rightToLeftLineIsIsolatedWithTheEmojiAfterIt() {
        String hebrew = "אוהב";
        String text = PersonalLine.compose(hebrew, "♥");
        assertEquals(PersonalLine.FSI + hebrew + PersonalLine.PDI + " ♥", text);
        assertEquals(text.length() - 1, PersonalLine.emojiStart(hebrew, "♥"));
    }

    @Test
    public void emojiAloneAndNone() {
        assertEquals("🌙", PersonalLine.compose("", "🌙"));
        assertEquals(0, PersonalLine.emojiStart("", "🌙"));
        assertEquals("", PersonalLine.cleanEmoji("none"));
        assertEquals(-1, PersonalLine.emojiStart("Hi", "NONE"));
        assertEquals(PersonalLine.FSI + "Hi" + PersonalLine.PDI, PersonalLine.compose("Hi", ""));
    }

    @Test
    public void aCutJoinedEmojiLosesItsTrailingJoiner() {
        String family = "👨‍👩‍👧‍👦";
        String kept = PersonalLine.cleanEmoji(family + family);
        assertFalse(kept.endsWith("‍"));
    }

    @Test
    public void theGridEndsWithNone() {
        assertEquals("", PersonalLine.EMOJIS[PersonalLine.EMOJIS.length - 1]);
        assertEquals("♥", PersonalLine.EMOJIS[0]);
    }

    @Test
    public void fitShrinksButNotBelowTheMinimum() {
        assertEquals(36f, PersonalLine.fitSp(36f, 20f, 500f, 800f), 0.001f);
        assertEquals(18f, PersonalLine.fitSp(36f, 10f, 800f, 400f), 0.001f);
        assertEquals(20f, PersonalLine.fitSp(36f, 20f, 4000f, 400f), 0.001f);
        assertEquals(36f, PersonalLine.fitSp(36f, 20f, 0f, 400f), 0.001f);
    }

    @Test
    public void fitsOnlyBetweenHeaderAndRows() {
        assertTrue(PersonalLine.fits(100, 50, 200));
        assertFalse(PersonalLine.fits(180, 50, 200));
        assertFalse(PersonalLine.fits(100, 0, 200));
    }
}
