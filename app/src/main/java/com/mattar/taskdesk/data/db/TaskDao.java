package com.mattar.taskdesk.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskStatus;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insert(Task task);

    @Delete
    void delete(Task task);

    @Query("UPDATE tasks SET status = :status WHERE id = :id")
    void setStatus(long id, TaskStatus status);

    /** Newest first. LiveData re-runs the query whenever the table changes. */
    @Query("SELECT * FROM tasks ORDER BY created_at DESC, id DESC")
    LiveData<List<Task>> observeAll();

    @Query("SELECT * FROM tasks WHERE id = :id")
    LiveData<Task> observeOne(long id);
}
