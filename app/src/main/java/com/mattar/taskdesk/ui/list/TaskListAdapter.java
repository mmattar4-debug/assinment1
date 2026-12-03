package com.mattar.taskdesk.ui.list;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mattar.taskdesk.R;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.ui.common.Pills;
import com.mattar.taskdesk.ui.common.PhotoLoader;

/** Cards for the task list. ListAdapter works out which rows changed on its own. */
public class TaskListAdapter extends ListAdapter<Task, TaskListAdapter.Row> {

    public interface OnTaskTap {
        void open(Task task);
    }

    private static final int THUMB_PX = 200;

    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.looksLike(b);
        }
    };

    private final OnTaskTap onTap;

    public TaskListAdapter(OnTaskTap onTap) {
        super(DIFF);
        this.onTap = onTap;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).id;
    }

    @NonNull
    @Override
    public Row onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View card = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_task, parent, false);
        return new Row(card);
    }

    @Override
    public void onBindViewHolder(@NonNull Row row, int position) {
        row.show(getItem(position));
    }

    class Row extends RecyclerView.ViewHolder {
        private final View stripe;
        private final TextView title;
        private final TextView place;
        private final TextView status;
        private final TextView priority;
        private final TextView when;
        private final ImageView photo;

        Row(@NonNull View card) {
            super(card);
            stripe = card.findViewById(R.id.priorityStripe);
            title = card.findViewById(R.id.rowTitle);
            place = card.findViewById(R.id.rowPlace);
            status = card.findViewById(R.id.rowStatus);
            priority = card.findViewById(R.id.rowPriority);
            when = card.findViewById(R.id.rowWhen);
            photo = card.findViewById(R.id.rowPhoto);
            card.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) onTap.open(getItem(pos));
            });
        }

        void show(Task task) {
            title.setText(task.title);
            place.setText(task.location);
            when.setText(Pills.shortDate(task.createdAt));
            Pills.stripe(stripe, task.priority);
            Pills.priority(priority, task.priority);
            Pills.status(status, task.status);
            PhotoLoader.into(photo, task.photoPath, THUMB_PX, R.drawable.ic_image);
        }
    }
}
