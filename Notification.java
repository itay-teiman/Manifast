package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;

import java.io.File;

public class Notification extends AppCompatActivity {



    Button btnGoToMain;
    int  showId;
    TextView ShowName;
    TextView PlaylistName;
    TextView ShowTime;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        btnGoToMain=findViewById(R.id.btnGoToMain);
        ShowName= findViewById(R.id.ShowName);
        PlaylistName=findViewById(R.id.PlaylistName);
        ShowTime=findViewById(R.id.ShowTime);




        showId= getIntent().getIntExtra("ID", 0);


        AppDBS appDBS= AppDBS.getDatabase(this);
        ShowDao showDao= appDBS.showDao();
        PlayListDao playListDao= appDBS.playListDao();


        Thread getInfromation = new Thread(new Runnable() {
            @Override
            public void run() {
                ShowDBS selectedShow = showDao.getShowById(showId);

                if (selectedShow != null) {
                    PlayListDBS playListDBS = playListDao.getPlayListById(selectedShow.playListId);

                    // בדיקת בטיחות: אם הפלייליסט קיים ניקח את שמו, אחרת נציג טקסט ברירת מחדל
                    String playListName;
                    if (playListDBS != null) {
                        playListName = playListDBS.playListName;
                    } else {
                        playListName = "לא נבחר פלייליסט";
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            int nHour = selectedShow.time / 60;
                            int nMin = selectedShow.time % 60;

                            ShowTime.setText(String.format("%02d:%02d", nHour, nMin));
                            ShowName.setText(selectedShow.showName);
                            PlaylistName.setText(playListName);
                        }
                    });
                }
            }
        });
        getInfromation.start();






        btnGoToMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent moveToShow= new Intent(Notification.this, MenuActivity.class);
                startActivity(moveToShow);
            }
        });



    }
}