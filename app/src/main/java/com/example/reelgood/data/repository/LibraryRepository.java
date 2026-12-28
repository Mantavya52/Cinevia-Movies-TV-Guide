package com.example.reelgood.data.repository;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.AnyThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The user's library, kept on the phone: To See movies, tracked shows, seen titles, star
 * ratings and watched episodes. Stored as a small JSON file and written in the background
 * after every change. Safe to call from any thread.
 */
public final class LibraryRepository {

    private static final String TAG = "LibraryRepository";
    private static final String FILE_NAME = "library.json";
    private static final Type LIST_TYPE = new TypeToken<List<LibraryEntry>>() { }.getType();

    @Nullable
    private static LibraryRepository instance;

    private final File file;
    private final Gson gson = new Gson();
    private final ExecutorService writer = Executors.newSingleThreadExecutor();
    /** Entries are never changed once stored: every update stores a changed copy. */
    private final Map<String, LibraryEntry> entries = new HashMap<>();
    private final MutableLiveData<Map<String, LibraryEntry>> live = new MutableLiveData<>();

    private LibraryRepository(Context context) {
        file = new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
        load();
        live.setValue(snapshot());
    }

    /** Call once from Application.onCreate (reads the small library file). */
    public static synchronized void init(@NonNull Context context) {
        if (instance == null) {
            instance = new LibraryRepository(context);
        }
    }

    @NonNull
    public static LibraryRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("LibraryRepository.init() was not called");
        }
        return instance;
    }

    /** Every saved title by key ("movie:603"). Emits a new map after each change. */
    @NonNull
    public LiveData<Map<String, LibraryEntry>> getEntries() {
        return live;
    }

    @Nullable
    public synchronized LibraryEntry get(@NonNull String key) {
        return entries.get(key);
    }

    @NonNull
    public synchronized List<LibraryEntry> getAll() {
        return new ArrayList<>(entries.values());
    }

    /** Seen, To See or tracked: such titles are hidden from browse lists unless the user opts in. */
    public synchronized boolean isInLibrary(@NonNull String key) {
        LibraryEntry entry = entries.get(key);
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }

    public void setToSee(@NonNull MediaItem item, boolean toSee) {
        update(item, entry -> entry.setToSee(toSee));
    }

    public void setTracked(@NonNull MediaItem item, boolean tracked) {
        update(item, entry -> entry.setTracked(tracked));
    }

    public void setSeen(@NonNull MediaItem item, boolean seen) {
        update(item, entry -> entry.setSeen(seen));
    }

    /** 1-5 stars, or 0 to clear. */
    public void setRating(@NonNull MediaItem item, int stars) {
        update(item, entry -> entry.setRating(Math.max(0, Math.min(5, stars))));
    }

    public void setEpisodeWatched(@NonNull MediaItem show, int season, int episode,
                                  boolean watched) {
        update(show, entry -> entry.setEpisodeWatched(season, episode, watched));
    }

    /** Marks several episodes of one season at once (e.g. "mark season seen"). */
    public void setEpisodesWatched(@NonNull MediaItem show, int season,
                                   @NonNull List<Integer> episodes, boolean watched) {
        update(show, entry -> {
            for (int episode : episodes) {
                entry.setEpisodeWatched(season, episode, watched);
            }
        });
    }

    /** For the background check: changes bookkeeping fields of an entry that exists. */
    @AnyThread
    public synchronized void updateExisting(@NonNull String key,
                                            @NonNull Consumer<LibraryEntry> change) {
        LibraryEntry current = entries.get(key);
        if (current == null) {
            return;
        }
        LibraryEntry next = current.copy();
        change.accept(next);
        entries.put(key, next);
        publishAndSave();
    }

    private synchronized void update(@NonNull MediaItem item,
                                     @NonNull Consumer<LibraryEntry> change) {
        String key = item.getKey();
        LibraryEntry current = entries.get(key);
        LibraryEntry next;
        if (current != null) {
            next = current.copy();
            next.updateFrom(item);
        } else {
            next = new LibraryEntry(item, System.currentTimeMillis());
        }
        boolean wasActive = current != null && (current.isToSee() || current.isTracked());
        change.accept(next);
        if (!wasActive && (next.isToSee() || next.isTracked())) {
            // "Recently added" order in Watch Next follows the latest To See / Track tap.
            next.setAddedAt(System.currentTimeMillis());
        }
        if (next.isEmpty()) {
            entries.remove(key);
        } else {
            entries.put(key, next);
        }
        publishAndSave();
    }

    private Map<String, LibraryEntry> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(entries));
    }

    /** Safe from any thread: the background worker updates entries too. */
    @AnyThread
    @SuppressLint("WrongThread") // setValue only runs on the main looper (checked below).
    private void publishAndSave() {
        Map<String, LibraryEntry> snapshot = snapshot();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            live.setValue(snapshot);
        } else {
            live.postValue(snapshot);
        }
        List<LibraryEntry> toWrite = new ArrayList<>(snapshot.values());
        writer.execute(() -> write(toWrite));
    }

    private void load() {
        if (!file.exists()) {
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file),
                StandardCharsets.UTF_8)) {
            List<LibraryEntry> list = gson.fromJson(reader, LIST_TYPE);
            if (list != null) {
                for (LibraryEntry entry : list) {
                    if (entry != null && entry.getKey() != null) {
                        entries.put(entry.getKey(), entry);
                    }
                }
            }
        } catch (IOException | JsonParseException e) {
            Log.w(TAG, "Could not read the library; starting empty", e);
        }
    }

    /** Writes to a temporary file first, so a crash mid-write never loses the library. */
    private void write(List<LibraryEntry> list) {
        File temp = new File(file.getParentFile(), FILE_NAME + ".tmp");
        try (Writer out = new OutputStreamWriter(new FileOutputStream(temp),
                StandardCharsets.UTF_8)) {
            gson.toJson(list, LIST_TYPE, out);
        } catch (IOException e) {
            Log.w(TAG, "Could not save the library", e);
            return;
        }
        if (!temp.renameTo(file)) {
            Log.w(TAG, "Could not replace the library file");
        }
    }
}
