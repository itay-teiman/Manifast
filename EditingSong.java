package com.example.finalproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.SongDBS;
import com.example.finalproject.DBC.SongDao;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;

public class EditingSong extends AppCompatActivity {



    Button EditSong;
    ActivityResultLauncher<Intent> pdfPickerLauncherword;
    String currentPdfWord=" ";
    ActivityResultLauncher<Intent> pdfPickerLauncherCords;
    String currentPdfCords=" ";
    LiveData<List<SongDBS>> allSongs;
    EditText renameSong;


    SongDBS selectedSong;

    ShapeableImageView editImageWords;
    ShapeableImageView editImageChords;
    TextView editWords;
    TextView editCords;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editing_song);
        renameSong=findViewById(R.id.renameSong);
        EditSong=findViewById(R.id.EditSong);
        editImageWords=findViewById(R.id.editImageWords);
        editImageChords=findViewById(R.id.editImageChords);
        editWords=findViewById(R.id.editWords);
        editCords=findViewById(R.id.editCords);


        // קבלת ה DBS
        AppDBS appDBS= AppDBS.getDatabase(this);
        SongDao songDao=appDBS.songDao();
        PlayListAndSongDAO playListAndSongDAO= appDBS.playListAndSongDAO();
        allSongs=songDao.getAllSongs(WelcomeActivity.currentMusician.id);
        int idFromIntent = getIntent().getIntExtra("id", 0);

        // קבלת השיר הנבחר
        Thread getSelectedSong= new Thread(new Runnable() {
            @Override

            public void run() {
                selectedSong=songDao.getSongByIdAndMusicianId(idFromIntent,WelcomeActivity.currentMusician.id);


                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        renameSong.setText(selectedSong.songName);
                        currentPdfWord = selectedSong.wordsPdfUrl;
                        currentPdfCords = selectedSong.CordsPdfUrl;



                        if (selectedSong.wordsPdfUrl != null && !selectedSong.wordsPdfUrl.trim().isEmpty()) {
                            // הצגת התמונות המילים
                            Uri chordsUri = Uri.parse(selectedSong.wordsPdfUrl);
                            editImageWords.setImageURI(chordsUri);
                            editImageWords.setPadding(0, 0, 0, 0);
                            editImageWords.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        } else {
                            editImageWords.setImageResource(R.drawable.music_ic);
                            editImageWords.setPadding(30, 30, 30, 30);
                        }




                        // . הצגת תמונת האקורדים
                        if (selectedSong.CordsPdfUrl != null && !selectedSong.CordsPdfUrl.trim().isEmpty()) {
                            Uri chordsUri = Uri.parse(selectedSong.CordsPdfUrl);
                            editImageChords.setImageURI(chordsUri);
                            editImageChords.setPadding(0, 0, 0, 0);
                            editImageChords.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        } else {
                            editImageChords.setImageResource(R.drawable.music_ic);
                            editImageChords.setPadding(30, 30, 30, 30);
                        }
                    }
                });

            }
        });
        getSelectedSong.start();





                // המתנה לקבלת הקובץ ותכנות מה קורה אחר כך
        pdfPickerLauncherword=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {

                // בדיקה שהקובץ לא ריק והוא תקין
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // שמירת כתובת התמונה
                    Uri selectedUri = result.getData().getData();

                    // שמירת הרשאה קבועה להצגה וגישה
                    getContentResolver().takePersistableUriPermission(selectedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    // שמירת הכתובת במשתנה הגלובלי על מנת לעדכן את מסד הנתונים
                    currentPdfWord = selectedUri.toString();

                    // הצגת התמונה
                    editImageWords.setImageURI(selectedUri);
                    editImageWords.setPadding(0, 0, 0, 0);
                    editImageWords.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }

            }
        });
        pdfPickerLauncherCords= registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                // כאן כותבים מה קורה אם הקובץ שקורה

                // בדיקה האם המתשתמש באמת בחר קובץ והאם הקובץ לא ריק ותקין
                if(result.getResultCode()== AppCompatActivity.RESULT_OK && result.getData()!= null){

                    Uri selectedUri = result.getData().getData();
                    // שמירת הרשאה קבועה להצגה וגישה
                    getContentResolver().takePersistableUriPermission(selectedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    // שמירת הכתובת במשתנה הגלובלי על מנת לעדכן את מסד הנתונים
                    currentPdfCords = selectedUri.toString();


                    // הצגת התמונה
                    editImageChords.setImageURI(selectedUri);
                    editImageChords.setPadding(0, 0, 0, 0);
                    editImageChords.setScaleType(ImageView.ScaleType.CENTER_CROP);




                }
            }
        });





        // בחירת מילים לשינוי
        editWords.setOnClickListener(new View.OnClickListener() {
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

        // בחירת אקורדים לשינוי
        editCords.setOnClickListener(new View.OnClickListener() {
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














        // עריכה
        EditSong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                selectedSong.wordsPdfUrl=currentPdfWord;
                selectedSong.CordsPdfUrl=currentPdfCords;
                selectedSong.songName=renameSong.getText().toString();

                Thread EditSong= new Thread(new Runnable() {
                    @Override
                    public void run() {
                        songDao.updateSong(selectedSong);



                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(EditingSong.this, "השיר עודכן בהצלחה", Toast.LENGTH_SHORT).show();

                                finish();
                            }
                        });
                    }

                });
                EditSong.start();



            }



        });









    }
}