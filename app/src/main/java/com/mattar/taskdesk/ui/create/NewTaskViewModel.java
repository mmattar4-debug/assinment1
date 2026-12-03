package com.mattar.taskdesk.ui.create;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.mattar.taskdesk.data.TaskRepository;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;
import com.mattar.taskdesk.ui.common.PhotoStore;

import java.util.concurrent.Executor;

/**
 * Holds the photo chosen on the "new task" screen. The path lives in SavedStateHandle so it
 * survives rotation and process death; an unsaved photo is deleted when the screen closes.
 */
public class NewTaskViewModel extends AndroidViewModel {

    private static final String KEY_PHOTO = "photo_path";

    private final SavedStateHandle state;
    private final TaskRepository repository;
    private final Executor mainThread;
    private final MutableLiveData<Boolean> importing = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> importFailed = new MutableLiveData<>(false);

    private boolean saved;
    private boolean closed;

    public NewTaskViewModel(@NonNull Application app, @NonNull SavedStateHandle state) {
        super(app);
        this.state = state;
        this.repository = TaskRepository.get(app);
        this.mainThread = ContextCompat.getMainExecutor(app);
    }

    public LiveData<String> photo() {
        return state.getLiveData(KEY_PHOTO);
    }

    public LiveData<Boolean> importing() {
        return importing;
    }

    /** Becomes true once when a picked image could not be read; call {@link #failureShown()}. */
    public LiveData<Boolean> importFailed() {
        return importFailed;
    }

    public void failureShown() {
        importFailed.setValue(false);
    }

    @Nullable
    private String currentPhoto() {
        return state.get(KEY_PHOTO);
    }

    public boolean hasPhoto() {
        return currentPhoto() != null;
    }

    public void importPhoto(@NonNull Uri uri) {
        importing.setValue(true);
        repository.background(() -> {
            String copied = PhotoStore.importFrom(getApplication(), uri);
            mainThread.execute(() -> {
                if (closed) { // screen already gone: don't leave an orphan file behind
                    PhotoStore.discard(copied);
                    return;
                }
                importing.setValue(false);
                if (copied == null) {
                    importFailed.setValue(true);
                    return;
                }
                PhotoStore.discard(currentPhoto());
                state.set(KEY_PHOTO, copied);
            });
        });
    }

    public void removePhoto() {
        PhotoStore.discard(currentPhoto());
        state.set(KEY_PHOTO, null);
    }

    public void save(String title, String location, TaskPriority priority, TaskStatus status) {
        repository.add(Task.create(title, location, status, priority,
                System.currentTimeMillis(), currentPhoto()));
        saved = true;
    }

    @Override
    protected void onCleared() {
        closed = true;
        if (!saved) PhotoStore.discard(currentPhoto());
    }
}
