package com.example.finalproject;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class EditingShow extends AppCompatActivity {

    EditText name;
    Button date;
    long addDate=0;
    Button changeButton;
    ShowDBS selectShow;
    Button timeButton;
    int SelecteTime;
    java.text.SimpleDateFormat dateFormat;
    Spinner placeEditing;
    ArrayAdapter<String> placeSpinnerAdapter;
    List<PlaceDBS> currentPlace;
    LiveData<List<PlaceDBS>> allPlaces;
    PlaceDBS selectedPlace;
    Spinner playListEditing;
    ArrayAdapter<String> PlayListSpinnerAdapter;
    List<PlayListDBS> currentPlayList;
    LiveData<List<PlayListDBS>> allPlayList;
    PlayListDBS selectedPlayList;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editing_show);
        name= findViewById(R.id.namePlaine);
        date=findViewById(R.id.dateButton);
        changeButton= findViewById(R.id.changeButton);
        timeButton= findViewById(R.id.timeButton);
        dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.getDefault());
        placeEditing = findViewById(R.id.placeEditing);
        playListEditing=findViewById(R.id.playListEditing);

        // ספינר מקומות
        placeSpinnerAdapter= new ArrayAdapter<>(EditingShow.this, android.R.layout.simple_spinner_item, new ArrayList<>());
        placeSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        placeEditing.setAdapter(placeSpinnerAdapter);
        //ספינר פליליסטים
        PlayListSpinnerAdapter= new ArrayAdapter<>(EditingShow.this, android.R.layout.simple_spinner_item, new ArrayList<>());
        PlayListSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        playListEditing.setAdapter(PlayListSpinnerAdapter);




        // קבלת ה DBS
        AppDBS appDBS= AppDBS.getDatabase(this);
        ShowDao showDao = appDBS.showDao();
        PlaceDao placeDao= appDBS.placeDao();
        allPlaces=placeDao.getAllPlaces(WelcomeActivity.currentMusician.id);
        PlayListDao playListDao=appDBS.playListDao();
        allPlayList=playListDao.getAllPlayList(WelcomeActivity.currentMusician.id);
        Intent getIntent= getIntent();


        Thread getSelectShow= new Thread(new Runnable() {
            @Override
            public void run() {

                selectShow= showDao.getShowById(getIntent.getIntExtra("id",0));




                // עדכון הכפתורים בתוך ה טרד לצורך וידוא קבלת נתונים
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // עדכון התאריך שהגיע מה משתמש

                        name.setText(selectShow.showName);
                        addDate = selectShow.date;
                        SelecteTime = selectShow.time;

                        date.setText(dateFormat.format(new java.util.Date(addDate)));

                        timeButton.setText(SelecteTime/60+":"+SelecteTime%60);

                    }
                });


            }
        });

        getSelectShow.start();



        // האזנה של בחירה של מיקום
        placeEditing.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                int selectedPlaceIndex = placeEditing.getSelectedItemPosition();
                selectedPlace=currentPlace.get(selectedPlaceIndex);


            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

                return;
            }
        });
        // האזנה לבחירה של פליליסט
        playListEditing.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                int selectedPlayListIndex=playListEditing.getSelectedItemPosition();
                selectedPlayList=currentPlayList.get(selectedPlayListIndex);

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

                return;
            }
        });



        // פתיחת יומן
        date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (selectShow != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTimeInMillis(selectShow.date);


                    int year = cal.get(Calendar.YEAR);
                    int month = cal.get(Calendar.MONTH);
                    int day = cal.get(Calendar.DAY_OF_MONTH);

                    DatePickerDialog datePickerDialog = new DatePickerDialog(EditingShow.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker datePicker, int selectedYear, int selectedMoth, int selectedDay) {

                            Calendar calendar = Calendar.getInstance();
                            calendar.set(selectedYear, selectedMoth, selectedDay);
                            addDate = calendar.getTimeInMillis();

                            date.setText(dateFormat.format(new java.util.Date(addDate)));

                        }
                    }, year, month, day);
                    datePickerDialog.show();

                }
            }
        });

        // ביצוע שינוי זמן
        timeButton. setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(selectShow == null) {
                return;
                }
                int  hour=selectShow.time/60;
                int  minute=selectShow.time%60;

                TimePickerDialog timePickerDialog = new TimePickerDialog(EditingShow.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                        SelecteTime= (hourSelect*60)+minuteSelect;

                        timeButton.setText(hourSelect+":"+minuteSelect);
                    }
                },hour,minute,true);


                timePickerDialog.show();
            }
        });

        // הכנסת המקומות לספינר
        allPlaces.observe(this, new Observer<List<PlaceDBS>>() {
            @Override
            public void onChanged(List<PlaceDBS> placeDBS) {
                if(placeDBS!= null){

                    currentPlace=placeDBS;

                    List<String> placesNames= new ArrayList<>();

                    for(PlaceDBS p: placeDBS){
                        placesNames.add(p.namePlace);


                    }

                    placeSpinnerAdapter.clear();
                    placeSpinnerAdapter.addAll(placesNames);
                    placeSpinnerAdapter.notifyDataSetChanged();




                }
            }
        });


        // הכנסת הפליליסטים לספינר
        allPlayList.observe(this, new Observer<List<PlayListDBS>>() {
            @Override
            public void onChanged(List<PlayListDBS> playListDBS) {
                if(playListDBS!= null){

                    currentPlayList=playListDBS;

                    List<String> playListNames= new ArrayList<>();
                    for (PlayListDBS p:playListDBS){

                        playListNames.add(p.playListName);
                    }
                    PlayListSpinnerAdapter.clear();
                    PlayListSpinnerAdapter.addAll(playListNames);
                    PlayListSpinnerAdapter.notifyDataSetChanged();



                }
            }
        });

        // ביצוע השינוי
        changeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                 selectShow.showName=name.getText().toString();;
                 selectShow.date=addDate;
                 selectShow.time=SelecteTime;
                 selectShow.placeId=selectedPlace.palceId;
                 selectShow.playListId=selectedPlayList.playListId;

                 Thread editingShow = new Thread(new Runnable() {
                     @Override
                     public void run() {
                         showDao.update(selectShow);
                     }
                 });
                editingShow.start();


            }
        });



    }
}