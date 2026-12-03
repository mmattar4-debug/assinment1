package com.mattar.taskdesk.ui.details;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.mattar.taskdesk.data.TaskRepository;
import com.mattar.taskdesk.data.model.Task;
import com.mattar.taskdesk.data.model.TaskStatus;

public class TaskDetailsViewModel extends AndroidViewModel {

    private final TaskRepository repository;
    private LiveData<Task> task;

    public TaskDetailsViewModel(@NonNull Application app) {
        super(app);
        repository = TaskRepository.get(app);
    }

    /** Starts watching one task; calling it again with the same screen keeps the first query. */
    public LiveData<Task> watch(long id) {
        if (task == null) task = repository.task(id);
        return task;
    }

    public void setStatus(@NonNull Task t, @NonNull TaskStatus status) {
        repository.changeStatus(t.id, status);
    }

    public void delete(@NonNull Task t) {
        repository.remove(t);
    }
}
