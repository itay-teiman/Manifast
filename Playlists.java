package com.example.finalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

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
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.PlayListAndSongDBS;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;
import com.example.finalproject.DBC.SongDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class Playlists extends AppCompatActivity {

    RecyclerView playListRc;
    PlayListAdapter playListAdapter;
    LiveData<List<PlayListDBS>> allPlayList;
    FloatingActionButton addPlayListActivity;
    EditText serachPlayList;
    MediatorLiveData<List<PlayListDBS>> searchPlayList= new MediatorLiveData<>();
    LiveData<List<PlayListDBS>> currentPlaytLists;
    BottomNavigationView bottomNavigationView;
    ImageView people_ic;
    EditText playListName;
    NavigationView navigation_view;
    DrawerLayout drawerLayout;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlists);


        playListRc=findViewById(R.id.playListRc);
        playListAdapter= new PlayListAdapter(new ArrayList<>(),this);
        playListRc.setAdapter(playListAdapter);
        playListRc.setLayoutManager(new LinearLayoutManager(this));
        addPlayListActivity=findViewById(R.id.editingPlayListName);
        serachPlayList=findViewById(R.id.serachPlayList);

        playListName=findViewById(R.id.playListName);

        MaterialToolbar materialToolbar=findViewById(R.id.materialToolbar);
        materialToolbar.setTitle("המוזיקה שלי"+ "                  "+ WelcomeActivity.currentMusician.name);
        people_ic=findViewById(R.id.people_ic);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);

        // קבלת הDBS
        AppDBS appDBS= AppDBS.getDatabase(this  );
        PlayListDao playListDao= appDBS.playListDao();
        SongDao songDao= appDBS.songDao();
        ShowDao showDao= appDBS.showDao();
        PlayListAndSongDAO playListAndSongDAO= appDBS.playListAndSongDAO();
        allPlayList=playListDao.getAllPlayList(WelcomeActivity.currentMusician.id);
        currentPlaytLists=allPlayList;
        CurrentUserDao currentUserDao= appDBS.currentUserDao();


        // האזנה ללחיצה על איקון התפריט

        materialToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                drawerLayout.openDrawer(GravityCompat.START);




            }
        });

        navigation_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {


                int itemId=menuItem.getItemId();
                if(itemId==R.id.PlaceManagement){

                    Intent place=new Intent(Playlists.this,Places.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.show){
                    Intent playlists=new Intent(Playlists.this,MenuActivity.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.statistics){

                    Intent statistics= new Intent(Playlists.this,Statistics.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.songes){
                    Intent song= new Intent(Playlists.this, Song.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(Playlists.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.logout){

                    AlertDialog.Builder builder= new AlertDialog.Builder(Playlists.this);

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
                                            Intent moveToLogIn= new Intent(Playlists.this,WelcomeActivity.class);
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




        people_ic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent who_am_I= new Intent(Playlists.this, How_Am_I.class);
                startActivity(who_am_I);
            }
        });












        addPlayListActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                AlertDialog.Builder builder= new AlertDialog.Builder(Playlists.this);

                View addaddPlayList= getLayoutInflater().inflate(R.layout.add_playlist_dialog,null);
                builder.setView(addaddPlayList );
                playListName=addaddPlayList.findViewById(R.id.playListName);


                builder.setPositiveButton("הוסף", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        PlayListDBS playListDBS= new PlayListDBS();
                        playListDBS.playListName=playListName.getText().toString();
                        playListDBS.musicianId=WelcomeActivity.currentMusician.id;

                        Thread addPlayList= new Thread(new Runnable() {
                            @Override
                            public void run() {
                                playListDao.insertPlayList(playListDBS);
                            }
                        });
                        addPlayList.start();

                    }
                });



                builder.setNegativeButton("ביטול", null);
                //  לקיחת שליטה על כפתור השמירה והחלטה מה קורה
                AlertDialog dialog = builder.create();
                dialog.show();
                Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                btnSave.setEnabled(false);

                TextWatcher watcher= new TextWatcher() {
                    @Override
                    public void afterTextChanged(Editable editable) {


                        boolean isReady= !playListName.getText().toString().trim().isEmpty();
                        btnSave.setEnabled(isReady);

                    }

                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }
                };
                playListName.addTextChangedListener(watcher);



//                Intent moveToAddPlayList= new Intent(Playlists.this,AddPlayList.class);
//                startActivity(moveToAddPlayList);
            }
        });



        searchPlayList.addSource(currentPlaytLists, new Observer<List<PlayListDBS>>() {
            @Override
            public void onChanged(List<PlayListDBS> playListDBS) {
                searchPlayList.setValue(playListDBS);
            }
        });




        serachPlayList.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if(currentPlaytLists!= null){

                    searchPlayList.removeSource(currentPlaytLists);
                }

                // קבלת הטקסט
                String query="%"+ charSequence+"%";

                currentPlaytLists=playListDao.getAllPlayListByNameAndId(query,WelcomeActivity.currentMusician.id);
                searchPlayList.addSource(currentPlaytLists, new Observer<List<PlayListDBS>>() {
                    @Override
                    public void onChanged(List<PlayListDBS> playListDBS) {

                        searchPlayList.setValue(playListDBS);

                    }
                });

            }
        });

        // ביצוע החיפוש
        searchPlayList.observe(this, new Observer<List<PlayListDBS>>() {
            @Override
            public void onChanged(List<PlayListDBS> playListDBS) {
                playListAdapter.setPlayLists(playListDBS);
            }
        });


        // מחיקה בעת החלקה

        ItemTouchHelper itemTouchHelper= new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {




                int itemPosition=viewHolder.getBindingAdapterPosition();
                AlertDialog.Builder builder= new AlertDialog.Builder(Playlists.this);

                View addShow= getLayoutInflater().inflate(R.layout.clear,null);
                builder.setView(addShow );



                builder.setPositiveButton("מחק", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        int playListPostion= viewHolder.getBindingAdapterPosition();
                        PlayListDBS playListDBS= playListAdapter.getPlayListByPostion(playListPostion);
                        PlayListAndSongDBS playListAndSongDBS= new PlayListAndSongDBS();
                        playListAndSongDBS.playListId=playListDBS.playListId;

                        Thread deletePlayList= new Thread(new Runnable() {
                            @Override
                            public void run() {

                                if(showDao.isPlayListExist(playListDBS.playListId)){

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(Playlists.this, "הפלייליסט נמצא בשימוש בהופעה ולא ניתן למחוק אותו", Toast.LENGTH_SHORT).show();
                                            // החזרה של הפריט לרשימה
                                            playListAdapter.notifyItemChanged(itemPosition);
                                        }
                                    });
                                }else {
                                    playListDao.deletePlayList(playListDBS);
                                }



                            }
                        });
                        deletePlayList.start();
                    }
                });




                builder.setNegativeButton("ביטול", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        playListAdapter.notifyItemChanged(itemPosition);
                    }
                });
                builder.create().show();



            }
        });
        itemTouchHelper.attachToRecyclerView(playListRc);


//        allPlayList.observe(this, new Observer<List<PlayListDBS>>() {
//            @Override
//            public void onChanged(List<PlayListDBS> playListDBS) {
//                if(playListDBS!=null) {
//                    playListAdapter.setPlayLists(playListDBS);
//
//                }
//
//
//            }
//        });





    }
}