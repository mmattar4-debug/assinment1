package com.mattar.taskdesk.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;

import com.mattar.taskdesk.data.db.TaskDao;
import com.mattar.taskdesk.data.db.TaskDatabase;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;
import com.mattar.taskdesk.ui.common.PhotoStore;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Single entry point to the task data. Reads come back as LiveData (Room runs them off the
 * main thread); writes are queued on a small background pool.
 */
public final class TaskRepository {

    private static final String PREFS = "taskdesk";
    private static final String KEY_DEMO_ADDED = "demo_added";

    private static volatile TaskRepository instance;

    private final TaskDao dao;
    private final SharedPreferences prefs;
    private final ExecutorService io = Executors.newFixedThreadPool(2);

    private TaskRepository(Context app) {
        dao = TaskDatabase.get(app).tasks();
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static TaskRepository get(Context context) {
        if (instance == null) {
            synchronized (TaskRepository.class) {
                if (instance == null) instance = new TaskRepository(context.getApplicationContext());
            }
        }
        return instance;
    }

    public LiveData<List<Task>> allTasks() {
        return dao.observeAll();
    }

    public LiveData<Task> task(long id) {
        return dao.observeOne(id);
    }

    public void add(Task task) {
        io.execute(() -> dao.insert(task));
    }

    public void changeStatus(long id, TaskStatus status) {
        io.execute(() -> dao.setStatus(id, status));
    }

    /** Deletes the row and the photo file that belongs to it. */
    public void remove(Task task) {
        io.execute(() -> {
            dao.delete(task);
            PhotoStore.discard(task.photoPath);
        });
    }

    public void background(Runnable work) {
        io.execute(work);
    }

    /** Adds two example tasks the very first time the app is opened. */
    public void addDemoTasksOnce() {
        if (prefs.getBoolean(KEY_DEMO_ADDED, false)) return;
        prefs.edit().putBoolean(KEY_DEMO_ADDED, true).apply();

        long now = System.currentTimeMillis();
        add(Task.create("Critical Core Switch Outage", "Central Server Hub",
                TaskStatus.PENDING, TaskPriority.CRITICAL, now, null));
        add(Task.create("Secondary Power Grid Inspection", "North Substation",
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, now - 60_000, null));
    }
}
