package com.mattar.taskdesk.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Objects;

/** One row of the "tasks" table. */
@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "title")
    public String title = "";

    @NonNull
    @ColumnInfo(name = "location")
    public String location = "";

    @NonNull
    @ColumnInfo(name = "status")
    public TaskStatus status = TaskStatus.PENDING;

    @NonNull
    @ColumnInfo(name = "priority")
    public TaskPriority priority = TaskPriority.MEDIUM;

    /** Creation time in epoch milliseconds. */
    @ColumnInfo(name = "created_at")
    public long createdAt;

    /** Absolute path of the task's photo inside app storage, or null when it has none. */
    @Nullable
    @ColumnInfo(name = "photo_path")
    public String photoPath;

    public static Task create(@NonNull String title, @NonNull String location,
                              @NonNull TaskStatus status, @NonNull TaskPriority priority,
                              long createdAt, @Nullable String photoPath) {
        Task task = new Task();
        task.title = title;
        task.location = location;
        task.status = status;
        task.priority = priority;
        task.createdAt = createdAt;
        task.photoPath = photoPath;
        return task;
    }

    /** True when everything shown on screen is the same (used by the list diff). */
    public boolean looksLike(@NonNull Task other) {
        return title.equals(other.title)
                && location.equals(other.location)
                && status == other.status
                && priority == other.priority
                && createdAt == other.createdAt
                && Objects.equals(photoPath, other.photoPath);
    }
}
