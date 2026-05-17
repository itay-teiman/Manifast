package com.example.finalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

public class How_Am_I extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    NavigationView navigation_view;
    DrawerLayout drawerLayout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_how_am_i);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigation_view = findViewById(R.id.navigation_view);


        MaterialToolbar materialToolbar=findViewById(R.id.materialToolbar);
        materialToolbar.setTitle("מי אני"+ "                                        "+ WelcomeActivity.currentMusician.name);


        AppDBS appDBS= AppDBS.getDatabase(this);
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
                if(itemId==R.id.show){

                    Intent place=new Intent(How_Am_I.this,MenuActivity.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaceManagement){

                    Intent place=new Intent(How_Am_I.this,Places.class);
                    startActivity(place);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.PlaylistManagement){
                    Intent playlists=new Intent(How_Am_I.this,Playlists.class);
                    startActivity(playlists);
                    overridePendingTransition(0, 0);

                }
                if(itemId==R.id.statistics){

                    Intent statistics= new Intent(How_Am_I.this,Statistics.class);
                    startActivity(statistics);
                    overridePendingTransition(0, 0);

                }

                if(itemId==R.id.songes){
                    Intent song= new Intent(How_Am_I.this, Song.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.how_am_i){
                    Intent song= new Intent(How_Am_I.this, How_Am_I.class);
                    startActivity(song);
                    overridePendingTransition(0, 0);
                }

                if(itemId==R.id.logout){

                    AlertDialog.Builder builder= new AlertDialog.Builder(How_Am_I.this);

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
                                            Intent moveToLogIn= new Intent(How_Am_I.this,WelcomeActivity.class);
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





    }
}