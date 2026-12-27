package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ThemeStoreTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    /** Remote buttons, Live TV, the dock's order and what a tile opens belong to the TV, not to a look. */
    @Test public void aThemeNeverTouchesWhatOtherAppsRelyOn() {
        for (String key : new String[] {"dock_apps", "fill_dock", "hidden_apps", "top_bar_apps", "library_apps",
                "launch_actions", "app_labels", "app_banners", "live_tv_package", "live_tv_action", "live_tv_input_id",
                "boot_to_live_tv", "app_keys", "input_keycodes", "settings_keycodes", "stock_home_redirect",
                "home_key_filter", "input_action", "input_sources", "source_panel_service", "vpn_app", "locale",
                "personal_line", "personal_line_text", "personal_line_emoji", "greeting_name", "module_cards"}) {
            assertFalse(key, ThemeStore.isLook(key));
        }
    }

    /** A bundled theme sets nothing but its look, and says every part of it that another theme could leave behind. */
    @Test public void bundledThemesOnlySetTheirLook() throws Exception {
        File assets = new File("src/tordroid/assets/themes");
        int seen = 0;
        for (String id : ThemeStore.BUNDLED) {
            if (id.equals(ThemeStore.FAMILY)) continue;
            String json = new String(Files.readAllBytes(new File(assets, id + "/config.json").toPath()), StandardCharsets.UTF_8);
            assertTrue(id, json.contains("\"theme_id\": \"" + id + "\""));
            Matcher keys = Pattern.compile("(?m)^  \"([a-z_]+)\":").matcher(json);
            while (keys.find()) {
                assertTrue(id + ": " + keys.group(1), ThemeStore.isLook(keys.group(1)) || keys.group(1).equals("tile_menu"));
                seen++;
            }
        }
        assertTrue(seen > 30);
    }

    /** The heartbeat is always lighter than the app's colour it lies on. */
    @Test public void theLineStandsOutFromItsGlow() {
        for (int channel : new int[] {0, 40, 150, 229}) assertTrue(PulseLine.light(channel) - channel >= (255 - channel) / 2);
        assertEquals(255, PulseLine.light(0xFF));
    }

    @Test public void theOwnersPicturesSurviveBeingPutAway() throws Exception {
        File theme = tmp.newFolder("theme"), kept = new File(tmp.getRoot(), "kept");
        File walls = new File(theme, "wallpapers");
        assertTrue(walls.mkdirs());
        byte[] picture = {1, 2, 3}, single = {4, 5};
        Files.write(new File(walls, "a.jpg").toPath(), picture);
        Files.write(new File(theme, "wallpaper.jpg").toPath(), single);
        ThemeStore.copyPictures(theme, kept);
        ThemeStore.clearPictures(theme);
        assertEquals(0, walls.list().length);
        assertFalse(new File(theme, "wallpaper.jpg").exists());
        ThemeStore.copyPictures(kept, theme);
        assertArrayEquals(picture, Files.readAllBytes(new File(walls, "a.jpg").toPath()));
        assertArrayEquals(single, Files.readAllBytes(new File(theme, "wallpaper.jpg").toPath()));
    }
}
