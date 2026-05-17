package com.example.kai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ActiveAdapter extends RecyclerView.Adapter<ActiveAdapter.VH> {

    public interface OnCompleteListener {
        void onComplete(Task task);
    }

    private final Context            context;
    private final List<Task>         tasks;
    private final OnCompleteListener listener;

    public ActiveAdapter(Context context, List<Task> tasks, OnCompleteListener listener) {
        this.context  = context;
        this.tasks    = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.activity_item_active_task, parent, false);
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

        String activated = task.getActivatedAt() != null
                ? "started " + task.getActivatedAt() : "";
        holder.time.setText(activated);

        holder.doneBtn.setOnClickListener(v -> listener.onComplete(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, desc, time, doneBtn;

        VH(View v) {
            super(v);
            title   = v.findViewById(R.id.activeTaskTitle);
            desc    = v.findViewById(R.id.activeTaskDesc);
            time    = v.findViewById(R.id.activeTaskTime);
            doneBtn = v.findViewById(R.id.doneBtn);
        }
    }
}