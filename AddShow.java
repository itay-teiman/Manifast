package com.example.finalproject;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;

import java.lang.ref.Cleaner;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddShow extends AppCompatActivity {


    EditText showName;
    Button timeToAdd;
    long addDate=0;
    Button date;
    int SelecteTime=0;


    static LiveData<List<ShowDBS>>  allShows;
    Spinner placesSpinner;
    Spinner PlayListSpinner;

    Button add;
    List<PlaceDBS> placeList = new ArrayList<>();
    List<String> placeNames = new ArrayList<>();
    int selectedPlaceId = 0;
   ArrayAdapter<String> PlayListArrayAdapter;
   List <PlayListDBS> currentPlayList;
   int selectedPlayListId=0;

    private void  updateSpinner(){

        ArrayAdapter<String> adapter= new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,placeNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        placesSpinner.setAdapter(adapter);


    }

    private void updateSpinnerPlaylist() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_show);
        add= findViewById(R.id.Add);
        showName=findViewById(R.id.showName);
        timeToAdd=findViewById(R.id.timeToAdd);
        date=findViewById(R.id.date);
        placesSpinner= findViewById(R.id.placesSpinner);
        PlayListSpinner=findViewById(R.id.PlayListSpinner);


        PlayListArrayAdapter= new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,new ArrayList<>());
        PlayListArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        PlayListSpinner.setAdapter(PlayListArrayAdapter);







        date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Calendar c= Calendar.getInstance();
                int  year= c.get(Calendar.YEAR);
                int month=c.get(Calendar.MONTH);
                int day= c.get(c.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog= new DatePickerDialog(AddShow.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int selectedYear, int selectedMoth, int selectedDay) {
                        Calendar calendar=Calendar.getInstance();
                        calendar.set(selectedYear,selectedMoth,selectedDay);
                        addDate=calendar.getTimeInMillis();

                        // יש לשים פלוס אחד כי החודשים באנדרויד הם מ 0 עד 11
                        date.setText(selectedDay+"/"+(selectedMoth+1)+"/"+selectedYear);
                    }
                }, year,month,day);

                datePickerDialog.show();

            }
        });

        // בחירת דקות
        timeToAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


              int  hour=0;
             int  minute=0;

                TimePickerDialog timePickerDialog = new TimePickerDialog(AddShow.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                        SelecteTime= (hourSelect*60)+minuteSelect;
                        timeToAdd.setText(String.format("%02d:%02d", hourSelect, minuteSelect));
                    }
                },hour,minute,true);


                timePickerDialog.show();








            }

        });






        // קבלת ה dbs

        AppDBS appDBS=AppDBS.getDatabase(this);
        ShowDao showDao= appDBS.showDao();
        PlaceDao placeDao= appDBS.placeDao();
        PlayListDao playListDao = appDBS.playListDao();
        allShows=showDao.getAllShow(WelcomeActivity.currentMusician.id);





        // קבלת כל המקומות של המשתמש
        placeDao.getAllPlaces(WelcomeActivity.currentMusician.id).observe(this, new Observer<List<PlaceDBS>>() {
            @Override
            public void onChanged(List<PlaceDBS> placeDBS) {

                if(placeDBS!=null){
                    placeList=placeDBS;

                    placeNames.clear();

                    for(PlaceDBS p: placeDBS){

                        placeNames.add(p.namePlace);
                    }

                    updateSpinner();

                }

            }
        });










        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                
                
                if(showName.getText().isEmpty()){
                    Toast.makeText(AddShow.this,"יש למלא שם" ,Toast.LENGTH_SHORT).show();
                } else if (addDate==0) {
                    Toast.makeText(AddShow.this,"יש למלא תאריך" ,Toast.LENGTH_SHORT).show();
                }else if(selectedPlaceId==0){
                    Toast.makeText(AddShow.this,"יש לבחור מקום" ,Toast.LENGTH_SHORT).show();
                }else if(selectedPlayListId==0){
                    Toast.makeText(AddShow.this,"יש לבחור פליליסט" ,Toast.LENGTH_SHORT).show();
                }else {
                    ShowDBS showDBS = new ShowDBS();

                    showDBS.showName = showName.getText().toString();
                    showDBS.musicianId = WelcomeActivity.currentMusician.id;
                    showDBS.date=addDate;
                    showDBS.time=SelecteTime;
                    showDBS.placeId=selectedPlaceId;
                    showDBS.playListId=selectedPlayListId;


                    Thread add = new Thread(new Runnable() {
                        @Override
                        public void run() {
                            showDao.insertShow(showDBS);
                        }
                    });

                    add.start();

                }




            }
        });


        playListDao.getAllPlayList(WelcomeActivity.currentMusician.id).observe(this, new Observer<List<PlayListDBS>>() {
            @Override
            public void onChanged(List<PlayListDBS> playListDBS) {
                currentPlayList=playListDBS;
                List<String> name=new ArrayList<>();
                
                for(PlayListDBS p: playListDBS){
                    name.add(p.playListName);

                }
                PlayListArrayAdapter.clear();
                PlayListArrayAdapter.addAll(name);
                PlayListArrayAdapter.notifyDataSetChanged();

            }
        });

        // הכנסת המקומות לשיוך הופעה

        placesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                if(placeList!= null && !placeList.isEmpty()){
                    selectedPlaceId= placeList.get(position).palceId;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedPlaceId = 0;
            }
        });

        // הכנסת פליליסט להופעה
        PlayListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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





    }
}