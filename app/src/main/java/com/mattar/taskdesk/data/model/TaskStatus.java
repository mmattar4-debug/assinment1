package com.mattar.taskdesk.data.model;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.mattar.taskdesk.R;

/** Where a task is in its life cycle. */
public enum TaskStatus {
    PENDING(R.string.status_pending, R.color.state_pending),
    IN_PROGRESS(R.string.status_in_progress, R.color.state_in_progress),
    COMPLETED(R.string.status_completed, R.color.state_completed);

    @StringRes public final int label;
    @ColorRes public final int color;

    TaskStatus(@StringRes int label, @ColorRes int color) {
        this.label = label;
        this.color = color;
    }
}
