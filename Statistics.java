package com.example.finalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDao;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class Statistics extends AppCompatActivity {

    LiveData<List<ShowDBS>> allShows;
    LiveData<List<PlaceDBS>> allPlaces;
    int sumShowTime;
    TextView countShowTimePlain;
    TextView avargePlain;
    TextView avgPlacePricePlain;
    TextView all_Income_Plain;
    TextView avg_Income_Plain;
    TextView numberOfShowWithSelctedStarPlain;
    TextView avgStarPlain;
    int counterAvg=0;
    int countNumberOfPlace;
    int amountPriceOfPlaces;
    double sumStar;

    double amountIncome;
    Spinner SelectStar;
    ImageView people_ic;
    NavigationView navigation_view;
    DrawerLayout drawerLayout;

    public  int getNimberOfPlacesWithSelectedStar(List<ShowDBS> Showes, double selctedStar ){
        int contShowes=0;
        for(ShowDBS showDBS: Showes){
            if(showDBS.rating==selctedStar){
                contShowes++;
            }
        }
        return contShowes;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        countShowTimePlain=findViewById(R.id.countShowTimePlain);
        avargePlain=findViewById(R.id.avargePlain);
        avgPlacePricePlain=findViewById(R.id.avgPlacePricePlain);
        all_Income_Plain=findViewById(R.id.all_Income_Plain);
        avg_Income_Plain=findViewById(R.id.avg_Income_Plain);
        SelectStar=findViewById(R.id.SelectStar);
        numberOfShowWithSelctedStarPlain=findViewById(R.id.numberOfShowWithSelctedStarPlain);
        avgStarPlain=findViewById(R.id.avgStarPlain);
        MaterialToolbar materialToolbar=findViewById(R.id.materialToolbar);
        materialToolbar.setTitle("סטטיסטיקות"+ "                  "+ WelcomeActivity.currentMusician.name);
        people_ic=findViewById(R.id.people_ic);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);

        materialToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        AppDBS appDBS= AppDBS.getDatabase(Statistics.this);
        ShowDao showDao= appDBS.showDao();
        allShows=showDao.getAllShow(WelcomeActivity.currentMusician.id);
        PlaceDao placeDao= appDBS.placeDao();
        allPlaces=placeDao.getAllPlaces(WelcomeActivity.currentMusician.id);
        CurrentUserDao currentUserDao= appDBS.currentUserDao();

        navigation_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                int itemId=menuItem.getItemId();
                if(itemId==R.id.PlaceManagement){
                    Intent place=new Intent(Statistics.this,Places.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);
                }
                if(itemId==R.id.PlaylistManagement){
                    Intent playlists=new Intent(Statistics.this,Playlists.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);
                }
                if(itemId==R.id.show){
                    Intent statistics= new Intent(Statistics.this,MenuActivity.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);
                }
                if(itemId==R.id.songes){
                    Intent song= new Intent(Statistics.this, Song.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }
                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(Statistics.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }
                if(itemId==R.id.logout) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(Statistics.this);
                    View logoutView = getLayoutInflater().inflate(R.layout.logout_dailog, null);
                    builder.setView(logoutView);
                    builder.setPositiveButton("התנתק", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Thread logout = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    currentUserDao.deleteAll();
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Intent moveToLogIn = new Intent(Statistics.this, WelcomeActivity.class);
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
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        people_ic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent who_am_I = new Intent(Statistics.this, How_Am_I.class);
                startActivity(who_am_I);
            }
        });

        List<String> options = new ArrayList<>();
        options.add("בחר");
        options.add("0.5 כוכב");
        options.add("1 כוכב");
        options.add("1.5 כוכב");
        options.add("2 כוכבים");
        options.add("2.5 כוכבים");
        options.add("3 כוכבים");
        options.add("3.5 כוכבים");
        options.add(" 4 כוכבים");
        options.add("4.5 כוכבים");
        options.add("5 כוכבים");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(Statistics.this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SelectStar.setAdapter(adapter);

        allShows.observe(Statistics.this, new Observer<List<ShowDBS>>() {
            @Override
            public void onChanged(List<ShowDBS> showDBS) {
                sumShowTime = 0;
                counterAvg = 0;
                sumStar = 0;
                if (showDBS != null) {
                    for (ShowDBS show : showDBS) {
                        sumShowTime += show.time;
                        counterAvg++;
                        sumStar += show.rating;
                    }
                }
                if (sumShowTime != 0 && counterAvg != 0) {
                    countShowTimePlain.setText(String.valueOf(" זמן כולל:" + " " + sumShowTime / 60 + " שעות" + " " + sumShowTime % 60 + " דקות"));
                    avargePlain.setText(String.valueOf(" ממוצע זמן:" + " " + sumShowTime / counterAvg / 60 + " שעות" + " " + sumShowTime / counterAvg % 60 + "דקות"));
                    avgStarPlain.setText(String.valueOf(" ממוצע כוכבים להופעה:" + " " + sumStar / counterAvg));
                } else {
                    countShowTimePlain.setText("אין הופעות רשומות");
                    avargePlain.setText("אין הופעות רשומות");
                }
                SelectStar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        int result = 0;
                        if (i == 1) result = getNimberOfPlacesWithSelectedStar(showDBS, 0.5);
                        else if (i == 2) result = getNimberOfPlacesWithSelectedStar(showDBS, 1);
                        else if (i == 3) result = getNimberOfPlacesWithSelectedStar(showDBS, 1.5);
                        else if (i == 4) result = getNimberOfPlacesWithSelectedStar(showDBS, 2);
                        else if (i == 5) result = getNimberOfPlacesWithSelectedStar(showDBS, 2.5);
                        else if (i == 6) result = getNimberOfPlacesWithSelectedStar(showDBS, 3);
                        else if (i == 7) result = getNimberOfPlacesWithSelectedStar(showDBS, 3.5);
                        else if (i == 8) result = getNimberOfPlacesWithSelectedStar(showDBS, 4);
                        else if (i == 9) result = getNimberOfPlacesWithSelectedStar(showDBS, 4.5);
                        else if (i == 10) result = getNimberOfPlacesWithSelectedStar(showDBS, 5);
                        numberOfShowWithSelctedStarPlain.setText("מספר מקומות אם כמות הכוכבים הנבחרת" + " " + String.valueOf(result));
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {}
                });
            }
        });

        allPlaces.observe(Statistics.this, new Observer<List<PlaceDBS>>() {
            @Override
            public void onChanged(List<PlaceDBS> placeDBS) {
                countNumberOfPlace = 0;
                amountPriceOfPlaces = 0;
                amountIncome = 0;
                if (placeDBS != null) {
                    for (PlaceDBS p : placeDBS) {
                        countNumberOfPlace++;
                        amountPriceOfPlaces += p.price;
                        amountIncome += p.income;
                    }
                }
                if (countNumberOfPlace != 0 && amountPriceOfPlaces != 0) {
                    avgPlacePricePlain.setText(String.valueOf("  ממוצע מחיר מקום:" + " " + amountPriceOfPlaces / countNumberOfPlace));
                    all_Income_Plain.setText(String.valueOf(" רווחים:" + " " + amountIncome));
                    avg_Income_Plain.setText(String.valueOf(" ממוצע רווח להופעה:" + " " + amountIncome / countNumberOfPlace));
                } else {
                    avgPlacePricePlain.setText("אין מקומות רשומים");
                }
            }
        });
    }
}