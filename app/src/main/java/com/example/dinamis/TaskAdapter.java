package com.example.dinamis;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * TaskAdapter.java — RecyclerView adapter for displaying task cards.
 *
 * This adapter takes a list of Task objects and displays them
 * in the RecyclerView. Each item shows:
 *   - A checkbox (to mark complete)
 *   - Task title and description
 *   - Date with a calendar icon
 *   - Edit and Delete buttons
 *
 * It uses a listener interface to communicate clicks back to the Activity.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // ── Fields ──
    private List<Task> taskList;           // The list of tasks to display
    private OnTaskActionListener listener; // Callback listener for actions

    // ══════════════════════════════════════════════════════════════════
    // Listener interface — the Activity implements this to handle clicks
    // ══════════════════════════════════════════════════════════════════
    public interface OnTaskActionListener {
        void onTaskChecked(Task task, boolean isChecked);  // Checkbox toggled
        void onTaskEdit(Task task);                         // Edit button clicked
        void onTaskDelete(Task task);                       // Delete button clicked
    }

    // ── Constructor ──
    public TaskAdapter(List<Task> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    // ══════════════════════════════════════════════════════════════════
    // onCreateViewHolder — Inflate the item_task.xml layout
    // ══════════════════════════════════════════════════════════════════
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    // ══════════════════════════════════════════════════════════════════
    // onBindViewHolder — Bind data to the views for each task
    // ══════════════════════════════════════════════════════════════════
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        // Set the task title and description
        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvDate.setText(task.getDate());

        // Set checkbox state without triggering the listener
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isCompleted());

        // If completed, add strikethrough effect to title
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // Checkbox listener — toggle task completion
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onTaskChecked(task, isChecked);
            }
        });

        // Edit button click
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskEdit(task);
            }
        });

        // Delete button click
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskDelete(task);
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════
    // getItemCount — Return the total number of tasks
    // ══════════════════════════════════════════════════════════════════
    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ══════════════════════════════════════════════════════════════════
    // updateTasks — Replace the task list and refresh the RecyclerView
    // ══════════════════════════════════════════════════════════════════
    public void updateTasks(List<Task> newTasks) {
        this.taskList = newTasks;
        notifyDataSetChanged();
    }

    // ══════════════════════════════════════════════════════════════════
    // ViewHolder — Holds references to views in each task card
    // ══════════════════════════════════════════════════════════════════
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbDone;
        TextView tvTitle, tvDescription, tvDate;
        ImageButton btnEdit, btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbDone = itemView.findViewById(R.id.cbTaskDone);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvDate = itemView.findViewById(R.id.tvTaskDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
