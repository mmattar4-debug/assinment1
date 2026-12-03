package com.mattar.taskdesk.data.db;

import androidx.room.TypeConverter;

import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;

/** Lets Room store the enums as their names (TEXT columns). */
public final class EnumConverters {

    private EnumConverters() {}

    @TypeConverter
    public static String priorityToText(TaskPriority priority) {
        return (priority == null ? TaskPriority.MEDIUM : priority).name();
    }

    @TypeConverter
    public static TaskPriority textToPriority(String text) {
        if (text == null) return TaskPriority.MEDIUM;
        try {
            return TaskPriority.valueOf(text);
        } catch (IllegalArgumentException unknown) {
            return TaskPriority.MEDIUM;
        }
    }

    @TypeConverter
    public static String statusToText(TaskStatus status) {
        return (status == null ? TaskStatus.PENDING : status).name();
    }

    @TypeConverter
    public static TaskStatus textToStatus(String text) {
        if (text == null) return TaskStatus.PENDING;
        try {
            return TaskStatus.valueOf(text);
        } catch (IllegalArgumentException unknown) {
            return TaskStatus.PENDING;
        }
    }
}
