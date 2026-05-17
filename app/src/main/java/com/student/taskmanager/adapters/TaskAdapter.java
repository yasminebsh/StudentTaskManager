package com.student.taskmanager.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.student.taskmanager.R;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> tasks = new ArrayList<>();
    private final Context context;
    private final OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onTaskCompleteToggle(Task task);
    }

    public TaskAdapter(Context context, OnTaskClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks != null ? tasks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final CheckBox cbComplete;
        private final TextView tvTitle;
        private final TextView tvCategory;
        private final TextView tvDueDate;
        private final TextView tvPriority;
        private final TextView tvAssignedTo;
        private final View priorityBar;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_task);
            cbComplete = itemView.findViewById(R.id.cb_complete);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            tvPriority = itemView.findViewById(R.id.tv_priority);
            tvAssignedTo = itemView.findViewById(R.id.tv_assigned_to);
            priorityBar = itemView.findViewById(R.id.view_priority_bar);
        }

        void bind(Task task) {
            tvTitle.setText(task.getTitle());
            tvCategory.setText(task.getCategory());
            tvDueDate.setText(DateTimeUtils.getRelativeTime(task.getDueDateMillis()));
            tvPriority.setText(task.getPriorityLabel());

            // Strike through if completed
            if (task.isCompleted()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(0.5f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitle.setAlpha(1.0f);
            }

            // Priority color bar
            int priorityColor;
            switch (task.getPriority()) {
                case Task.PRIORITY_HIGH:
                    priorityColor = context.getColor(R.color.priority_high);
                    break;
                case Task.PRIORITY_LOW:
                    priorityColor = context.getColor(R.color.priority_low);
                    break;
                default:
                    priorityColor = context.getColor(R.color.priority_medium);
            }
            priorityBar.setBackgroundColor(priorityColor);
            tvPriority.setTextColor(priorityColor);

            // Overdue highlight
            if (task.isOverdue()) {
                tvDueDate.setTextColor(context.getColor(R.color.priority_high));
            } else {
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            }

            // Assigned to (binôme)
            if (task.getAssignedTo() != null && !task.getAssignedTo().isEmpty()) {
                tvAssignedTo.setText("👤 " + task.getAssignedTo());
                tvAssignedTo.setVisibility(View.VISIBLE);
            } else {
                tvAssignedTo.setVisibility(View.GONE);
            }

            // Checkbox state (without triggering listener)
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(task.isCompleted());
            cbComplete.setOnCheckedChangeListener((btn, checked) -> {
                if (listener != null) listener.onTaskCompleteToggle(task);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });
        }
    }
}
