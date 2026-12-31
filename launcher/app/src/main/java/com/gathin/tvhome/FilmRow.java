package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.tv.TvContract;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tordroid-CleanYourTV: what the TV's apps say was being watched (Android's Watch Next list), Droid Stream's titles
 * first. Off until switched on in Launcher settings, and read only while its page (FilmRowActivity) is open.
 */
public final class FilmRow {
    static final String PERMISSION = "android.permission.READ_TV_LISTINGS";
    static final String KEY = "film_row";
    private static final String PREFS = "film_row", GONE = "gone";
    static final String FIRST = "com.tordroid.droidstream";
    static final int MOST = 12;

    /** Fetches a poster from the web. Only the Auto edition sets one: the normal edition has no internet permission. */
    public interface Net {
        byte[] get(String httpsUrl, int maxBytes) throws IOException;
    }

    public static volatile Net net;

    static final class Film {
        final String pkg, title, part, poster, intent, id;
        final long seen;
        /** 0 to 100, or -1 when the app does not say. */
        final int progress;

        Film(String pkg, String title, String part, String poster, String intent, String id, long seen, int progress) {
            this.pkg = pkg;
            this.title = title;
            this.part = part;
            this.poster = poster;
            this.intent = intent;
            this.id = id;
            this.seen = seen;
            this.progress = progress;
        }

        String key() {
            return pkg + "|" + (id == null || id.isEmpty() ? title : id);
        }
    }

    private FilmRow() {
    }

    static boolean on(Context ctx) {
        if (!ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)) return false;
        if (allowed(ctx)) return true;
        PosterCache.clear(PosterCache.dir(ctx));   // the permission was taken back in Android's settings
        return false;
    }

    static void set(Context ctx, boolean on) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, on).apply();
        if (!on) PosterCache.clear(PosterCache.dir(ctx));
    }

    static boolean allowed(Context ctx) {
        return ctx.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    /** Slow: off the main thread. Empty when nothing is shared or the TV has no such list. */
    static List<Film> read(Context ctx) {
        List<Film> films = new ArrayList<>();
        String[] columns = {"package_name", "title", "season_display_number", "episode_display_number", "poster_art_uri",
                "thumbnail_uri", "intent_uri", "internal_provider_id", "last_engagement_time_utc_millis",
                "last_playback_position_millis", "duration_millis", "browsable"};
        try (Cursor c = ctx.getContentResolver().query(TvContract.WatchNextPrograms.CONTENT_URI, columns, null, null, null)) {
            while (c != null && c.moveToNext()) {
                String pkg = c.getString(0), title = c.getString(1), intent = c.getString(6);
                if (c.getInt(11) == 0 || pkg == null || title == null || title.trim().isEmpty() || intent == null) continue;
                films.add(new Film(pkg, title.trim(), part(c.getString(2), c.getString(3)),
                        c.getString(4) != null ? c.getString(4) : c.getString(5), intent, c.getString(7), c.getLong(8),
                        progress(c.getLong(9), c.getLong(10))));
            }
        } catch (RuntimeException noList) {
            return films;
        }
        Set<String> gone = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(GONE, new HashSet<>());
        return arrange(films, gone);
    }

    /** Droid Stream's first, then the others, each the latest first; no title twice, none the owner took out. */
    static List<Film> arrange(List<Film> films, Set<String> gone) {
        List<Film> sorted = new ArrayList<>(films);
        sorted.sort((a, b) -> {
            boolean oursA = ours(a.pkg), oursB = ours(b.pkg);
            return oursA != oursB ? (oursA ? -1 : 1) : Long.compare(b.seen, a.seen);
        });
        List<Film> out = new ArrayList<>();
        Set<String> had = new HashSet<>();
        for (Film f : sorted) if (out.size() < MOST && !gone.contains(f.key()) && had.add(f.key())) out.add(f);
        return out;
    }

    static boolean ours(String pkg) {
        return pkg.equals(FIRST) || pkg.startsWith(FIRST + ".");
    }

    static String part(String season, String episode) {
        String s = season == null || season.isEmpty() ? "" : "S" + season, e = episode == null || episode.isEmpty() ? "" : "E" + episode;
        return (s + " " + e).trim();
    }

    static int progress(long position, long duration) {
        return duration <= 0 || position < 0 ? -1 : (int) Math.min(100, position * 100 / duration);
    }

    static void takeOut(Context ctx, Film film) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> gone = new HashSet<>(prefs.getStringSet(GONE, new HashSet<>()));
        if (gone.size() > 200) gone.clear();
        gone.add(film.key());
        //noinspection ResultOfMethodCallIgnored
        if (film.poster != null) PosterCache.file(PosterCache.dir(ctx), film.poster).delete();
        prefs.edit().putStringSet(GONE, gone).apply();
    }

    /**
     * The title's own intent, held to the app that shared it: it may start only that app, with no selector and no
     * access to files lent along. Null when it leads anywhere else.
     */
    static Intent open(Context ctx, Film film) {
        try {
            Intent intent = Intent.parseUri(film.intent, Intent.URI_INTENT_SCHEME);
            intent.setSelector(null);
            intent.setClipData(null);
            if (intent.getComponent() != null && !film.pkg.equals(intent.getComponent().getPackageName())) return null;
            intent.setPackage(film.pkg);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return ctx.getPackageManager().resolveActivity(intent, 0) == null ? null : intent;
        } catch (Exception e) {   // not an intent, or not one for its app
            return null;
        }
    }
}
