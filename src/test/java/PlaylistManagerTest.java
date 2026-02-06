import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PlaylistManagerTest {

    // ============================================================
    // Reflection helpers (modeled after QuestRewardsTest)
    // ============================================================

    private static Class<?> requireClass(String simpleName) {
        try {
            return Class.forName(simpleName); // default package
        } catch (ClassNotFoundException e) {
            fail("Missing class: " + simpleName + ". Create " + simpleName + ".java in src/main/java (default package).");
            return null; // unreachable
        }
    }

    private static Field requireField(Class<?> clazz, String fieldName, Class<?> fieldType) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            assertEquals(fieldType, f.getType(),
                    clazz.getSimpleName() + " field '" + fieldName + "' must be type " + fieldType.getSimpleName() + ".");
            assertTrue(Modifier.isPrivate(f.getModifiers()),
                    clazz.getSimpleName() + " field '" + fieldName + "' should be private.");
            return f;
        } catch (NoSuchFieldException e) {
            fail(clazz.getSimpleName() + " is missing field: private " + fieldType.getSimpleName() + " " + fieldName + ";");
            return null; // unreachable
        }
    }

    private static Constructor<?> requireConstructor(Class<?> clazz, Class<?>... paramTypes) {
        try {
            Constructor<?> c = clazz.getDeclaredConstructor(paramTypes);
            assertTrue(Modifier.isPublic(c.getModifiers()),
                    clazz.getSimpleName() + " constructor must be public.");
            return c;
        } catch (NoSuchMethodException e) {
            fail(clazz.getSimpleName() + " is missing constructor: public " + clazz.getSimpleName()
                    + "(" + paramList(paramTypes) + ")");
            return null; // unreachable
        }
    }

    private static Method requireMethod(Class<?> clazz, String name, Class<?> returnType, Class<?>... paramTypes) {
        try {
            Method m = clazz.getDeclaredMethod(name, paramTypes);
            assertTrue(Modifier.isPublic(m.getModifiers()),
                    clazz.getSimpleName() + " method must be public: " + signature(name, returnType, paramTypes));
            assertEquals(returnType, m.getReturnType(),
                    clazz.getSimpleName() + " method has wrong return type: " + signature(name, returnType, paramTypes));
            return m;
        } catch (NoSuchMethodException e) {
            fail(clazz.getSimpleName() + " is missing method: " + signature(name, returnType, paramTypes));
            return null; // unreachable
        }
    }

    private static String signature(String name, Class<?> returnType, Class<?>... params) {
        return "public " + returnType.getSimpleName() + " " + name + "(" + paramList(params) + ")";
    }

    private static String paramList(Class<?>... params) {
        if (params == null || params.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < params.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(params[i].getSimpleName());
        }
        return sb.toString();
    }

    private static Object newInstance(Constructor<?> ctor, Object... args) {
        try {
            return ctor.newInstance(args);
        } catch (Exception e) {
            fail("Constructor threw an exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            return null;
        }
    }

    private static Object invoke(Method m, Object target, Object... args) {
        try {
            return m.invoke(target, args);
        } catch (Exception e) {
            Throwable cause = (e.getCause() != null) ? e.getCause() : e;
            fail("Method call failed: " + m.getName() + " -> " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
            return null;
        }
    }

    // ============================================================
    // Signature + field tests
    // ============================================================

    @Test
    public void listener_requiredFields_constructor_and_methods_exist() {
        System.out.println("\n=== Signature Check: Listener ===");

        Class<?> listener = requireClass("Listener");

        requireField(listener, "name", String.class);
        requireField(listener, "secondsListened", int.class);

        requireConstructor(listener, String.class);

        requireMethod(listener, "getName", String.class);
        requireMethod(listener, "getSecondsListened", int.class);
        requireMethod(listener, "addSecondsListened", void.class, int.class);
    }

    @Test
    public void song_requiredFields_constructor_and_methods_exist() {
        System.out.println("\n=== Signature Check: Song ===");

        Class<?> song = requireClass("Song");

        requireField(song, "title", String.class);
        requireField(song, "artist", String.class);
        requireField(song, "lengthSeconds", int.class);

        requireConstructor(song, String.class, String.class, int.class);

        requireMethod(song, "getTitle", String.class);
        requireMethod(song, "getArtist", String.class);
        requireMethod(song, "getLengthSeconds", int.class);
    }

    @Test
    public void playlist_requiredFields_constructor_and_methods_exist() {
        System.out.println("\n=== Signature Check: Playlist ===");

        Class<?> playlist = requireClass("Playlist");

        requireField(playlist, "songs", ArrayList.class);
        requireField(playlist, "nextPlayNumber", int.class);

        requireConstructor(playlist);

        Class<?> song = requireClass("Song");
        Class<?> listener = requireClass("Listener");

        requireMethod(playlist, "addSong", void.class, song);
        requireMethod(playlist, "getSongCount", int.class);
        requireMethod(playlist, "findSong", song, String.class);
        requireMethod(playlist, "playSong", String.class, listener, String.class);
        requireMethod(playlist, "getPlaylistSummary", String.class);
    }

    // ============================================================
    // Behavior tests
    // ============================================================

    @Test
    public void listener_behavior_constructor_defaults_and_addRule() {
        System.out.println("\n=== Behavior: Listener ===");

        Class<?> listener = requireClass("Listener");
        Constructor<?> listenerCtor = requireConstructor(listener, String.class);

        Method getName = requireMethod(listener, "getName", String.class);
        Method getSeconds = requireMethod(listener, "getSecondsListened", int.class);
        Method addSeconds = requireMethod(listener, "addSecondsListened", void.class, int.class);

        Object l = newInstance(listenerCtor, "Luna");

        assertEquals("Luna", invoke(getName, l),
                "Listener.getName() should return the name passed into the constructor.");
        assertEquals(0, (int) invoke(getSeconds, l),
                "Listener secondsListened should start at 0.");

        invoke(addSeconds, l, 120);
        assertEquals(120, (int) invoke(getSeconds, l),
                "addSecondsListened(120) should increase total seconds by 120.");

        invoke(addSeconds, l, 0);
        assertEquals(120, (int) invoke(getSeconds, l),
                "addSecondsListened(0) should NOT change seconds (only amount > 0).");

        invoke(addSeconds, l, -5);
        assertEquals(120, (int) invoke(getSeconds, l),
                "addSecondsListened(-5) should NOT change seconds (only amount > 0).");
    }

    @Test
    public void song_behavior_constructor_and_getters() {
        System.out.println("\n=== Behavior: Song ===");

        Class<?> song = requireClass("Song");
        Constructor<?> songCtor = requireConstructor(song, String.class, String.class, int.class);

        Method getTitle = requireMethod(song, "getTitle", String.class);
        Method getArtist = requireMethod(song, "getArtist", String.class);
        Method getLength = requireMethod(song, "getLengthSeconds", int.class);

        Object s = newInstance(songCtor, "Neon Nights", "DJ Binary", 210);

        assertEquals("Neon Nights", invoke(getTitle, s),
                "Song.getTitle() should return the title passed into the constructor.");
        assertEquals("DJ Binary", invoke(getArtist, s),
                "Song.getArtist() should return the artist passed into the constructor.");
        assertEquals(210, (int) invoke(getLength, s),
                "Song.getLengthSeconds() should return the lengthSeconds passed into the constructor.");
    }

    @Test
    public void playlist_behavior_add_find_count_summary_and_playSong() {
        System.out.println("\n=== Behavior: Playlist ===");

        Class<?> playlist = requireClass("Playlist");
        Class<?> song = requireClass("Song");
        Class<?> listener = requireClass("Listener");

        Constructor<?> playlistCtor = requireConstructor(playlist);
        Constructor<?> songCtor = requireConstructor(song, String.class, String.class, int.class);
        Constructor<?> listenerCtor = requireConstructor(listener, String.class);

        Method addSong = requireMethod(playlist, "addSong", void.class, song);
        Method getSongCount = requireMethod(playlist, "getSongCount", int.class);
        Method findSong = requireMethod(playlist, "findSong", song, String.class);
        Method playSong = requireMethod(playlist, "playSong", String.class, listener, String.class);
        Method summary = requireMethod(playlist, "getPlaylistSummary", String.class);

        Method getSeconds = requireMethod(listener, "getSecondsListened", int.class);

        Object p = newInstance(playlistCtor);

        // Empty summary
        assertEquals("No songs in playlist", invoke(summary, p),
                "Empty playlist should return exactly: \"No songs in playlist\"");

        // addSong null does nothing
        invoke(addSong, p, new Object[]{null});
        assertEquals(0, (int) invoke(getSongCount, p),
                "addSong(null) should not change the song count.");

        // Add songs
        Object neon = newInstance(songCtor, "Neon Nights", "DJ Binary", 210);
        Object loop = newInstance(songCtor, "Loop Dreams", "ArrayList", 180);
        invoke(addSong, p, neon);
        invoke(addSong, p, loop);

        assertEquals(2, (int) invoke(getSongCount, p),
                "After adding 2 songs, getSongCount() should return 2.");

        // findSong
        assertNotNull(invoke(findSong, p, "Neon Nights"),
                "findSong should return a Song when the title exists.");
        assertNull(invoke(findSong, p, "Missing Track"),
                "findSong should return null when the title does not exist.");
        assertNull(invoke(findSong, p, new Object[]{null}),
                "findSong(null) should return null.");

        // Summary format (basic check)
        String expectedSummary =
                "Playlist:\n" +
                        "1) Neon Nights - DJ Binary (210s)\n" +
                        "2) Loop Dreams - ArrayList (180s)";
        assertEquals(expectedSummary, invoke(summary, p),
                "Playlist summary formatting must match the README exactly.");

        // playSong invalid listener
        assertEquals("Invalid Listener", invoke(playSong, p, null, "Neon Nights"),
                "playSong should return \"Invalid Listener\" when listener is null.");

        // playSong song not found (includes null title)
        Object luna = newInstance(listenerCtor, "Luna");
        assertEquals("Song Not Found", invoke(playSong, p, luna, "Not Here"),
                "playSong should return \"Song Not Found\" when title does not exist.");
        assertEquals("Song Not Found", invoke(playSong, p, luna, null),
                "playSong should return \"Song Not Found\" when title is null.");

        // Ensure failures did not change playlist or listening time
        assertEquals(2, (int) invoke(getSongCount, p),
                "Failed playSong should NOT remove any songs.");
        assertEquals(0, (int) invoke(getSeconds, luna),
                "Failed playSong should NOT change listener seconds.");

        // Success play #501
        String r1 = (String) invoke(playSong, p, luna, "Neon Nights");
        assertEquals("Play 501: Luna played Neon Nights by DJ Binary (+210s)", r1,
                "First successful play should be Play 501 with exact formatting.");
        assertEquals(210, (int) invoke(getSeconds, luna),
                "Successful play should add the song's lengthSeconds to the listener.");

        // Song removed
        assertEquals(1, (int) invoke(getSongCount, p),
                "Successful play should remove the played song from the playlist.");
        assertNull(invoke(findSong, p, "Neon Nights"),
                "After playing a song, it should no longer be found in the playlist.");

        // Next success play #502
        String r2 = (String) invoke(playSong, p, luna, "Loop Dreams");
        assertEquals("Play 502: Luna played Loop Dreams by ArrayList (+180s)", r2,
                "Second successful play should be Play 502 with exact formatting.");
        assertEquals(390, (int) invoke(getSeconds, luna),
                "Listener seconds should accumulate across successful plays (210 + 180 = 390).");

        // Now empty
        assertEquals(0, (int) invoke(getSongCount, p),
                "After playing all songs, playlist should be empty.");
        assertEquals("No songs in playlist", invoke(summary, p),
                "Empty playlist should again return exactly: \"No songs in playlist\"");
    }
}