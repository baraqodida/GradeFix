package com.example.gradefix.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.Appeal;
import com.example.gradefix.R;

import java.util.List;

public class LecturerAppealsAdapter extends RecyclerView.Adapter<LecturerAppealsAdapter.ViewHolder> {

    private final List<Appeal> appealList;
    private final OnAppealClickListener listener;
    private final boolean isViewOnly;  // Controls whether clicks are enabled

    // Interface for click callback
    public interface OnAppealClickListener {
        void onAppealClick(Appeal appeal);
    }

    // Constructor with default isViewOnly = false
    public LecturerAppealsAdapter(List<Appeal> appealList, OnAppealClickListener listener) {
        this(appealList, listener, false);
    }

    // Main constructor allowing isViewOnly control
    public LecturerAppealsAdapter(List<Appeal> appealList, OnAppealClickListener listener, boolean isViewOnly) {
        this.appealList = appealList;
        this.listener = listener;
        this.isViewOnly = isViewOnly;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lecturer_appeal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appeal appeal = appealList.get(position);
        holder.bind(appeal);

        // Enable click if not view-only and listener exists
        if (!isViewOnly && listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onAppealClick(appeal));
        } else {
            holder.itemView.setOnClickListener(null); // Disable clicks
        }
    }

    @Override
    public int getItemCount() {
        return appealList.size();
    }

    // ViewHolder class to hold appeal item layout references
    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textStudentName;
        private final TextView textUnit;
        private final TextView textMessage;
        private final TextView textStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textStudentName = itemView.findViewById(R.id.textStudentName);
            textUnit = itemView.findViewById(R.id.textUnit);
            textMessage = itemView.findViewById(R.id.textMessage);
            textStatus = itemView.findViewById(R.id.textStatus);
        }

        public void bind(Appeal appeal) {
            textStudentName.setText(appeal.getStudentName());
            textUnit.setText(appeal.getUnit());
            textMessage.setText(appeal.getMessage());
            textStatus.setText(appeal.getStatus());
        }
    }
}
