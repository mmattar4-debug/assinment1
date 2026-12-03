package com.mattar.taskdesk.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;

/** Styles the small rounded labels and formats dates the same way on every screen. */
public final class Pills {

    private static final int SOFT_ALPHA = 0x2E; // ~18% tint behind coloured text

    private Pills() {}

    /** Solid pill with white text. */
    public static void priority(TextView pill, TaskPriority priority) {
        Context c = pill.getContext();
        pill.setText(priority.label);
        pill.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, priority.color)));
    }

    /** Soft pill: light tint of the status colour behind text in the full colour. */
    public static void status(TextView pill, TaskStatus status) {
        int color = ContextCompat.getColor(pill.getContext(), status.color);
        pill.setText(status.label);
        pill.setTextColor(color);
        pill.setBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, SOFT_ALPHA)));
    }

    /** Tints a plain view (e.g. the stripe on a list card) with the priority colour. */
    public static void stripe(View stripe, TaskPriority priority) {
        stripe.setBackgroundColor(ContextCompat.getColor(stripe.getContext(), priority.color));
    }

    /** "3 Dec" — or "5 min ago" style text for the last day. */
    public static CharSequence shortDate(long millis) {
        long age = System.currentTimeMillis() - millis;
        if (age >= 0 && age < DateUtils.DAY_IN_MILLIS) {
            return DateUtils.getRelativeTimeSpanString(millis, System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
        }
        return DateUtils.getRelativeTimeSpanString(millis, System.currentTimeMillis(),
                DateUtils.DAY_IN_MILLIS, DateUtils.FORMAT_ABBREV_MONTH);
    }

    public static String longDate(Context context, long millis) {
        return DateUtils.formatDateTime(context, millis, DateUtils.FORMAT_SHOW_WEEKDAY
                | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                | DateUtils.FORMAT_ABBREV_ALL | DateUtils.FORMAT_SHOW_TIME);
    }
}
