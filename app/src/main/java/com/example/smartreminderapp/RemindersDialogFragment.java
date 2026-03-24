package com.example.smartreminderapp;

import android.app.Dialog;
import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

public class RemindersDialogFragment extends DialogFragment {

    private RecyclerView recyclerView;
    private ReminderAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmptyState;

    public static RemindersDialogFragment newInstance() {
        return new RemindersDialogFragment();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Context context = requireContext();
        dbHelper = new DatabaseHelper(context);

        AlertDialog.Builder builder = new AlertDialog.Builder(context, com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog_Alert);
        
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_reminders, null);
        
        recyclerView = view.findViewById(R.id.recyclerViewDialog);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        MaterialButton btnClose = view.findViewById(R.id.btnCloseDialog);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        
        // Get reminders from database
        Cursor cursor = dbHelper.getAllReminders();
        
        if (cursor != null && cursor.getCount() > 0) {
            tvEmptyState.setVisibility(View.GONE);
            adapter = new ReminderAdapter(cursor);
            recyclerView.setAdapter(adapter);
        } else {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }

        // Close button
        btnClose.setOnClickListener(v -> dismiss());

        builder.setView(view);
        return builder.create();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when dialog is resumed
        if (adapter != null) {
            Cursor newCursor = dbHelper.getAllReminders();
            adapter.swapCursor(newCursor);
        }
    }
}
