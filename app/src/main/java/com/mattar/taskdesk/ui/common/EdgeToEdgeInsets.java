package com.mattar.taskdesk.ui.common;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Small helpers that keep content out from under the status bar, nav bar and keyboard. */
public final class EdgeToEdgeInsets {

    private static final int BARS = WindowInsetsCompat.Type.systemBars()
            | WindowInsetsCompat.Type.displayCutout();

    private EdgeToEdgeInsets() {}

    /** Pads the whole screen: bars on every side, and the keyboard at the bottom when open. */
    public static void padScreen(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(BARS);
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /**
     * For the list screen: the root is padded at the top and sides only, so the list can scroll
     * behind the navigation bar; the list gets extra bottom padding and the button is lifted.
     */
    public static void padListScreen(View root, View list, View floatingButton) {
        final int listPadding = list.getPaddingBottom();
        final int buttonMargin = ((ViewGroup.MarginLayoutParams) floatingButton.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(BARS);
            v.setPadding(bars.left, bars.top, bars.right, 0);
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(),
                    listPadding + bars.bottom);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) floatingButton.getLayoutParams();
            lp.bottomMargin = buttonMargin + bars.bottom;
            floatingButton.setLayoutParams(lp);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
