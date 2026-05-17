package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;

public class EditingPlace extends AppCompatActivity {

    PlaceDBS selectShow;
    EditText EditingPlaceName;
    EditText EditingNumberOfPepole;
    EditText EditingPrice;
    EditText EditingTicketPrice;
    Button EditingPlace;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editing_place);
        EditingPlaceName = findViewById(R.id.EditingPlaceName);
        EditingNumberOfPepole = findViewById(R.id.EditingNumberOfPepole);
        EditingPrice=findViewById(R.id.EditingPrice);
        EditingTicketPrice=findViewById(R.id.EditingTicketPrice);
        EditingPlace=findViewById(R.id.EditingPlace);


        // קבלת ה DBS
        AppDBS appDBS = AppDBS.getDatabase(this);
        PlaceDao placeDao = appDBS.placeDao();


        // קבלת המקום הנבחר
        Intent getIntent = getIntent();
        Thread getSelectShow = new Thread(new Runnable() {
            @Override
            public void run() {
                selectShow = placeDao.getPlaceById(getIntent.getIntExtra("id", 0));

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        EditingPlaceName.setText(selectShow.namePlace);
                        EditingNumberOfPepole.setText(String.valueOf(selectShow.numberOfPeople));
                        EditingPrice.setText(String.valueOf(selectShow.price));
                        EditingTicketPrice.setText(String.valueOf(selectShow.ticketPrice));


                    }
                });
            }
        });
        getSelectShow.start();


        // עריכת המקום
        EditingPlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                PlaceDBS editingPlace=new PlaceDBS();

                editingPlace.palceId=getIntent.getIntExtra("id",0);
                editingPlace.namePlace=EditingPlaceName.getText().toString();
                editingPlace.numberOfPeople=Integer.parseInt(EditingNumberOfPepole.getText().toString());
                editingPlace.price=Integer.parseInt(EditingPrice.getText().toString());
                editingPlace.ticketPrice=Integer.parseInt(EditingTicketPrice.getText().toString());
                editingPlace.musicianId=WelcomeActivity.currentMusician.id;
                editingPlace.income=(double)(Integer.parseInt(EditingTicketPrice.getText().toString())*Integer.parseInt(EditingNumberOfPepole.getText().toString())) -Integer.parseInt(EditingPrice.getText().toString());

                Thread editPlace=new Thread(new Runnable() {
                    @Override
                    public void run() {

                        placeDao.updatePlace(editingPlace);
                    }
                });
                editPlace.start();


            }
        });








    }
}