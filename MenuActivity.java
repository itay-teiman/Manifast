package com.example.finalproject;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AlertDialog;
import androidx.core.util.Pair;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import com.example.finalproject.DBC.MusicianDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;
import com.example.finalproject.DBC.TextDBS;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MenuActivity extends AppCompatActivity {



    MaterialToolbar materialToolbar;
    FloatingActionButton addButon;
    RecyclerView shows;
    ShowAdapter showAdapter;
    LiveData<List<ShowDBS>> allShow;
    Spinner spinner ;
    EditText search;
    MediatorLiveData<List<ShowDBS>> searchShow;
    LiveData<List<ShowDBS>>  currnetShow;
    Long dateStart;
    Long dateEnd;
    int selecteTime;
   BottomNavigationView bottomNavigationView;
   EditText dialogShowName;
   Button dialogDate;
   Button dialogTime;
   Long addDate;


   ImageView people_ic;

   Spinner dialogPlacesSpinner;

   ArrayAdapter<String> placesAdapter;
    List<PlaceDBS> placeList = new ArrayList<>();
    Button dialogNotificationTime;

    ArrayAdapter<String> playListAdapter;
    List<PlayListDBS> currentPlayList = new ArrayList<>(); // שנה מ-PlaceDBS ל-PlayListDBS
    int selectedPlaceId;
    int notificationTime;

    Spinner dialogPlayListSpinner;
    int selectedPlayListId;

    NavigationView navigation_view;
    DrawerLayout drawerLayout;

    public void RunSearch() {
        String plain = search.getText().toString().trim();
        String type = spinner.getSelectedItem().toString().trim();
        ShowDao showDao = AppDBS.getDatabase(this).showDao();


        if (currnetShow != null) {

            searchShow.removeSource(currnetShow);
        }


        if(type.equals("בחר אופציית חיפוש")){

            Toast.makeText(MenuActivity.this,"יש לבחור אופציית חיפוש"  , Toast.LENGTH_SHORT).show();
            //
            search.setShowSoftInputOnFocus(false);
            search.setCursorVisible(false);



        }else{
            search.setShowSoftInputOnFocus(true);
            search.setCursorVisible(true);

        }


        if (type.equals("תאריך")) {
            if (dateStart != null && dateEnd != null) {
                currnetShow = showDao.getAllShowsbyDateRangeAndId(dateStart, dateEnd, WelcomeActivity.currentMusician.id);
            }
            else
            {
                currnetShow = showDao.getAllShow(WelcomeActivity.currentMusician.id);
            }
        } else if (type.equals("זמן")){

            if(selecteTime!=0){

                currnetShow=showDao.getAllShowsbyIdAndTime(selecteTime,WelcomeActivity.currentMusician.id);

            }else{
                currnetShow = showDao.getAllShow(WelcomeActivity.currentMusician.id);
            }

        }else if (!plain.isEmpty()) {

                if (type.equals("שם")) {
                    currnetShow = showDao.getAllShowsbyIdAndName(plain, WelcomeActivity.currentMusician.id);
                }

        }else{
            currnetShow = showDao.getAllShow(WelcomeActivity.currentMusician.id);
        }



            searchShow.addSource(currnetShow, new Observer<List<ShowDBS>>() {
                @Override
                public void onChanged(List<ShowDBS> showDBS) {

                    searchShow.setValue(showDBS);
                }
            });



    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        search=findViewById(R.id.search);
        materialToolbar=findViewById(R.id.materialToolbar);
        addButon=findViewById(R.id.addButon);
        shows=findViewById(R.id.Shows);
        showAdapter=new ShowAdapter(new ArrayList<>(), MenuActivity.this);
        shows.setAdapter(showAdapter);
        spinner = findViewById(R.id.spinner);
        searchShow = new MediatorLiveData<List<ShowDBS>>();
        MaterialToolbar materialToolbar=findViewById(R.id.materialToolbar);
//        bottomNavigationView=findViewById(R.id.bottomNavigationView);
//        bottomNavigationView.setSelectedItemId(R.id.show);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);









        people_ic=findViewById(R.id.people_ic);



        people_ic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent who_am_I= new Intent(MenuActivity.this, How_Am_I.class);
                startActivity(who_am_I);
            }
        });




        shows.setLayoutManager(new LinearLayoutManager(this));

        materialToolbar.setTitle("ניהול הופעות"+ "                  "+ WelcomeActivity.currentMusician.name);





        AppDBS appDBS= AppDBS.getDatabase(this);
        ShowDao showDao= appDBS.showDao();
        PlaceDao placeDao=appDBS.placeDao();
        PlayListDao playListDao=appDBS.playListDao();
        CurrentUserDao currentUserDao = appDBS.currentUserDao();
        allShow=showDao.getAllShow(WelcomeActivity.currentMusician.id);

        // הכנסת האופציות לספינר
        List<String> options= new ArrayList<>();


        options.add("בחר אופציית חיפוש");
        options.add("זמן");
        options.add("תאריך");
        options.add("שם");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);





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

                    Intent place=new Intent(MenuActivity.this,Places.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaylistManagement){
                    Intent playlists=new Intent(MenuActivity.this,Playlists.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.statistics){

                    Intent statistics= new Intent(MenuActivity.this,Statistics.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.show){

                    return  false;
                }
                if(itemId==R.id.songes){
                    Intent song= new Intent(MenuActivity.this, Song.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(MenuActivity.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.logout){

                    AlertDialog.Builder builder= new AlertDialog.Builder(MenuActivity.this);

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
                                            Intent moveToLogIn= new Intent(MenuActivity.this,WelcomeActivity.class);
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

        addButon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // איפוס הבחירה על מנת ליצור הופעה חדשה
                addDate = 0L;
                selecteTime = 0;
                selectedPlaceId = 0;
                selectedPlayListId = 0;


                AlertDialog.Builder builder= new AlertDialog.Builder(MenuActivity.this);

                View addShow= getLayoutInflater().inflate(R.layout.edit_show_dialog,null);
                builder.setView(addShow );
                dialogNotificationTime=addShow.findViewById(R.id.dialogNotificationTime);


                dialogShowName=addShow.findViewById(R.id.dialogShowName);
                dialogDate=addShow.findViewById(R.id.dialogDate);
                dialogTime=addShow.findViewById(R.id.dialogTime);
                dialogPlacesSpinner=addShow.findViewById(R.id.dialogPlacesSpinner);
                dialogPlayListSpinner=addShow.findViewById(R.id.dialogPlayListSpinner);

                placesAdapter= new ArrayAdapter<>(MenuActivity.this, android.R.layout.simple_spinner_item,new ArrayList<>());
                placesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                dialogPlacesSpinner.setAdapter(placesAdapter);

                playListAdapter= new ArrayAdapter<>(MenuActivity.this, android.R.layout.simple_spinner_item,new ArrayList<>());
                playListAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                dialogPlayListSpinner.setAdapter(playListAdapter);





                // זמן
                dialogTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {


                        int  hour=0;
                        int  minute=0;

                        TimePickerDialog timePickerDialog = new TimePickerDialog(MenuActivity.this, new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                                selecteTime= (hourSelect*60)+minuteSelect;
                                dialogTime.setText(String.format("%02d:%02d", hourSelect, minuteSelect));
                            }
                        },hour,minute,true);


                        timePickerDialog.show();








                    }

                });

                // הגדרת זמן התראה
                dialogNotificationTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int  hour=0;
                        int  minute=0;

                        TimePickerDialog timePickerDialog = new TimePickerDialog(MenuActivity.this, new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                                notificationTime = (hourSelect*60)+minuteSelect;
                                dialogNotificationTime.setText(String.format("%02d:%02d", hourSelect, minuteSelect));
                            }
                        },hour,minute,true);


                        timePickerDialog.show();
                    }
                });

                placeDao.getAllPlaces(WelcomeActivity.currentMusician.id).observe(MenuActivity.this, new Observer<List<PlaceDBS>>() {
                    @Override
                    public void onChanged(List<PlaceDBS> placeDBSList) {
                        if (placeDBSList != null) {
                            placeList = placeDBSList;
                            List<String> placeNames = new ArrayList<>();
                            for (PlaceDBS place : placeDBSList) {
                                placeNames.add(place.namePlace);
                            }
                            placesAdapter.clear();
                            placesAdapter.addAll(placeNames);
                            placesAdapter.notifyDataSetChanged();
                        }
                    }
                });


                // תאריך
                dialogDate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        Calendar c= Calendar.getInstance();
                        int  year= c.get(Calendar.YEAR);
                        int month=c.get(Calendar.MONTH);
                        int day= c.get(c.DAY_OF_MONTH);

                        DatePickerDialog datePickerDialog= new DatePickerDialog(MenuActivity.this, new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int selectedYear, int selectedMoth, int selectedDay) {
                                Calendar calendar=Calendar.getInstance();
                                calendar.set(selectedYear,selectedMoth,selectedDay);
                                addDate=calendar.getTimeInMillis();

                                // יש לשים פלוס אחד כי החודשים באנדרויד הם מ 0 עד 11
                                dialogDate.setText(selectedDay+"/"+(selectedMoth+1)+"/"+selectedYear);
                            }
                        }, year,month,day);

                        datePickerDialog.show();

                    }
                });

                playListDao.getAllPlayList(WelcomeActivity.currentMusician.id).observe(MenuActivity.this, new Observer<List<PlayListDBS>>() {
                    @Override
                    public void onChanged(List<PlayListDBS> playListDBSList) {
                        if (playListDBSList != null) {
                            currentPlayList = playListDBSList;
                            List<String> playlistNames = new ArrayList<>();
                            for (PlayListDBS playlist : playListDBSList) {
                                playlistNames.add(playlist.playListName);
                            }
                            playListAdapter.clear();
                            playListAdapter.addAll(playlistNames);
                            playListAdapter.notifyDataSetChanged();
                        }
                    }
                });

                dialogPlacesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                        if( placeList!= null && !placeList.isEmpty()){
                            selectedPlaceId= placeList.get(position).palceId;
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedPlaceId = 0;
                    }
                });


                // הכנסת פליליסט להופעה
                dialogPlayListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if(currentPlayList!=null){
                            selectedPlayListId=currentPlayList.get(position).playListId;
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedPlayListId=0;
                    }
                });





                builder.setPositiveButton("שמור", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {


                        String name=dialogShowName.getText().toString();



                            ShowDBS showDBS= new ShowDBS();
                            showDBS.showName=name;
                            showDBS.date=addDate;
                            showDBS.time=selecteTime;
                            showDBS.musicianId=WelcomeActivity.currentMusician.id;
                            showDBS.placeId=selectedPlaceId;
                            showDBS.playListId=selectedPlayListId;
                            showDBS.notificationTime=notificationTime;



                            Thread add = new Thread(new Runnable() {
                                @Override
                                public void run() {

                                    showDao.insertShow(showDBS);

                                    int newShowId = showDao.getResentId(WelcomeActivity.currentMusician.id);


                                    // מגדיר את תאריך ההתראה
                                    Calendar calendar = Calendar.getInstance();
                                    calendar.setTimeInMillis(addDate);

                                    int hours = notificationTime / 60;
                                    int minutes = notificationTime % 60;

                                    calendar.set(Calendar.HOUR_OF_DAY, hours);
                                    calendar.set(Calendar.MINUTE, minutes);
                                    calendar.set(Calendar.SECOND, 0);
                                    calendar.set(Calendar.MILLISECOND, 0);


                                    if (calendar.getTimeInMillis() > System.currentTimeMillis()) {

                                        // העברת שם ההופעה להתראה
                                        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                                        Intent intent = new Intent(MenuActivity.this, MyBroadcastReceiver.class);
                                        intent.putExtra("SHOW_NAME", name);
                                        intent.putExtra("ID", newShowId);



                                        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                                                MenuActivity.this,
                                                newShowId ,
                                                intent,
                                                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT

                                        );

                                        if (alarmManager != null) {

                                            // בדיקה איזו גרסת אנדרויד קיימת אם שש ומעלה או לא
                                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                                            } else {
                                                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                                            }
                                        }
                                    }
                                }
                            });

                            add.start();

















                    }
                });


                builder.setNegativeButton("ביטול", null);

                AlertDialog dialog = builder.create();
                dialog.show();
                Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                btnSave.setEnabled(false);

                TextWatcher watcher= new TextWatcher() {
                    @Override
                    public void afterTextChanged(Editable editable) {
                        boolean isReady = !dialogShowName.getText().toString().trim().isEmpty() &&
                                !dialogDate.getText().toString().trim().isEmpty() && !dialogTime.getText().toString().trim().isEmpty();
                        btnSave.setEnabled(isReady);
                    }

                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }
                };
                dialogShowName.addTextChangedListener(watcher);
                dialogDate.addTextChangedListener(watcher);
                dialogTime.addTextChangedListener(watcher);



