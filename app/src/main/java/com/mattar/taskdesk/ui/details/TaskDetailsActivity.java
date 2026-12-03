package com.mattar.taskdesk.ui.details;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mattar.taskdesk.R;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskStatus;
import com.mattar.taskdesk.ui.common.EdgeToEdgeInsets;
import com.mattar.taskdesk.ui.common.PhotoLoader;
import com.mattar.taskdesk.ui.common.Pills;

/** Shows one task. From here it can be started, completed or deleted. */
public class TaskDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "task_id";
    private static final int PHOTO_PX = 1080;

    private TaskDetailsViewModel viewModel;
    private Task shown;

    private ImageView photo;
    private TextView title;
    private TextView place;
    private TextView created;
    private TextView statusPill;
    private TextView priorityPill;
    private MaterialButton startButton;
    private MaterialButton completeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        long id = getIntent().getLongExtra(EXTRA_ID, -1L);
        if (id < 0) {
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.screen_task_details);
        EdgeToEdgeInsets.padScreen(findViewById(R.id.root));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        photo = findViewById(R.id.detailPhoto);
        title = findViewById(R.id.detailTitle);
        place = setUpFact(R.id.factPlace, R.drawable.ic_location, R.string.label_place);
        created = setUpFact(R.id.factCreated, R.drawable.ic_schedule, R.string.label_created);
        statusPill = findViewById(R.id.detailStatus);
        priorityPill = findViewById(R.id.detailPriority);
        startButton = findViewById(R.id.startButton);
        completeButton = findViewById(R.id.completeButton);

        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_delete) {
                confirmDelete();
                return true;
            }
            return false;
        });

        startButton.setOnClickListener(v -> move(TaskStatus.IN_PROGRESS));
        completeButton.setOnClickListener(v -> move(TaskStatus.COMPLETED));

        viewModel = new ViewModelProvider(this).get(TaskDetailsViewModel.class);
        viewModel.watch(id).observe(this, task -> {
            if (task == null) { // the row is gone (deleted)
                finish();
                return;
            }
            render(task);
        });
    }

    /** Sets the icon and caption of one fact row and returns the view that holds its value. */
    private TextView setUpFact(int rowId, int icon, int caption) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.factIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.factLabel)).setText(caption);
        return row.findViewById(R.id.factValue);
    }

    private void render(Task task) {
        String oldPhoto = shown == null ? null : shown.photoPath;
        boolean firstRender = shown == null;
        shown = task;

        title.setText(task.title);
        place.setText(task.location);
        created.setText(Pills.longDate(this, task.createdAt));
        Pills.status(statusPill, task.status);
        Pills.priority(priorityPill, task.priority);

        startButton.setVisibility(task.status == TaskStatus.IN_PROGRESS ? View.GONE : View.VISIBLE);
        completeButton.setVisibility(task.status == TaskStatus.COMPLETED ? View.GONE : View.VISIBLE);

        if (firstRender || !java.util.Objects.equals(oldPhoto, task.photoPath)) {
            photo.setVisibility(task.photoPath == null ? View.GONE : View.VISIBLE);
            PhotoLoader.into(photo, task.photoPath, PHOTO_PX, 0);
        }
    }

    private void move(TaskStatus status) {
        if (shown == null) return;
        viewModel.setStatus(shown, status);
        Toast.makeText(this, getString(R.string.msg_status, getString(status.label)),
                Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        if (shown == null) return;
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_delete)
                .setTitle(R.string.delete_q)
                .setMessage(R.string.delete_detail)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    viewModel.delete(shown);
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
