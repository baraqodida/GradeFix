package com.example.gradefix.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.R;
import com.example.gradefix.Appeal;

import java.util.List;

public class StudentAppealsAdapter extends RecyclerView.Adapter<StudentAppealsAdapter.ViewHolder> {

    private final List<Appeal> appealList;

    public StudentAppealsAdapter(List<Appeal> appealList) {
        this.appealList = appealList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView numberText;
        final TextView unitText;
        final TextView statusText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            numberText = itemView.findViewById(R.id.textNumber);
            unitText = itemView.findViewById(R.id.textUnit);
            statusText = itemView.findViewById(R.id.textStatus);
        }
    }

    @NonNull
    @Override
    public StudentAppealsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_appeal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentAppealsAdapter.ViewHolder holder, int position) {
        final Appeal appeal = appealList.get(position);

        String unit = appeal.getUnit() != null && !appeal.getUnit().isEmpty() ? appeal.getUnit() : "N/A";
        String status = appeal.getStatus() != null && !appeal.getStatus().isEmpty() ? appeal.getStatus() : "Pending";

        // Bind the number (position + 1)
        holder.numberText.setText(String.valueOf(position + 1));

        // Bind unit and status without prefixes for cleaner look
        holder.unitText.setText(unit);
        holder.statusText.setText(status);
    }

    @Override
    public int getItemCount() {
        return appealList.size();
    }
}