//                Intent addShow=new Intent(MenuActivity.this,AddShow.class);
//                startActivity(addShow);


            }
        });


        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
                RunSearch();
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });



        // חיפוש בעת בחירת פריט
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                RunSearch();

                if(spinner.getSelectedItem().equals("תאריך")){
                    search.setFocusable(false);
                    search.setCursorVisible(false);
                    search.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            MaterialDatePicker<Pair<Long,Long>> datePicker= MaterialDatePicker.Builder.dateRangePicker().setTitleText("בחר טווח תאריכים").build();
                            datePicker.show(getSupportFragmentManager(),"DATE_RANGE");

                            datePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener<Pair<Long, Long>>() {
                                @Override
                                public void onPositiveButtonClick(Pair<Long, Long> selection) {
                                    dateStart= selection.first;
                                    dateEnd= selection.second;
                                    RunSearch();
                                }

                            });

                        }
                    });
                }else if(spinner.getSelectedItem().equals("זמן")){
                    search.setFocusable(false);
                    search.setCursorVisible(false);
                    search.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            int  hour=0;
                            int  minute=0;

                            TimePickerDialog timePickerDialog = new TimePickerDialog(MenuActivity.this, new TimePickerDialog.OnTimeSetListener() {
                                @Override
                                public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                                    selecteTime= (hourSelect*60)+minuteSelect;
                                    RunSearch();
                                }
                            },hour,minute,true);


                            timePickerDialog.show();

                        }
                    });

                }else{
                    search.setOnClickListener(null);
                    search.setFocusable(true);
                    search.setFocusableInTouchMode(true);
                    search.setCursorVisible(true);
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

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
                AlertDialog.Builder builder= new AlertDialog.Builder(MenuActivity.this);

                View addShow= getLayoutInflater().inflate(R.layout.clear,null);
                builder.setView(addShow );



                builder.setPositiveButton("מחק", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {


                        ShowDBS showDBS= showAdapter.getShow(itemPosition);

                        Thread deleteShow= new Thread(new Runnable() {
                            @Override
                            public void run() {
                                showDao.deleteShow(showDBS);
                            }
                        });

                        deleteShow.start();
                    }
                });




                builder.setNegativeButton("ביטול", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        showAdapter.notifyItemChanged(itemPosition);
                    }
                });
                builder.create().show();
            }
        });


        itemTouchHelper.attachToRecyclerView(shows);








        // הצגת הנתונים ב RC
        searchShow.observe(this, new Observer<List<ShowDBS>>() {
            @Override
            public void onChanged(List<ShowDBS> showDBS) {

                showAdapter.setShow(showDBS);
            }
        });



        // הצגת הנתונים בRC
//
//        allShow.observe(this, new Observer<List<ShowDBS>>() {
//            @Override
//            public void onChanged(List<ShowDBS> showDBS) {
//                if(showDBS!=null){
//                    showAdapter.setShow(showDBS);
//                }
//
//            }
//        });






        RunSearch();









    }
}