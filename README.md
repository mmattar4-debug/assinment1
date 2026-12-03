# TaskDesk

A small Android app (Java) for logging field tasks and following them until they are done.

## Features
- **Task list** – every saved task as a card: priority stripe, status, location, date and photo thumbnail. A header shows how many tasks are pending, active and done. The list updates by itself whenever the data changes.
- **Create task** – title, location, priority (slider: Low → Critical), starting status and an optional photo from the gallery. Empty fields are flagged, and leaving a half-filled form asks first.
- **Task details** – full photo and information, buttons to start or complete the task, and delete (with confirmation) from the toolbar.

## How it works
- **Room** stores the tasks (`tasks` table); priority and status are enums saved as text through type converters.
- **LiveData** queries from the DAO keep every screen in sync with the database.
- **ViewModel** classes hold screen state; the new-task screen keeps the picked photo in a `SavedStateHandle`, so it survives rotation.
- A **repository** is the only class that talks to the DAO and runs writes on a background thread pool.
- Photos are picked with the Android **Photo Picker** (no storage permission), resized and copied into the app's private storage; the database stores the file path.

## Project layout
```
com.mattar.taskdesk
├── data
│   ├── TaskRepository
│   ├── db      (TaskDatabase, TaskDao, EnumConverters)
│   └── model   (Task, TaskPriority, TaskStatus)
└── ui
    ├── list    (TasksActivity, TasksViewModel, TaskListAdapter)
    ├── create  (NewTaskActivity, NewTaskViewModel)
    ├── details (TaskDetailsActivity, TaskDetailsViewModel)
    └── common  (PhotoStore, PhotoLoader, Pills, EdgeToEdgeInsets)
```

## Build
Open the project in Android Studio and run the `app` configuration, or:
```
./gradlew assembleDebug
```
