package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.SongDBS;
import com.example.finalproject.DBC.SongDao;

public class AddSong extends AppCompatActivity {

    Button addNewSong;
    EditText AddsongName;
    ActivityResultLauncher<Intent> pdfPickerLauncherword;
    String currentPdfWord=" ";
    ActivityResultLauncher<Intent> pdfPickerLauncherCords;
    String currentPdfCords=" ";
    Button selectWords;
    Button selectCords;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_song);
        AddsongName=findViewById(R.id.AddsongName);
        selectWords=findViewById(R.id.selectWords);
        selectCords=findViewById(R.id.selectCords);
        addNewSong=findViewById(R.id.addNewSong);

        // קבלת DBS
        AppDBS appDBS= AppDBS.getDatabase(this);
        SongDao songDao= appDBS.songDao();
        PlayListAndSongDAO playListAndSongDAO= appDBS.playListAndSongDAO();



        // המתנה לקבלת הקובץ ותכנות מה קורה אחר כך
        pdfPickerLauncherword=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {

                // כאן כותבים מה קורה אם הקובץ שקורה

                // בדיקה האם המתשתמש באמת בחר קובץ והאם הקובץ לא ריק ותקין
                if(result.getResultCode()== AppCompatActivity.RESULT_OK && result.getData()!= null){

                    // קבלת הכתובת הדיגיטלית
                    android.net.Uri selectedPdfUri= result.getData().getData();

                    // קבלת הרשאה לקריאת הקובץ
                    int takeFlags= Intent.FLAG_GRANT_READ_URI_PERMISSION;
                    getContentResolver().takePersistableUriPermission(selectedPdfUri,takeFlags);

                    currentPdfWord=selectedPdfUri.toString();



                }

            }
        });
        pdfPickerLauncherCords= registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                // כאן כותבים מה קורה אם הקובץ שקורה

                // בדיקה האם המתשתמש באמת בחר קובץ והאם הקובץ לא ריק ותקין
                if(result.getResultCode()== AppCompatActivity.RESULT_OK && result.getData()!= null){

                    // קבלת הכתובת הדיגיטלית
                    android.net.Uri selectedPdfUri= result.getData().getData();

                    // קבלת הרשאה לקריאת הקובץ
                    int takeFlags= Intent.FLAG_GRANT_READ_URI_PERMISSION;
                    getContentResolver().takePersistableUriPermission(selectedPdfUri,takeFlags);

                    currentPdfCords=selectedPdfUri.toString();



                }
            }
        });

        // כפתור הבחירה
        selectWords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent= new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");

                intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                pdfPickerLauncherword.launch(intent);
            }
        });


        selectCords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");

                intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                pdfPickerLauncherCords .launch(intent);
            }
        });




        addNewSong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(AddsongName.getText().toString().isEmpty()){
                    Toast.makeText(AddSong.this, " יש להזין שם", Toast.LENGTH_SHORT).show();
                }else{

                    SongDBS songDBS= new SongDBS();
                    songDBS.songName=AddsongName.getText().toString();
                    songDBS.musicianId= WelcomeActivity.currentMusician.id;
                    songDBS.wordsPdfUrl=currentPdfWord.toString();
                    songDBS.CordsPdfUrl=currentPdfCords.toString();


                    Thread addSong= new Thread(new Runnable() {
                        @Override
                        public void run() {
                            if(!songDao.isSongExistsByName(songDBS.songName,songDBS.musicianId)) {

                                songDao.InsertSong(songDBS);
                            }else{
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(AddSong.this, "השיר קיים" ,Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }
                    });
                    addSong.start();
                }

            }
        });

    }
}