package com.example.kai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.VH> {

    public interface OnTaskActionListener {
        void onActivate(Task task);
        void onEdit(Task task);
    }

    private final Context            context;
    private final List<Task>         tasks;
    private final OnTaskActionListener listener;

    public TodoAdapter(Context context, List<Task> tasks, OnTaskActionListener listener) {
        this.context  = context;
        this.tasks    = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.activity_item_todo_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task task = tasks.get(position);

        holder.title.setText(task.getTitle());

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            holder.desc.setText(task.getDescription());
            holder.desc.setVisibility(View.VISIBLE);
        } else {
            holder.desc.setVisibility(View.GONE);
        }

        holder.editBtn.setOnClickListener(v -> listener.onEdit(task));
        holder.activateBtn.setOnClickListener(v -> listener.onActivate(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, desc, editBtn, activateBtn;

        VH(View v) {
            super(v);
            title       = v.findViewById(R.id.todoTaskTitle);
            desc        = v.findViewById(R.id.todoTaskDesc);
            editBtn     = v.findViewById(R.id.editBtn);
            activateBtn = v.findViewById(R.id.activateBtn);
        }
    }
}