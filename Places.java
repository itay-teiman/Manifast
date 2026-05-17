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
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class Places extends AppCompatActivity {




    RecyclerView placeRc;
    PlaceAdapter placeAdapter;
    LiveData<List<PlaceDBS>> allPlaces;
    FloatingActionButton goToAddPlace;
    EditText serchPlace;
    MediatorLiveData<List<PlaceDBS>> searchPlace=new MediatorLiveData<>();
    LiveData<List<PlaceDBS>> currentPlace;
    BottomNavigationView bottomNavigationView;
    EditText dialogEditingPlaceName;
    EditText dialogEditingNumberOfPeople;
    EditText dialogEditingPrice;
    EditText dialogEditingTicketPrice;
    ImageView people_ic;
    NavigationView navigation_view;
    DrawerLayout drawerLayout;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_places);




        placeRc=findViewById(R.id.placeRc);
        placeAdapter = new PlaceAdapter(new ArrayList<>(),this);
        placeRc.setAdapter(placeAdapter);
        serchPlace=findViewById(R.id.serchPlace);
        goToAddPlace=findViewById(R.id.goToAddPlace);
        MaterialToolbar materialToolbar=findViewById(R.id.materialToolbar);
        materialToolbar.setTitle("ניהול מקומות"+ "                  "+ WelcomeActivity.currentMusician.name);
        people_ic=findViewById(R.id.people_ic);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);



        people_ic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent who_am_I= new Intent(Places.this, How_Am_I.class);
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




        // קבלת הdbs
        AppDBS appDBS= AppDBS.getDatabase(this);
        PlaceDao placeDao=appDBS.placeDao();
        ShowDao showDao= appDBS.showDao();
        CurrentUserDao currentUserDao= appDBS.currentUserDao();





        // האזנה לבחירה בתפריט
        navigation_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {


                int itemId=menuItem.getItemId();
                if(itemId==R.id.show){

                    Intent place=new Intent(Places.this,MenuActivity.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaylistManagement){
                    Intent playlists=new Intent(Places.this,Playlists.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.statistics){

                    Intent statistics= new Intent(Places.this,Statistics.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);

                }

                if(itemId==R.id.songes){
                    Intent song= new Intent(Places.this, Song.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(Places.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.logout){

                    AlertDialog.Builder builder= new AlertDialog.Builder(Places.this);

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
                                            Intent moveToLogIn= new Intent(Places.this,WelcomeActivity.class);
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






        goToAddPlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                // יצירת תכנון האלרט דיאלוג ותכנות מה קורה בכל כפתור
                AlertDialog.Builder builder= new AlertDialog.Builder(Places.this);
                View addPlace= getLayoutInflater().inflate(R.layout.edit_place_doalog,null);
                builder.setView(addPlace );
                dialogEditingPlaceName=addPlace.findViewById(R.id.dialogEditingPlaceName);
                dialogEditingNumberOfPeople=addPlace.findViewById(R.id.dialogEditingNumberOfPeople);
                dialogEditingPrice=addPlace.findViewById(R.id.dialogEditingPrice);
                dialogEditingTicketPrice=addPlace.findViewById(R.id.dialogEditingTicketPrice);

                builder.setPositiveButton("שמור", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {



                        PlaceDBS placeDBS= new PlaceDBS();
                        placeDBS.namePlace=dialogEditingPlaceName.getText().toString();
                        placeDBS.musicianId=WelcomeActivity.currentMusician.id;
                        placeDBS.numberOfPeople=Integer.parseInt(dialogEditingNumberOfPeople.getText().toString());
                        placeDBS.price=Integer.parseInt(dialogEditingPrice.getText().toString());
                        placeDBS.ticketPrice=Integer.parseInt(dialogEditingTicketPrice.getText().toString());
                        placeDBS.income= (Integer.parseInt(dialogEditingTicketPrice.getText().toString())*Integer.parseInt(dialogEditingNumberOfPeople.getText().toString()))-Integer.parseInt(dialogEditingPrice.getText().toString());




                        Thread addPlace= new Thread(new Runnable() {
                            @Override
                            public void run() {

                                placeDao.insertPlace(placeDBS);

                            }
                        });


                        addPlace.start();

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
                                if(!dialogEditingPlaceName.getText().toString().trim().isEmpty() && !dialogEditingNumberOfPeople.getText().toString().trim().isEmpty()
                                  && !dialogEditingPrice.getText().toString().trim().isEmpty() && !dialogEditingTicketPrice.getText().toString().trim().isEmpty() ){

                                    long numPeople = Long.parseLong(dialogEditingNumberOfPeople.getText().toString());
                                    long price = Long.parseLong(dialogEditingPrice.getText().toString());
                                    long ticketPrice = Long.parseLong(dialogEditingTicketPrice.getText().toString());

                                    if (numPeople > Integer.MAX_VALUE || price > Integer.MAX_VALUE || ticketPrice > Integer.MAX_VALUE){
                                        Toast.makeText(Places.this, "המספר שהוקלד גדול מדי!", Toast.LENGTH_SHORT).show();
                                        btnSave.setEnabled(false);
                                    }else{
                                        btnSave.setEnabled(true);
                                    }

                                }






                    }

                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }
                };



                dialogEditingPlaceName.addTextChangedListener(watcher);
                dialogEditingNumberOfPeople.addTextChangedListener(watcher);
                dialogEditingPrice.addTextChangedListener(watcher);
                dialogEditingTicketPrice.addTextChangedListener(watcher);








//                Intent moveToaddPlace=new Intent(Places.this,AddPlace.class);
//                startActivity(moveToaddPlace);
            }
        });


        placeRc.setLayoutManager(new LinearLayoutManager(this));



        allPlaces=placeDao.getAllPlaces(WelcomeActivity.currentMusician.id);

        currentPlace=allPlaces;
        //הכנסת כל המקומות
        searchPlace.addSource(currentPlace, new Observer<List<PlaceDBS>>() {
            @Override
            public void onChanged(List<PlaceDBS> placeDBS) {
                searchPlace.setValue(placeDBS);
            }
        });

        // ביצוע החיפוש
        searchPlace.observe(this, new Observer<List<PlaceDBS>>() {
            @Override
            public void onChanged(List<PlaceDBS> placeDBS) {
                placeAdapter.setPlaces(placeDBS);
            }
        });

        serchPlace.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if(currentPlace!=null){
                    searchPlace.removeSource(currentPlace);
                }
                // קבלת הטקסט
                String query="%" + charSequence.toString() + "%";

                currentPlace=placeDao.getAllPlaceByNameAndId(WelcomeActivity.currentMusician.id,query);
                searchPlace.addSource(currentPlace, new Observer<List<PlaceDBS>>() {
                    @Override
                    public void onChanged(List<PlaceDBS> placeDBS) {
                        searchPlace.setValue(placeDBS);
                    }
                });

            }
        });




        // מחיקה בעת החלקה
        // 0 מציין שלא ניתן לגרור את הרכיב
        ItemTouchHelper itemTouchHelper= new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int placePostion=viewHolder.getBindingAdapterPosition();
                PlaceDBS placeDBS= placeAdapter.getPlace(placePostion);

                int itemPosition=viewHolder.getBindingAdapterPosition();

                AlertDialog.Builder builder= new AlertDialog.Builder(Places.this);

                View daletePlace= getLayoutInflater().inflate(R.layout.clear,null);
                builder.setView(daletePlace );

                builder.setPositiveButton("מחק", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        Thread delete= new Thread(new Runnable() {
                            @Override
                            public void run() {
                                if(showDao.isPlaceInUse(placeDBS.palceId)== true){

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(Places.this, "המקום נמצא בשימוש"  ,Toast.LENGTH_SHORT).show();
                                            // החזרת הפריט ואי מחיקתו
                                            placeAdapter.notifyItemChanged(placePostion);
                                        }
                                    });


                                }else {



                                    placeDao.deletePlace(placeDBS);


                                }

                            }
                        });
                        delete.start();

                    }
                });




                builder.setNegativeButton("ביטול", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        placeAdapter.notifyItemChanged(itemPosition);
                    }
                });
                builder.create().show();





            }
        });
        itemTouchHelper.attachToRecyclerView(placeRc);



//
//        // הצגת הנתונים ב rc
//        allPlaces.observe(this, new Observer<List<PlaceDBS>>() {
//            @Override
//            public void onChanged(List<PlaceDBS> placeDBS) {
//                if(placeDBS!=null){
//
//
//                    placeAdapter.setPlaces(placeDBS);
//                }
//
//            }
//        });



    }
}