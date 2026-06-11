package com.example.gradefix.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gradefix.Appeal;
import com.example.gradefix.R;
import java.util.List;

public class AppealHistoryAdapter extends RecyclerView.Adapter<AppealHistoryAdapter.ViewHolder> {

    private final List<Appeal> appealList;
    private final Context context;

    public AppealHistoryAdapter(Context context, List<Appeal> appealList) {
        this.context = context;
        this.appealList = appealList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_appeal_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appeal appeal = appealList.get(position);
        holder.bind(appeal, position);
    }

    @Override
    public int getItemCount() {
        return appealList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textNumber, textStudentName, textUnit, textStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textNumber = itemView.findViewById(R.id.textNumber);
            textStudentName = itemView.findViewById(R.id.textStudentName);
            textUnit = itemView.findViewById(R.id.textUnit);
            textStatus = itemView.findViewById(R.id.textStatus);
        }

        public void bind(Appeal appeal, int position) {
            textNumber.setText(String.valueOf(position + 1));
            textStudentName.setText(appeal.getStudentName());
            textUnit.setText(appeal.getUnit());

            String status = appeal.getStatus() != null ? appeal.getStatus() : "Pending";
            textStatus.setText(status);

            // Set text color based on status
            int color;
            switch (status.toLowerCase()) {
                case "approved":
                    color = context.getResources().getColor(android.R.color.holo_green_dark);
                    break;
                case "rejected":
                    color = context.getResources().getColor(android.R.color.holo_red_dark);
                    break;
                default:
                    color = context.getResources().getColor(android.R.color.darker_gray);
                    break;
            }
            textStatus.setTextColor(color);
        }
    }
}
