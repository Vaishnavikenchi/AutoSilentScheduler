package com.example.autosilentschedulermad;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;

public class SilentReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("SILENT_DEBUG", "Receiver Triggered!");

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        String action = intent.getStringExtra("ACTION");

        // IMPORTANT: Check if we still have permission to modify Do Not Disturb/Silent settings
        if (notificationManager != null && notificationManager.isNotificationPolicyAccessGranted()) {
            if ("SILENT".equals(action)) {
                audioManager.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                Log.d("SILENT_DEBUG", "Mode changed to SILENT");
            } else if ("NORMAL".equals(action)) {
                audioManager.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                Log.d("SILENT_DEBUG", "Mode changed to NORMAL");
            }
        } else {
            Log.e("SILENT_DEBUG", "Permission missing: Notification Policy Access not granted.");
        }
    }
}