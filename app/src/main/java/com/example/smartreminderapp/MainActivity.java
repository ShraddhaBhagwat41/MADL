package com.example.smartreminderapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etTime, etPriority;
    private TextView tvLocation, tvReminderCount;
    private MaterialButton btnGetLocation, btnAddReminder, btnViewReminders;
    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private ReminderAdapter adapter;
    private FusedLocationProviderClient fusedLocationClient;
    private String currentLocation = "Not set";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database and location client
        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize UI components
        initializeViews();

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter(null);
        recyclerView.setAdapter(adapter);

        // Setup button listeners
        setupButtonListeners();

        // Request permissions and setup background worker
        requestPermissions();
        setupWorker();

        // Load initial reminders
        loadReminders();
    }

    private void initializeViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        etPriority = findViewById(R.id.etPriority);
        tvLocation = findViewById(R.id.tvLocation);
        tvReminderCount = findViewById(R.id.reminderCount);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);
        recyclerView = findViewById(R.id.recyclerView);
    }

    private void setupButtonListeners() {
        btnGetLocation.setOnClickListener(v -> fetchLocation());

        btnAddReminder.setOnClickListener(v -> addReminder());

        btnViewReminders.setOnClickListener(v -> showRemindersDialog());
    }

    private void addReminder() {
        if (etTitle.getText() == null || etDescription.getText() == null) {
            Toast.makeText(this, getString(R.string.please_fill_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String time = etTime.getText() != null ? etTime.getText().toString().trim() : "";
        String priority = etPriority.getText() != null ? etPriority.getText().toString().trim() : "";

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // Add reminder to database
        dbHelper.addReminder(title, desc, time, currentLocation, priority);
        Toast.makeText(this, getString(R.string.reminder_added), Toast.LENGTH_SHORT).show();

        // Clear input fields and refresh list
        clearFields();
        loadReminders();
    }

    private void loadReminders() {
        Cursor cursor = dbHelper.getAllReminders();
        adapter.swapCursor(cursor);
        
        // Update reminder count
        if (cursor != null) {
            int count = cursor.getCount();
            if (tvReminderCount != null) {
                tvReminderCount.setText(String.valueOf(count));
            }
        }
    }

    private void fetchLocation() {
        // Check if permissions are granted
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request permissions
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    100);
            return;
        }

        // Fetch last known location
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLocation = String.format("📍 Lat: %.6f, Lon: %.6f",
                        location.getLatitude(),
                        location.getLongitude());
                tvLocation.setText(currentLocation);
                Toast.makeText(MainActivity.this, "Location updated!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this,
                        getString(R.string.location_error),
                        Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(MainActivity.this,
                    getString(R.string.location_error),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void requestPermissions() {
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101);
            }
        }

        // Request location permissions
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    100);
        }
    }

    private void setupWorker() {
        // Create periodic work request with 20-minute interval
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                ReminderWorker.class,
                20,
                TimeUnit.MINUTES
        ).build();

        // Use enqueueUniquePeriodicWork for proper periodic scheduling
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "reminder_work",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }

    private void showRemindersDialog() {
        RemindersDialogFragment dialog = RemindersDialogFragment.newInstance();
        dialog.show(getSupportFragmentManager(), "reminders_dialog");
    }

    private void clearFields() {
        if (etTitle != null) etTitle.setText("");
        if (etDescription != null) etDescription.setText("");
        if (etTime != null) etTime.setText("");
        if (etPriority != null) etPriority.setText("");
        tvLocation.setText(getString(R.string.location_not_set));
        currentLocation = "Not set";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
