package com.example.finalproject;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;

public class AddPlayList extends AppCompatActivity {

    Button addPlayList;
    EditText playListName;
    Button addSong;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_play_list);
        addPlayList=findViewById(R.id.addPlayList);
        playListName=findViewById(R.id.playListName);


        //קבלת ה DBS
        AppDBS appDBS= AppDBS.getDatabase(this);
        PlayListDao playListDao= appDBS.playListDao();

        addPlayList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                PlayListDBS playListDBS= new PlayListDBS();

                if(playListName.getText().toString().isEmpty()){
                    Toast.makeText(AddPlayList.this, "יש לכתוב שם" ,Toast.LENGTH_SHORT).show();

                }else {

                    playListDBS.playListName = playListName.getText().toString();
                    playListDBS.musicianId = WelcomeActivity.currentMusician.id;

                    Thread addNewPlayList = new Thread(new Runnable() {
                        @Override
                        public void run() {

                            if(playListDao.isPlayIstExist(playListDBS.playListName,playListDBS.musicianId)==false){
                                playListDao.insertPlayList(playListDBS);
                            }else {

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(AddPlayList.this, "שם הפליליסט כבר קיים" ,Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }


                        }
                    });

                    addNewPlayList.start();
                }

            }
        });


    }
}