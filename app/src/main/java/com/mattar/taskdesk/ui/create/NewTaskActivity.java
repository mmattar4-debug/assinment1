package com.mattar.taskdesk.ui.create;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputLayout;
import com.mattar.taskdesk.R;
import com.mattar.taskdesk.data.model.TaskPriority;
import com.mattar.taskdesk.data.model.TaskStatus;
import com.mattar.taskdesk.ui.common.EdgeToEdgeInsets;
import com.mattar.taskdesk.ui.common.PhotoLoader;

/** Form for creating a task: title, place, priority, status and an optional photo. */
public class NewTaskActivity extends AppCompatActivity {

    private static final int PREVIEW_PX = 1080;

    private NewTaskViewModel viewModel;

    private TextInputLayout titleField;
    private TextInputLayout placeField;
    private Slider prioritySlider;
    private TextView priorityValue;
    private ChipGroup statusChips;
    private ImageView photoPreview;
    private View photoEmpty;
    private MaterialButton removePhoto;
    private MaterialButton saveButton;
    private LinearProgressIndicator photoProgress;

    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) viewModel.importPhoto(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.screen_new_task);
        EdgeToEdgeInsets.padScreen(findViewById(R.id.root));

        viewModel = new ViewModelProvider(this).get(NewTaskViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        titleField = findViewById(R.id.titleField);
        placeField = findViewById(R.id.placeField);
        prioritySlider = findViewById(R.id.prioritySlider);
        priorityValue = findViewById(R.id.priorityValue);
        statusChips = findViewById(R.id.statusChips);
        photoPreview = findViewById(R.id.photoPreview);
        photoEmpty = findViewById(R.id.photoEmpty);
        removePhoto = findViewById(R.id.removePhoto);
        saveButton = findViewById(R.id.saveButton);
        photoProgress = findViewById(R.id.photoProgress);

        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        prioritySlider.setLabelFormatter(value -> getString(TaskPriority.fromLevel(Math.round(value)).label));
        prioritySlider.addOnChangeListener((slider, value, fromUser) -> showPriority());
        showPriority();

        findViewById(R.id.photoCard).setOnClickListener(v -> photoPicker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        removePhoto.setOnClickListener(v -> viewModel.removePhoto());

        clearErrorOnEdit(titleField);
        clearErrorOnEdit(placeField);
        saveButton.setOnClickListener(v -> trySave());

        viewModel.photo().observe(this, this::showPhoto);
        viewModel.importing().observe(this, busy -> {
            photoProgress.setVisibility(busy ? View.VISIBLE : View.GONE);
            saveButton.setEnabled(!busy);
        });
        viewModel.importFailed().observe(this, failed -> {
            if (!failed) return;
            Toast.makeText(this, R.string.msg_photo_failed, Toast.LENGTH_SHORT).show();
            viewModel.failureShown();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFormEmpty()) finish();
                else askToDiscard();
            }
        });
    }

    private void showPriority() {
        TaskPriority p = selectedPriority();
        priorityValue.setText(p.label);
        priorityValue.setTextColor(ContextCompat.getColor(this, p.color));
    }

    private void showPhoto(String path) {
        boolean has = path != null;
        photoPreview.setVisibility(has ? View.VISIBLE : View.GONE);
        removePhoto.setVisibility(has ? View.VISIBLE : View.GONE);
        photoEmpty.setVisibility(has ? View.GONE : View.VISIBLE);
        PhotoLoader.into(photoPreview, path, PREVIEW_PX, 0);
    }

    private void trySave() {
        String title = read(titleField);
        String place = read(placeField);

        titleField.setError(title.isEmpty() ? getString(R.string.err_title) : null);
        placeField.setError(place.isEmpty() ? getString(R.string.err_place) : null);
        if (title.isEmpty()) { titleField.requestFocus(); return; }
        if (place.isEmpty()) { placeField.requestFocus(); return; }

        viewModel.save(title, place, selectedPriority(), selectedStatus());
        Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        finish(); // the list is observing Room, so the new card appears by itself
    }

    private TaskPriority selectedPriority() {
        return TaskPriority.fromLevel(Math.round(prioritySlider.getValue()));
    }

    private TaskStatus selectedStatus() {
        int checked = statusChips.getCheckedChipId();
        if (checked == R.id.chipActive) return TaskStatus.IN_PROGRESS;
        if (checked == R.id.chipDone) return TaskStatus.COMPLETED;
        return TaskStatus.PENDING;
    }

    private boolean isFormEmpty() {
        return read(titleField).isEmpty() && read(placeField).isEmpty() && !viewModel.hasPhoto();
    }

    private void askToDiscard() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.discard_q)
                .setMessage(R.string.discard_detail)
                .setPositiveButton(R.string.action_discard, (d, w) -> finish())
                .setNegativeButton(R.string.action_keep, null)
                .show();
    }

    private static String read(TextInputLayout field) {
        return field.getEditText() == null || field.getEditText().getText() == null
                ? "" : field.getEditText().getText().toString().trim();
    }

    private static void clearErrorOnEdit(TextInputLayout field) {
        if (field.getEditText() == null) return;
        field.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (field.getError() != null) field.setError(null);
            }
        });
    }
}
