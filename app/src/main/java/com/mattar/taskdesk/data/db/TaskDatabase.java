package com.mattar.taskdesk.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.mattar.taskdesk.data.model.Task;

@Database(entities = Task.class, version = 1, exportSchema = false)
@TypeConverters(EnumConverters.class)
public abstract class TaskDatabase extends RoomDatabase {

    private static final String FILE_NAME = "taskdesk.db";
    private static volatile TaskDatabase instance;

    public abstract TaskDao tasks();

    public static TaskDatabase get(Context context) {
        TaskDatabase db = instance;
        if (db != null) return db;
        synchronized (TaskDatabase.class) {
            if (instance == null) {
                instance = Room.databaseBuilder(context.getApplicationContext(),
                                TaskDatabase.class, FILE_NAME)
                        .fallbackToDestructiveMigration(true)
                        .build();
            }
            return instance;
        }
    }
}
