package com.example.dinamis;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    // ── UI elements ──
    private TextView tvDate;
    private RecyclerView rvTasks;
    private FloatingActionButton fabAddTask;
    private Chip chipAll, chipCompleted, chipPending, chipToday;

    // ── Data ──
    private DatabaseHelper dbHelper;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private int currentUserId;

    // Track which filter is currently active
    private String currentFilter = "all";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_task, container, false);

        // Get the logged-in user's ID from SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("dinamis_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        // If no user is logged in, go back to sign in
        if (currentUserId == -1) {
            startActivity(new Intent(requireActivity(), SignInActivity.class));
            requireActivity().finish();
            return view;
        }

        // Initialize database
        dbHelper = new DatabaseHelper(requireContext());

        // ── Find views ──
        tvDate = view.findViewById(R.id.tvTasksDate);
        rvTasks = view.findViewById(R.id.rvTasks);
        fabAddTask = view.findViewById(R.id.fabAddTask);
        chipAll = view.findViewById(R.id.chipAll);
        chipCompleted = view.findViewById(R.id.chipCompleted);
        chipPending = view.findViewById(R.id.chipPending);
        chipToday = view.findViewById(R.id.chipToday);

        // ── Set today's date in the header ──
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));

        // ── Set up RecyclerView ──
        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList, this);
        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTasks.setAdapter(taskAdapter);

        // ── Load all tasks ──
        loadTasks();

        // ── FAB click — Open "Add Task" bottom sheet ──
        fabAddTask.setOnClickListener(v -> showAddTaskBottomSheet(null));

        // ── Filter chip listeners ──
        chipAll.setOnClickListener(v -> {
            currentFilter = "all";
            loadTasks();
        });
        chipCompleted.setOnClickListener(v -> {
            currentFilter = "completed";
            loadTasks();
        });
        chipPending.setOnClickListener(v -> {
            currentFilter = "pending";
            loadTasks();
        });
        chipToday.setOnClickListener(v -> {
            currentFilter = "today";
            loadTasks();
        });

        return view;
    }

    private void loadTasks() {
        if (dbHelper == null) return;
        List<Task> tasks;

        switch (currentFilter) {
            case "completed":
                tasks = dbHelper.getCompletedTasks(currentUserId);
                break;
            case "pending":
                tasks = dbHelper.getPendingTasks(currentUserId);
                break;
            case "today":
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
                String today = sdf.format(new Date());
                tasks = dbHelper.getTodayTasks(currentUserId, today);
                break;
            default: // "all"
                tasks = dbHelper.getAllTasks(currentUserId);
                break;
        }

        taskAdapter.updateTasks(tasks);
    }

    private void showAddTaskBottomSheet(Task editTask) {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(requireContext());
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_add_task, null);
        bottomSheet.setContentView(sheetView);

        TextView tvSheetTitle = sheetView.findViewById(R.id.tvSheetTitle);
        TextInputEditText etTitle = sheetView.findViewById(R.id.etTaskTitle);
        TextInputEditText etDescription = sheetView.findViewById(R.id.etTaskDescription);
        TextInputEditText etDate = sheetView.findViewById(R.id.etTaskDate);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSaveTask);
        TextView tvCancel = sheetView.findViewById(R.id.tvCancel);

        if (editTask != null) {
            tvSheetTitle.setText(R.string.edit_task_title);
            btnSave.setText(R.string.btn_update_task);
            etTitle.setText(editTask.getTitle());
            etDescription.setText(editTask.getDescription());
            etDate.setText(editTask.getDate());
        }

        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(),
                                "%02d/%02d/%d", month + 1, dayOfMonth, year);
                        etDate.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (title.isEmpty()) {
                etTitle.setError("Title is required");
                return;
            }

            if (editTask != null) {
                editTask.setTitle(title);
                editTask.setDescription(description);
                editTask.setDate(date);
                dbHelper.updateTask(editTask);
                Toast.makeText(requireContext(), "Task updated!", Toast.LENGTH_SHORT).show();
            } else {
                Task newTask = new Task();
                newTask.setTitle(title);
                newTask.setDescription(description);
                newTask.setDate(date);
                newTask.setCompleted(false);
                newTask.setUserId(currentUserId);
                dbHelper.addTask(newTask);
                Toast.makeText(requireContext(), "Task added!", Toast.LENGTH_SHORT).show();
            }

            bottomSheet.dismiss();
            loadTasks();
        });

        tvCancel.setOnClickListener(v -> bottomSheet.dismiss());

        bottomSheet.show();
    }

    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        dbHelper.toggleTaskCompleted(task.getId(), isChecked);
        loadTasks();
    }

    @Override
    public void onTaskEdit(Task task) {
        showAddTaskBottomSheet(task);
    }

    @Override
    public void onTaskDelete(Task task) {
        dbHelper.deleteTask(task.getId());
        Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show();
        loadTasks();
    }
}
