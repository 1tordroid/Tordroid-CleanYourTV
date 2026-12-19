package com.tordroid.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Keeps the detection strings ({@link HookSigns}) out of the APK as readable text, so they cannot be found by a
 * plain search of the file. Each string is stored XOR-scrambled and Base64-encoded, and decoded on first use.
 * This is scrambling, not secrecy: it raises the bar on locating the checks, nothing more.
 */
final class Hidden {

    private static final int KEY = 0x5C;

    private Hidden() { }

    static String s(String encoded) {
        byte[] b = Base64.getDecoder().decode(encoded);
        for (int i = 0; i < b.length; i++) b[i] ^= KEY;
        return new String(b, StandardCharsets.UTF_8);
    }

    static String[] all(String[] encoded) {
        String[] out = new String[encoded.length];
        for (int i = 0; i < encoded.length; i++) out[i] = s(encoded[i]);
        return out;
    }
}
