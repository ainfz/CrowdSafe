package com.example.crowdsafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    private Context context;
    private List<Hazard> reportList;
    private OnReportActionListener listener;

    public ReportAdapter(Context context, List<Hazard> reportList, OnReportActionListener listener) {
        this.context = context;
        this.reportList = reportList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Hazard report = reportList.get(position);

        holder.txtCategory.setText(report.getCategory());
        
        // Dynamic badge color
        int badgeColor = context.getColor(R.color.electric_purple);
        String cat = report.getCategory().toLowerCase();
        if (cat.contains("road")) badgeColor = context.getColor(R.color.hazard_road);
        else if (cat.contains("env")) badgeColor = context.getColor(R.color.hazard_env);
        else if (cat.contains("build")) badgeColor = context.getColor(R.color.hazard_building);
        
        holder.txtCategory.getBackground().setTint(badgeColor);

        holder.txtDescription.setText(report.getDescription());
        holder.txtDate.setText(report.getDateTime());

        if (report.getStatus() != null) {
            holder.txtStatus.setText(report.getStatus());
            if (report.getStatus().equalsIgnoreCase("Approved")) {
                holder.txtStatus.setTextColor(context.getColor(R.color.pastel_mint));
            } else if (report.getStatus().equalsIgnoreCase("Rejected")) {
                holder.txtStatus.setTextColor(context.getColor(R.color.cyber_pink));
            } else {
                holder.txtStatus.setTextColor(context.getColor(R.color.pastel_blue));
            }
        } else {
            holder.txtStatus.setText("Pending");
        }

        if (report.getPhoto() != null && !report.getPhoto().isEmpty()) {

            Glide.with(context)
                    .load(RetrofitClient.HAZARD_IMAGE_URL + report.getPhoto())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(holder.imgPhoto);

        } else {

            holder.imgPhoto.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );

        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(report);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(report);
            }
        });

    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgPhoto;

        TextView txtCategory;
        TextView txtDescription;
        TextView txtDate;
        TextView txtStatus;

        Button btnEdit;
        Button btnDelete;

        ViewHolder(View itemView) {
            super(itemView);

            imgPhoto = itemView.findViewById(R.id.imgPhoto);

            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
