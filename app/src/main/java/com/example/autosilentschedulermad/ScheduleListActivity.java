package com.example.autosilentschedulermad;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Map;

public class ScheduleListActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<String> scheduleList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_list);

        listView = findViewById(R.id.lvSchedules);
        scheduleList = new ArrayList<>();

        // Load saved schedules from SharedPreferences
        SharedPreferences pref = getSharedPreferences("Schedules", MODE_PRIVATE);
        Map<String, ?> allEntries = pref.getAll();

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            scheduleList.add(entry.getValue().toString());
        }

        if (scheduleList.isEmpty()) {
            scheduleList.add("No schedules found.");
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, scheduleList);
        listView.setAdapter(adapter);
    }
}