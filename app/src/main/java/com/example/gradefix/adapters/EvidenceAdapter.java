package com.example.gradefix.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.R;
import com.example.gradefix.models.Evidence;

import java.util.List;

public class EvidenceAdapter extends RecyclerView.Adapter<EvidenceAdapter.EvidenceViewHolder> {

    private final List<Evidence> evidenceList;
    private final Context context;

    public EvidenceAdapter(List<Evidence> evidenceList, Context context) {
        this.evidenceList = evidenceList;
        this.context = context;
    }

    @NonNull
    @Override
    public EvidenceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.custom_evidence_item, parent, false);
        return new EvidenceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EvidenceViewHolder holder, int position) {
        Evidence evidence = evidenceList.get(position);
        String fileName = evidence.getFileName();
        String fileUrl = evidence.getFileUrl();

        holder.textView.setText(fileName != null ? fileName : "Unknown file");

        holder.itemView.setOnClickListener(v -> {
            if (fileUrl != null && !fileUrl.trim().isEmpty()) {
                try {
                    Uri uri = Uri.parse(fileUrl);
                    String extension = MimeTypeMap.getFileExtensionFromUrl(fileUrl);
                    String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);

                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(uri, mimeType != null ? mimeType : "*/*");
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                    context.startActivity(Intent.createChooser(intent, "Open Evidence With"));
                } catch (Exception e) {
                    Toast.makeText(context, "No app found to open this file type.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "No URL found for this file.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return evidenceList.size();
    }

    public static class EvidenceViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public EvidenceViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textViewFileName);
        }
    }
}
