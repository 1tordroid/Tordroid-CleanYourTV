package com.gathin.tvhome;

import android.content.Context;
import android.content.res.AssetManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Tordroid-CleanYourTV: the themes that come with the app, chosen on the TV (ThemesActivity). A choice is written to
 * the folder tools/theme.sh pushes to, so the rest of the app reads it like any pushed theme. Only the look changes:
 * every other key of the theme in use (dock order, Live TV, remote buttons, launch actions) is carried over.
 */
final class ThemeStore {
    static final String FAMILY = "family";
    /** The theme somebody pushed from a computer, kept so that it can be chosen again. */
    static final String MINE = "mine";
    static final String[] BUNDLED = {FAMILY, "pulse", "ridgelines", "stockholm", "tidal"};
    private static final String ID = "theme_id";
    private static final String WALLS = "wallpapers";

    /** The keys that make up a look. A chosen theme decides all of them; it never touches another key. */
    private static final Set<String> LOOK = new HashSet<>(Arrays.asList(ID, "background_color", "columns",
            "rows_below_dock", "dock_row", "dock_title", "dock_glass", "dock_band", "dock_band_all", "dock_opacity",
            "dock_even_padding", "single_row", "glass_style", "glow_style", "glow_snap", "ambient_glow", "app_glow",
            "focus_overshoot", "fade_rows", "sky_intensity", "wallpaper", "wallpaper_rotation_minutes",
            "wallpaper_order", "wallpaper_moods", "wallpaper_dim", "wallpaper_captions", "wallpaper_true_color",
            "cinematic_home", "cinematic_dots", "cinematic_white_focus", "cinematic_scrim", "cinematic_art",
            "pulse_line", "live_art", "clock_wallpaper", "clock_wallpaper_dim", "clock_glow", "icon_only_buttons",
            "icon_only_inputs", "header_white", "show_greeting", "uniform_tiles", "always_show_names", "festival",
            "seasonal_skin", "festival_until", "greeting", "accent_color"));

    private ThemeStore() {
    }

    /** Whether a chosen theme decides this key; every other one stays as it is on the TV. */
    static boolean isLook(String key) {
        return LOOK.contains(key);
    }

    /** The look of {@code theme} with everything else of {@code current} (null: no theme so far). */
    static JSONObject merge(JSONObject current, JSONObject theme) throws JSONException {
        JSONObject out = new JSONObject();
        if (current != null) {
            for (Iterator<String> it = current.keys(); it.hasNext(); ) {
                String key = it.next();
                if (!LOOK.contains(key)) out.put(key, current.get(key));
            }
        }
        for (Iterator<String> it = theme.keys(); it.hasNext(); ) {
            String key = it.next();
            if (LOOK.contains(key) || !out.has(key)) out.put(key, theme.get(key));
        }
        return out;
    }

    /** Plain builds carry no themes. */
    static boolean available(Context ctx) {
        return asset(ctx.getAssets(), base(BUNDLED[1]) + Config.FILE_NAME) != null;
    }

    /** The theme in use: a bundled id, or MINE for one that did not come from this list. */
    static String current(Context ctx) {
        File dir = Config.dir(ctx);
        JSONObject json = parse(dir == null ? null : file(new File(dir, Config.FILE_NAME)));
        String id = json == null ? "" : json.optString(ID);
        if (Arrays.asList(BUNDLED).contains(id)) return id;
        return isFamily(ctx.getAssets(), dir, json) ? FAMILY : MINE;
    }

    /** The family theme as DefaultTheme put it there: the same settings and the same pictures. */
    private static boolean isFamily(AssetManager assets, File dir, JSONObject json) {
        JSONObject ours = parse(asset(assets, base(FAMILY) + Config.FILE_NAME));
        if (dir == null || json == null || ours == null || !json.toString().equals(ours.toString())) return false;
        for (String name : pictures(assets, FAMILY)) {
            byte[] picture = asset(assets, base(FAMILY) + WALLS + "/" + name);
            if (picture == null || new File(dir, WALLS + "/" + name).length() != picture.length) return false;
        }
        return true;
    }

    /** What the Themes page offers, the owner's own theme last. */
    static List<String> choices(Context ctx) {
        List<String> ids = new ArrayList<>(Arrays.asList(BUNDLED));
        if (MINE.equals(current(ctx)) || new File(mine(ctx), Config.FILE_NAME).isFile()) ids.add(MINE);
        return ids;
    }

    /** The picture a theme shows at this time of day, or null when it has none. */
    static InputStream picture(Context ctx, String id, String mood) throws IOException {
        if (!MINE.equals(id)) {
            List<String> names = pictures(ctx.getAssets(), id);
            if (names.isEmpty()) return null;
            String wanted = mood + ".jpg";
            return ctx.getAssets().open(base(id) + WALLS + "/" + (names.contains(wanted) ? wanted : names.get(0)));
        }
        File dir = MINE.equals(current(ctx)) ? Config.dir(ctx) : mine(ctx);
        List<File> images = WallpaperRotation.images(new File(dir, WALLS));
        File single = new File(dir, Config.WALLPAPER_NAME);
        if (single.isFile()) images = java.util.Collections.singletonList(single);
        for (File image : images) if (image.getName().equals(mood + ".jpg")) return new FileInputStream(image);
        return images.isEmpty() ? null : new FileInputStream(images.get(0));
    }

