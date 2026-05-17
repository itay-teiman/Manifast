package com.example.finalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDao;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.PlayListItemDAO;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.SongDBS;
import com.example.finalproject.DBC.SongDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class Song extends AppCompatActivity {

    RecyclerView songRc;
    SongAdapter songAdapter;
    LiveData<List<SongDBS>> allSongs;
    FloatingActionButton addSongActivity;
    EditText searchSong;

    MediatorLiveData<List<SongDBS>> searchSongMediator=new MediatorLiveData<>();
    LiveData<List<SongDBS>> currentSongs;
    BottomNavigationView bottomNavigationView;
    MaterialToolbar materialToolbar;
    ImageView people_ic;
    EditText dialogAddSongName;

    ShapeableImageView dialogImageWords;
    ShapeableImageView dialogImageChords;
    Button dialogSelectWords;
    Button dialogSelectChords;

    ActivityResultLauncher<Intent> pdfPickerLauncherword;
    String currentPdfWord=" ";
    ActivityResultLauncher<Intent> pdfPickerLauncherCords;
    String currentPdfCords=" ";

    NavigationView navigation_view;
    DrawerLayout drawerLayout;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_song);

        songRc = findViewById(R.id.songRc);
        addSongActivity = findViewById(R.id.addSongActivity);
        searchSong = findViewById(R.id.searchSong);

        songAdapter = new SongAdapter(new ArrayList<>());
        songRc.setAdapter(songAdapter);
        songRc.setLayoutManager(new LinearLayoutManager(this));

        materialToolbar=findViewById(R.id.materialToolbar);
        people_ic=findViewById(R.id.people_ic);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);




        materialToolbar.setTitle("ניהול שירים"+ "                  "+ WelcomeActivity.currentMusician.name);
        // האזנה ללחיצה על איקון התפריט
        people_ic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent who_am_I= new Intent(Song.this, How_Am_I.class);
                startActivity(who_am_I);
            }
        });


        // האזנה ללחיצה על איקון התפריט

        materialToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                drawerLayout.openDrawer(GravityCompat.START);


            }
        });
        // קבלת ה DBS
        AppDBS appDBS = AppDBS.getDatabase(this);
        SongDao songDao = appDBS.songDao();
        PlayListAndSongDAO playListAndSongDAO = appDBS.playListAndSongDAO();
        PlayListItemDAO playListItemDAO= appDBS.playListItemDAO();
        CurrentUserDao currentUserDao= appDBS.currentUserDao();
        allSongs = songDao.getAllSongs(WelcomeActivity.currentMusician.id);
        currentSongs=allSongs;

        // האזנה לתפריט
        navigation_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {


                int itemId=menuItem.getItemId();
                if(itemId==R.id.show){

                    Intent place=new Intent(Song.this,MenuActivity.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaceManagement){

                    Intent place=new Intent(Song.this,Places.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaylistManagement){
                    Intent playlists=new Intent(Song.this,Playlists.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.statistics){

                    Intent statistics= new Intent(Song.this,Statistics.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);

                }


                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(Song.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.logout){

                    AlertDialog.Builder builder= new AlertDialog.Builder(Song.this);

                    View logout= getLayoutInflater().inflate(R.layout.logout_dailog,null);
                    builder.setView(logout );

                    builder.setPositiveButton("התנתק", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {

                            Thread logout= new Thread(new Runnable() {
                                @Override
                                public void run() {

                                    currentUserDao.deleteAll();

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Intent moveToLogIn= new Intent(Song.this,WelcomeActivity.class);
                                            startActivity(moveToLogIn);

                                            finish();
                                        }
                                    });

                                }
                            });
                            logout.start();

                        }
                    });

                    builder.setNegativeButton("ביטול", null);
                    builder.create().show();
                }

                return false;
            }
        });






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







        // הוספת שיר

        addSongActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                AlertDialog.Builder builder= new AlertDialog.Builder(Song.this);

                View addSong= getLayoutInflater().inflate(R.layout.edit_song,null);
                builder.setView(addSong );
                currentPdfWord = "";
                currentPdfCords = "";

                dialogAddSongName=addSong.findViewById(R.id.dialogAddSongName);
                dialogImageWords=addSong.findViewById(R.id.dialogImageWords);
                dialogImageChords=addSong.findViewById(R.id.dialogImageChords);

                dialogImageWords.setImageResource(R.drawable.music_ic);
                dialogImageChords.setImageResource(R.drawable.music_ic);

                dialogImageWords.setPadding(30, 30, 30, 30);
                dialogImageChords.setPadding(30, 30, 30, 30);
                dialogImageWords.setImageResource(R.drawable.music_ic);
                dialogImageChords.setImageResource(R.drawable.music_ic);

                // כפתור הבחירה
                dialogImageWords.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        Intent intent= new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("image/*");
                        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        pdfPickerLauncherword.launch(intent);
                    }
                });


                dialogImageChords.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent= new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("image/*");
                        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        pdfPickerLauncherCords .launch(intent);
                    }
                });

                builder.setPositiveButton("שמור", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {





                        SongDBS songDBS= new SongDBS();
                        songDBS.songName=dialogAddSongName.getText().toString();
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
                                            Toast.makeText(Song.this, "השיר קיים" ,Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            }
                        });
                        addSong.start();







                    }
                });




                builder.setNegativeButton("ביטול", null);



                //  לקיחת שליטה על כפתור השמירה והחלטה מה קורה
                AlertDialog dialog = builder.create();
                dialog.show();
                Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                btnSave.setEnabled(false);

                TextWatcher watcher = new TextWatcher() {
                    @Override
                    public void afterTextChanged(Editable editable) {

                        boolean isReady= !dialogAddSongName.getText().toString().trim().isEmpty();
                        btnSave.setEnabled(isReady);
                    }

                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }
                };

                dialogAddSongName.addTextChangedListener(watcher);





            }
        });



        searchSongMediator.addSource(currentSongs, new Observer<List<SongDBS>>() {
            @Override
            public void onChanged(List<SongDBS> songDBS) {
                searchSongMediator.setValue(songDBS);
            }
        });

        // ביצוע חיפוש
        searchSong.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {



                if(currentSongs!=null){
                    searchSongMediator.removeSource(currentSongs);
                }

                String query="%"+charSequence.toString()+"%";

                currentSongs = songDao.getAllSongByName(query, WelcomeActivity.currentMusician.id);


                searchSongMediator.addSource(currentSongs, new Observer<List<SongDBS>>() {
                    @Override
                    public void onChanged(List<SongDBS> songDBS) {
                        searchSongMediator.setValue(songDBS);
                    }
                });

            }
        });


        // מחיקה בעת החלקה
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int songPosition = viewHolder.getBindingAdapterPosition();
                SongDBS songDBS = songAdapter.getSongByPosition(songPosition);

                int itemPosition=viewHolder.getBindingAdapterPosition();
                AlertDialog.Builder builder= new AlertDialog.Builder(Song.this);

                View daleteSong= getLayoutInflater().inflate(R.layout.clear,null);
                builder.setView(daleteSong );



                builder.setPositiveButton("מחק", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        Thread deleteSong = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                if (playListItemDAO.isSongExist(songDBS.songId, WelcomeActivity.currentMusician.id)) {

                                   runOnUiThread(new Runnable() {
                                       @Override
                                       public void run() {
                                           Toast.makeText(Song.this, "השיר נמצא בשימוש בתוך פלייליסט ולא ניתן למחיקה", Toast.LENGTH_SHORT).show();
                                           songAdapter.notifyItemChanged(songPosition);
                                       }
                                   });


                                } else {

                                    songDao.DeleteSong(songDBS);
                                }
                            }
                        });
                        deleteSong.start();

                    }
                });




                builder.setNegativeButton("ביטול", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        songAdapter.notifyItemChanged(itemPosition);
                    }
                });
                builder.create().show();


            }
        });
        itemTouchHelper.attachToRecyclerView(songRc);


        searchSongMediator.observe(this, new Observer<List<SongDBS>>() {
            @Override
            public void onChanged(List<SongDBS> songDBS) {
                songAdapter.setSongs(songDBS);
            }
        });

//
//        // הצגת השירים ב RC
//        allSongs.observe(this, new Observer<List<SongDBS>>() {
//            @Override
//            public void onChanged(List<SongDBS> songDBS) {
//                if (songDBS != null) {
//                    songAdapter.setSongs(songDBS);
//                }
//            }
//        });
    }
}