package com.mattar.taskdesk.ui.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.mattar.taskdesk.data.TaskRepository;
import com.mattar.taskdesk.data.model.Task;

import java.util.List;

public class TasksViewModel extends AndroidViewModel {

    private final LiveData<List<Task>> tasks;

    public TasksViewModel(@NonNull Application app) {
        super(app);
        TaskRepository repository = TaskRepository.get(app);
        tasks = repository.allTasks();
        repository.addDemoTasksOnce();
    }

    public LiveData<List<Task>> tasks() {
        return tasks;
    }
}
