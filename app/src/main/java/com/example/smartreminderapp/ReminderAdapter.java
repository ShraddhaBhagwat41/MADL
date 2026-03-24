package com.example.smartreminderapp;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ViewHolder> {

    private Cursor cursor;
    private Context context;

    public ReminderAdapter(Cursor cursor) {
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_reminder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor.moveToPosition(position)) {
            String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION));
            String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TIME));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION));
            String priority = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRIORITY));

            holder.tvTitle.setText(title);
            holder.tvDesc.setText(description);
            holder.tvTime.setText(time != null && !time.isEmpty() ? time : "Not set");
            holder.tvLoc.setText(location != null && !location.isEmpty() ? location : "Not set");
            holder.tvPriority.setText(priority != null && !priority.isEmpty() ? priority : "Normal");

            // Set priority color and badge styling
            setPriorityColor(holder, priority);
        }
    }

    private void setPriorityColor(ViewHolder holder, String priority) {
        if (priority == null) priority = "";
        priority = priority.toLowerCase().trim();

        int colorId;
        int bgColorId;
        
        switch (priority) {
            case "high":
                colorId = R.color.high_priority;
                bgColorId = R.color.high_priority_light;
                break;
            case "medium":
                colorId = R.color.medium_priority;
                bgColorId = R.color.medium_priority_light;
                break;
            case "low":
                colorId = R.color.low_priority;
                bgColorId = R.color.low_priority_light;
                break;
            default:
                colorId = R.color.on_surface_variant;
                bgColorId = R.color.surface_variant;
        }

        int color = ContextCompat.getColor(context, colorId);
        int bgColor = ContextCompat.getColor(context, bgColorId);
        
        holder.tvPriority.setTextColor(color);
        if (holder.priorityIcon != null) {
            holder.priorityIcon.setColorFilter(color);
        }
        
        // Set priority badge background color
        if (holder.priorityBadge != null) {
            holder.priorityBadge.setCardBackgroundColor(bgColor);
        }
    }

    @Override
    public int getItemCount() {
        return (cursor == null) ? 0 : cursor.getCount();
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) cursor.close();
        cursor = newCursor;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvTime, tvLoc, tvPriority;
        ImageView priorityIcon;
        MaterialCardView priorityBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.itemTitle);
            tvDesc = itemView.findViewById(R.id.itemDescription);
            tvTime = itemView.findViewById(R.id.itemTime);
            tvLoc = itemView.findViewById(R.id.itemLocation);
            tvPriority = itemView.findViewById(R.id.itemPriority);
            priorityIcon = itemView.findViewById(R.id.priorityIcon);
            priorityBadge = itemView.findViewById(R.id.priorityBadge);
        }
    }
}
