package com.mattar.taskdesk;

import static org.junit.Assert.assertEquals;

import com.mattar.taskdesk.data.db.EnumConverters;
import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;

import org.junit.Test;

public class EnumConvertersTest {

    @Test
    public void everyPriority_survivesRoundTrip() {
        for (TaskPriority p : TaskPriority.values()) {
            assertEquals(p, EnumConverters.textToPriority(EnumConverters.priorityToText(p)));
        }
    }

    @Test
    public void everyStatus_survivesRoundTrip() {
        for (TaskStatus s : TaskStatus.values()) {
            assertEquals(s, EnumConverters.textToStatus(EnumConverters.statusToText(s)));
        }
    }

    @Test
    public void missingOrUnknownText_fallsBackToDefaults() {
        assertEquals(TaskPriority.MEDIUM, EnumConverters.textToPriority(null));
        assertEquals(TaskPriority.MEDIUM, EnumConverters.textToPriority("URGENT"));
        assertEquals(TaskStatus.PENDING, EnumConverters.textToStatus(null));
        assertEquals(TaskStatus.PENDING, EnumConverters.textToStatus("Archived"));
    }

    @Test
    public void sliderLevels_mapToPriorities() {
        assertEquals(TaskPriority.LOW, TaskPriority.fromLevel(0));
        assertEquals(TaskPriority.CRITICAL, TaskPriority.fromLevel(3));
        assertEquals(TaskPriority.CRITICAL, TaskPriority.fromLevel(9));
        assertEquals(TaskPriority.LOW, TaskPriority.fromLevel(-2));
    }
}
