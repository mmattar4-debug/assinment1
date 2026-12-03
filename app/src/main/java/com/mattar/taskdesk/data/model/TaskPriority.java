package com.mattar.taskdesk.data.model;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.mattar.taskdesk.R;

/** How urgent a task is. Each level knows its own label and colour. */
public enum TaskPriority {
    LOW(R.string.priority_low, R.color.prio_low),
    MEDIUM(R.string.priority_medium, R.color.prio_medium),
    HIGH(R.string.priority_high, R.color.prio_high),
    CRITICAL(R.string.priority_critical, R.color.prio_critical);

    @StringRes public final int label;
    @ColorRes public final int color;

    TaskPriority(@StringRes int label, @ColorRes int color) {
        this.label = label;
        this.color = color;
    }

    /** Maps a slider position (0..3) to a priority, clamping out-of-range values. */
    public static TaskPriority fromLevel(int level) {
        TaskPriority[] all = values();
        return all[Math.max(0, Math.min(level, all.length - 1))];
    }
}
