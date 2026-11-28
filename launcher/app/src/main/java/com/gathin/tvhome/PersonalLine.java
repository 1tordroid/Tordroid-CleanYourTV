package com.gathin.tvhome;

/**
 * Tordroid-CleanYourTV: the owner's own line on Home ("Love you always" and an emoji), kept as plain text.
 *
 * Pure string rules, so they run in the JVM tests: what is kept of a typed line, the emoji choices the editor
 * offers, and the text Home draws. Nothing here can throw on odd input (null, control characters, very long or
 * right-to-left text, emoji alone): the worst case is an empty line, and Home then draws nothing.
 */
final class PersonalLine {
    /** Longest line kept, in characters as people count them (code points), not UTF-16 units. */
    static final int MAX_CHARS = 40;
    /** Longest emoji kept; covers flags, skin tones and joined sequences such as a family. */
    static final int MAX_EMOJI_CHARS = 12;
    /** The editor's emoji grid; "" is "none". The heart first: it is drawn pink and needs no emoji font. */
    static final String[] EMOJIS = {"♥", "❤️", "💕", "😘", "🥰",
            "⭐", "🌙", "🌸", "🙏", ""};
    /** First-strong isolate and pop: a right-to-left line stays one block, with the emoji after it on the right. */
    static final String FSI = String.valueOf((char) 0x2068);
    static final String PDI = String.valueOf((char) 0x2069);
    /** Cream, as on the family theme's lines. */
    static final int COLOR = 0xFFEDE3CC;
    /** The heart's pink. */
    static final int HEART_COLOR = 0xFFF48FB1;

    private PersonalLine() {
    }

    /** The line as Home keeps it: one line, no control or bidi-override characters, single spaces, at most 40. */
    static String clean(String typed) {
        return clean(typed, MAX_CHARS);
    }

    /** The emoji as Home keeps it; "none" (any case) means no emoji. */
    static String cleanEmoji(String typed) {
        String e = clean(typed, MAX_EMOJI_CHARS);
        return "none".equalsIgnoreCase(e) ? "" : e;
    }

    private static String clean(String typed, int max) {
        if (typed == null) return "";
        StringBuilder out = new StringBuilder();
        boolean space = false;
        int kept = 0;
        for (int i = 0; i < typed.length() && kept < max; ) {
            int cp = typed.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp) || Character.isISOControl(cp)) {
                space = out.length() > 0;
                continue;
            }
            if (isBidiControl(cp)) continue;
            if (space) {
                if (kept + 1 >= max) break;
                out.append(' ');
                kept++;
                space = false;
            }
            out.appendCodePoint(cp);
            kept++;
        }
        // A cut in the middle of a joined emoji (a trailing zero-width joiner) would draw half of it.
        while (out.length() > 0 && out.charAt(out.length() - 1) == '‍') out.setLength(out.length() - 1);
        return out.toString();
    }

    /** Embedding, override and isolate controls: a typed one could reorder the rest of Home's header. */
    private static boolean isBidiControl(int cp) {
        return (cp >= 0x202A && cp <= 0x202E) || (cp >= 0x2066 && cp <= 0x2069) || cp == 0x200E || cp == 0x200F
                || cp == 0x061C;
    }

    /** True when the line has something to draw. */
    static boolean shows(boolean on, String line, String emoji) {
        return on && !(clean(line).isEmpty() && cleanEmoji(emoji).isEmpty());
    }

    /** The text Home draws: the isolated line, a space and the emoji; either part alone; or "". */
    static String compose(String line, String emoji) {
        String l = clean(line);
        String e = cleanEmoji(emoji);
        if (l.isEmpty()) return e;
        if (e.isEmpty()) return FSI + l + PDI;
        return FSI + l + PDI + " " + e;
    }

    /** Where the emoji starts in {@link #compose}'s text, or -1 when there is none. */
    static int emojiStart(String line, String emoji) {
        String e = cleanEmoji(emoji);
        if (e.isEmpty()) return -1;
        String text = compose(line, emoji);
        return text.length() - e.length();
    }

    /**
     * The text size, in sp, that fits {@code width} pixels when the text is {@code measuredAtBase} pixels wide at
     * {@code baseSp}: the base size, or smaller down to {@code minSp}; past that the view cuts the end with "…".
     */
    static float fitSp(float baseSp, float minSp, float measuredAtBase, float width) {
        if (measuredAtBase <= 0 || width <= 0 || measuredAtBase <= width) return baseSp;
        float sp = baseSp * width / measuredAtBase;
        return Math.max(minSp, Math.min(baseSp, sp));
    }

    /** The grid's first choice, the heart Home draws as a pink shape (HeartSpan) instead of a font glyph. */
    static boolean isHeart(String emoji) {
        return "♥".equals(emoji) || "♥️".equals(emoji);
    }

    /** True when a line of {@code height} pixels fits between the header's bottom and the app rows' top. */
    static boolean fits(int top, int height, int limit) {
        return height > 0 && top >= 0 && top + height <= limit;
    }
}