    /** The still birds of this time of day's picture, as Home draws them (LiveArt), or null. Slow: off the main thread. */
    static LiveArt.Scene birds(Context ctx, String id, String mood, int width, int height) {
        boolean mineInUse = MINE.equals(id) && MINE.equals(current(ctx));
        File config = new File(mineInUse ? Config.dir(ctx) : mine(ctx), Config.FILE_NAME);
        JSONObject json = parse(MINE.equals(id) ? file(config) : asset(ctx.getAssets(), base(id) + Config.FILE_NAME));
        JSONObject art = json == null ? null : json.optJSONObject("live_art");
        if (art == null || !art.has(mood + ".jpg")) return null;
        File copy = new File(ctx.getCacheDir(), "theme_preview/" + mood + ".jpg");
        try {
            InputStream picture = picture(ctx, id, mood);
            if (picture == null) return null;
            write(picture, copy);
            return LiveArt.prepare(copy, art.toString(), width, height);
        } catch (IOException e) {
            return null;
        } finally {
            copy.delete();
        }
    }

    /**
     * Puts a theme in place. Slow: off the main thread. The owner's own theme is kept first; if that fails, nothing
     * is changed. config.json comes last and in one step, so Home never reads half a theme's settings.
     */
    static void apply(Context ctx, String id) throws IOException {
        File dir = Config.dir(ctx);
        if (dir == null || !(dir.isDirectory() || dir.mkdirs())) throw new IOException("no theme folder");
        String now = current(ctx);
        if (id.equals(now)) return;
        File config = new File(dir, Config.FILE_NAME), mine = mine(ctx);
        byte[] before = file(config);
        if (MINE.equals(now) && before != null) {
            clear(mine);
            copyPictures(dir, mine);
            write(new ByteArrayInputStream(before), new File(mine, Config.FILE_NAME));
        }
        byte[] text;
        try {
            if (MINE.equals(id)) {
                text = file(new File(mine, Config.FILE_NAME));
                if (text == null) throw new IOException("no theme kept");
            } else {
                JSONObject theme = parse(asset(ctx.getAssets(), base(id) + Config.FILE_NAME));
                if (theme == null) throw new IOException("no theme " + id);
                text = merge(parse(before), theme.put(ID, id)).toString(2).getBytes(StandardCharsets.UTF_8);
            }
        } catch (JSONException e) {
            throw new IOException(e);
        }
        clearPictures(dir);
        if (MINE.equals(id)) copyPictures(mine, dir);
        else for (String name : pictures(ctx.getAssets(), id)) {
            write(ctx.getAssets().open(base(id) + WALLS + "/" + name), new File(dir, WALLS + "/" + name));
        }
        write(new ByteArrayInputStream(text), config);
    }

    private static File mine(Context ctx) {
        return new File(ctx.getFilesDir(), "my_theme");
    }

    private static String base(String id) {
        return FAMILY.equals(id) ? "default_theme/" : "themes/" + id + "/";
    }

    private static List<String> pictures(AssetManager assets, String id) {
        try {
            String[] names = assets.list(base(id) + WALLS);
            return names == null ? new ArrayList<>() : Arrays.asList(names);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private static void clear(File dir) {
        new File(dir, Config.FILE_NAME).delete();
        clearPictures(dir);
    }

    static void clearPictures(File dir) {
        new File(dir, Config.WALLPAPER_NAME).delete();
        File[] all = new File(dir, WALLS).listFiles();
        if (all != null) for (File f : all) f.delete();
    }

    /** wallpaper.jpg and everything in wallpapers/, captions included. */
    static void copyPictures(File from, File to) throws IOException {
        File single = new File(from, Config.WALLPAPER_NAME);
        if (single.isFile()) write(new FileInputStream(single), new File(to, Config.WALLPAPER_NAME));
        File[] all = new File(from, WALLS).listFiles();
        if (all == null) return;
        for (File f : all) if (f.isFile()) write(new FileInputStream(f), new File(to, WALLS + "/" + f.getName()));
    }

    private static void write(InputStream source, File to) throws IOException {
        File folder = to.getParentFile(), part = new File(to.getPath() + ".part");
        try (InputStream in = source) {
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no " + folder);
            try (OutputStream out = new FileOutputStream(part)) {
                pour(in, out);
            }
        }
        // rename() replaces the old file on Android; the unit tests also run on Windows, where it does not.
        if (part.renameTo(to) || to.delete() && part.renameTo(to)) return;
        part.delete();
        throw new IOException("could not write " + to);
    }

    private static void pour(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[16 * 1024];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
    }

    private static byte[] all(InputStream source) throws IOException {
        try (InputStream in = source) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pour(in, out);
            return out.toByteArray();
        }
    }

    private static byte[] asset(AssetManager assets, String name) {
        try {
            return all(assets.open(name));
        } catch (IOException missing) {
            return null;
        }
    }

    private static byte[] file(File file) {
        try {
            return file.isFile() ? all(new FileInputStream(file)) : null;
        } catch (IOException unreadable) {
            return null;
        }
    }

    private static JSONObject parse(byte[] text) {
        if (text == null) return null;
        String json = new String(text, StandardCharsets.UTF_8);
        if (json.startsWith("\uFEFF")) json = json.substring(1);
        try {
            return Config.tooDeep(json) ? null : new JSONObject(json);
        } catch (JSONException e) {
            return null;
        }
    }
}
