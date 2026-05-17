package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDBS;
import com.example.finalproject.DBC.CurrentUserDao;
import com.example.finalproject.DBC.MusicianDBS;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    ImageView loadingTmg;
    LiveData<List<CurrentUserDBS>> allCurrentUser;
    CountDownTimer countDownTimer;
    boolean isNavigating=false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        loadingTmg = findViewById(R.id.loading);

        Animation loading = AnimationUtils.loadAnimation(this, R.anim.rotate_disk);

        loadingTmg.startAnimation(loading);

        // קבלת ה dbs
        AppDBS appDBS = AppDBS.getDatabase(this);
        CurrentUserDao currentUserDao = appDBS.currentUserDao();
        allCurrentUser = currentUserDao.getAllCurrentUser();
        List<CurrentUserDBS> list = allCurrentUser.getValue();
        MusicianDBS.MusicianDao musicianDao= appDBS.musicianDao();

        // בדיקת גרסת אנדרויד
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // בדיקה האם הרשאה כבר קיימת
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

                // בקשת ההרשאה מהמשתמש
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }



        allCurrentUser.observe(this, new androidx.lifecycle.Observer<List<CurrentUserDBS>>() {
            @Override
            public void onChanged(List<CurrentUserDBS> currentUserDBS) {
                if (countDownTimer != null) return;




                 countDownTimer = new CountDownTimer(4000, 10) {
                    @Override
                    public void onFinish() {


                        // בדיקה שהמשתמש לא סגר את האפליקציה וגם שלא נעשת בדקיה כפולה
                        if(isFinishing()|| isNavigating) return;
                        isNavigating=true;


                        if(currentUserDBS ==null|| currentUserDBS.isEmpty()){
                            isNavigating=true;

                            Intent goToLogIn= new Intent(MainActivity.this,WelcomeActivity.class);
                            startActivity(goToLogIn);

                        }else{

                            int musicianId= currentUserDBS.get(0).musicianId;


                            Thread cheakUser=new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    MusicianDBS user = appDBS.musicianDao().getMusicianByIdSync(musicianId);

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {

                                            if(user!=null){
                                                WelcomeActivity.currentMusician = user;

                                                isNavigating=true;

                                                Intent goToMenu= new Intent(MainActivity.this,MenuActivity.class);
                                                startActivity(goToMenu);
                                                finish();
                                            }else{

                                                Intent goToLogIn= new Intent(MainActivity.this,WelcomeActivity.class);
                                                startActivity(goToLogIn);

                                            }

                                        }
                                    });





                                }
                            });

                            cheakUser.start();
                        }





                    }

                    @Override
                    public void onTick(long l) {


                    }
                };

                countDownTimer.start();


            }
        });
    }





    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }




}