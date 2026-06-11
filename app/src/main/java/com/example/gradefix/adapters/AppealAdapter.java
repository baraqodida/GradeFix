package com.example.gradefix;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.gradefix.Appeal;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AppealAdapter extends RecyclerView.Adapter<AppealAdapter.ViewHolder> {

    private final Context context;
    private final List<com.example.gradefix.Appeal> appealList;

    public AppealAdapter(Context context, List<com.example.gradefix.Appeal> appealList) {
        this.context = context;
        this.appealList = appealList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView unit, lecturer, semester, year, message, status;

        public ViewHolder(View itemView) {
            super(itemView);
            unit = itemView.findViewById(R.id.textUnit);
            lecturer = itemView.findViewById(R.id.textLecturer);
            semester = itemView.findViewById(R.id.textSemester);
            year = itemView.findViewById(R.id.textYear);
            message = itemView.findViewById(R.id.textMessage);
            status = itemView.findViewById(R.id.textStatus);
        }
    }

    @NonNull
    @Override
    public AppealAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appeal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppealAdapter.ViewHolder holder, int position) {
        com.example.gradefix.Appeal appeal = appealList.get(position);
        holder.unit.setText("Unit: " + appeal.getUnit());
        holder.lecturer.setText("Lecturer: " + appeal.getLecturer());
        holder.semester.setText("Semester: " + appeal.getSemester());
        holder.year.setText("Year: " + appeal.getYear());
        holder.message.setText("Message: " + appeal.getMessage());
        holder.status.setText("Status: " + (appeal.getStatus() != null ? appeal.getStatus() : "Pending"));
    }

    @Override
    public int getItemCount() {
        return appealList != null ? appealList.size() : 0;
    }
}
