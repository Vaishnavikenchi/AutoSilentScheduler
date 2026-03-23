package com.example.autosilentschedulermad;

import static java.util.Calendar.*;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TimePicker startPicker, endPicker;
    Button btnSet, btnViewSchedules;
    CardView dateCard;
    TextView tvSelectedDate;
    long selectedDateInMillis = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 1. Permissions Check (Notification Policy & Exact Alarms)
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && !nm.isNotificationPolicyAccessGranted()) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        }

        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (am != null && !am.canScheduleExactAlarms()) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
            }
        }

        // 2. UI Initialization
        startPicker = findViewById(R.id.startTimePicker);
        endPicker = findViewById(R.id.endTimePicker);
        btnSet = findViewById(R.id.btnSetSchedule);
        btnViewSchedules = findViewById(R.id.btnViewSchedules);
        dateCard = findViewById(R.id.dateCard);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);

        // 3. Calendar Setup with Constraints (Blocks past dates)
        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
        constraintsBuilder.setValidator(DateValidatorPointForward.now()); // Disables past dates

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Schedule Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraintsBuilder.build())
                .build();

        dateCard.setOnClickListener(v -> datePicker.show(getSupportFragmentManager(), "DATE_PICKER"));

        datePicker.addOnPositiveButtonClickListener(selection -> {
            selectedDateInMillis = selection;
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            tvSelectedDate.setText(sdf.format(selection));
        });

        // 4. View List Button Logic
        btnViewSchedules.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScheduleListActivity.class);
            startActivity(intent);
        });

        // 5. Activate Button Logic with Time Validation
        btnSet.setOnClickListener(v -> {
            Calendar startCal = getInstance();
            startCal.setTimeInMillis(selectedDateInMillis);
            startCal.set(HOUR_OF_DAY, startPicker.getHour());
            startCal.set(MINUTE, startPicker.getMinute());
            startCal.set(SECOND, 0);
            startCal.set(MILLISECOND, 0);

            Calendar endCal = getInstance();
            endCal.setTimeInMillis(selectedDateInMillis);
            endCal.set(HOUR_OF_DAY, endPicker.getHour());
            endCal.set(MINUTE, endPicker.getMinute());
            endCal.set(SECOND, 0);
            endCal.set(MILLISECOND, 0);

            // Validation: Prevent scheduling for a time that has already passed today
            if (startCal.getTimeInMillis() <= System.currentTimeMillis()) {
                Toast.makeText(this, "Selected time is in the past! Pick a future time.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validation: Ensure end time is actually after start time
            if (endCal.before(startCal)) {
                Toast.makeText(this, "Restore time must be after start time!", Toast.LENGTH_SHORT).show();
                return;
            }

            startSchedule(startCal.getTimeInMillis(), endCal.getTimeInMillis());
            saveSchedule(startCal, endCal);

            Toast.makeText(this, "Schedule Set for " + tvSelectedDate.getText(), Toast.LENGTH_SHORT).show();
        });
    }

    // Saves schedule string to SharedPreferences for the ListView
    private void saveSchedule(Calendar start, Calendar end) {
        SharedPreferences pref = getSharedPreferences("Schedules", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
        String scheduleData = sdf.format(start.getTime()) + " to " + sdf.format(end.getTime());

        editor.putString("key_" + System.currentTimeMillis(), scheduleData);
        editor.apply();
    }

    public void startSchedule(long startTimeMillis, long endTimeMillis) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Intent for Silencing
        Intent startIntent = new Intent(this, SilentReceiver.class);
        startIntent.putExtra("ACTION", "SILENT");
        PendingIntent startPI = PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Intent for Restoring
        Intent endIntent = new Intent(this, SilentReceiver.class);
        endIntent.putExtra("ACTION", "NORMAL");
        PendingIntent endPI = PendingIntent.getBroadcast(this, (int) (System.currentTimeMillis() + 1), endIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, startTimeMillis, startPI);
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, endPI);
        }
    }
} 