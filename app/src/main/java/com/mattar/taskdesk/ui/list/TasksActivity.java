package com.mattar.taskdesk.ui.list;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mattar.taskdesk.R;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskStatus;
import com.mattar.taskdesk.ui.common.EdgeToEdgeInsets;
import com.mattar.taskdesk.ui.create.NewTaskActivity;
import com.mattar.taskdesk.ui.details.TaskDetailsActivity;

import java.util.List;

/** Home screen: a live list of every saved task plus a summary of how many are in each state. */
public class TasksActivity extends AppCompatActivity {

    private TextView headerCount;
    private TextView countPending;
    private TextView countActive;
    private TextView countDone;
    private View emptyView;
    private TaskListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.screen_tasks);

        headerCount = findViewById(R.id.headerCount);
        countPending = setUpStat(R.id.statPending, TaskStatus.PENDING, R.string.stat_pending);
        countActive = setUpStat(R.id.statActive, TaskStatus.IN_PROGRESS, R.string.stat_active);
        countDone = setUpStat(R.id.statDone, TaskStatus.COMPLETED, R.string.stat_done);
        emptyView = findViewById(R.id.emptyView);
        RecyclerView list = findViewById(R.id.taskList);
        FloatingActionButton addButton = findViewById(R.id.addButton);

        adapter = new TaskListAdapter(this::openDetails);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        list.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@androidx.annotation.NonNull RecyclerView rv, int dx, int dy) {
                // Get the button out of the way while the user reads down the list
                if (dy > 8) addButton.hide();
                else if (dy < -8) addButton.show();
            }
        });

        addButton.setOnClickListener(v -> startActivity(new Intent(this, NewTaskActivity.class)));
        EdgeToEdgeInsets.padListScreen(findViewById(R.id.root), list, addButton);

        TasksViewModel viewModel = new ViewModelProvider(this).get(TasksViewModel.class);
        viewModel.tasks().observe(this, this::render);
    }

    private void render(List<Task> tasks) {
        adapter.submitList(tasks);
        emptyView.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);

        int pending = 0, active = 0, done = 0;
        for (Task t : tasks) {
            if (t.status == TaskStatus.COMPLETED) done++;
            else if (t.status == TaskStatus.IN_PROGRESS) active++;
            else pending++;
        }
        headerCount.setText(getResources().getQuantityString(R.plurals.tasks_total, tasks.size(), tasks.size()));
        countPending.setText(String.valueOf(pending));
        countActive.setText(String.valueOf(active));
        countDone.setText(String.valueOf(done));
    }

    /** Fills in the caption and colour of one summary box and returns its number view. */
    private TextView setUpStat(int boxId, TaskStatus status, int caption) {
        View box = findViewById(boxId);
        TextView number = box.findViewById(R.id.statNumber);
        TextView label = box.findViewById(R.id.statLabel);
        label.setText(caption);
        number.setTextColor(ContextCompat.getColor(this, status.color));
        return number;
    }

    private void openDetails(Task task) {
        startActivity(new Intent(this, TaskDetailsActivity.class)
                .putExtra(TaskDetailsActivity.EXTRA_ID, task.id));
    }
}
