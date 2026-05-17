package com.example.finalproject;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.lifecycle.LiveData;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDBS;
import com.example.finalproject.DBC.CurrentUserDao;

import java.util.List;

public class MyBroadcastReceiver extends BroadcastReceiver {


    private static final String CHANNEL_ID = "SHOW_NOTIFICATIONS";

    boolean flage= false;

    @Override
    public void onReceive(Context context, Intent intent) {

        // בדיקה אם יש משתמש מחובר ואם כן מי
        AppDBS appDBS = AppDBS.getDatabase(context);
        CurrentUserDao currentUserDao = appDBS.currentUserDao();
        Thread cheakUser = new Thread(new Runnable() {
            @Override
            public void run() {

                List<CurrentUserDBS> getAllCurrentUserSync = currentUserDao.getAllCurrentUserSync() ;


                if(getAllCurrentUserSync!=null&& !getAllCurrentUserSync.isEmpty()){
                    sendNotification(context, intent);
                }


            }
        });

        cheakUser.start();


    }

    private void sendNotification(Context context, Intent intent){


            String showName = intent.getStringExtra("SHOW_NAME");


            // יצירת מנהל התראות
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            // בדיקת גרסת האנדרויד
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        // id
                        CHANNEL_ID,
                        "תזכורות להופעות",
                        // רמת החשיבות
                        NotificationManager.IMPORTANCE_DEFAULT
                );

                // בדיקה שההתראה לא ריקה והפעלה
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
            }

            int showId=intent.getIntExtra("ID",0);

            Intent activityIntent = new Intent(context, Notification.class);
            activityIntent.putExtra("ID",showId );
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    activityIntent,
                    PendingIntent.FLAG_IMMUTABLE
            );


            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.music_ic)
                    .setContentTitle("תזכורת להופעה!")
                    .setContentText("אל תשכח את ההופעה: " + showName)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setContentIntent(pendingIntent) // הקישור ללחיצה
                    .setAutoCancel(true); // מוחק את ההתראה מהרשימה אחרי שלוחצים עליה

            //  הצגת ההתראה בפועל
            if (notificationManager != null) {
                notificationManager.notify((int) System.currentTimeMillis(), builder.build());
            }


    }
}
