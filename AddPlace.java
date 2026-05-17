package com.example.finalproject;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;

public class AddPlace extends AppCompatActivity {

    Button addplaceA;
    EditText placeName;
    EditText numberOfPepole;
    EditText price;
    EditText ticketPrice;
    double income;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_place);
        addplaceA=findViewById(R.id.EditingPlace);
        placeName=findViewById(R.id.EditingPlaceName);
        numberOfPepole=findViewById(R.id.EditingNumberOfPepole);
        price= findViewById(R.id.EditingPrice);
        ticketPrice=findViewById(R.id.EditingTicketPrice);

        AppDBS appDBS= AppDBS.getDatabase(this);
        PlaceDao placeDao=appDBS.placeDao();

        addplaceA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if( placeName.getText().toString().isEmpty()){

                    Toast.makeText(AddPlace.this ,"יש להזין שם מקום"  , Toast.LENGTH_SHORT).show();
                }else if(numberOfPepole.getText().toString().isEmpty()){
                    Toast.makeText(AddPlace.this ,"יש להזין כמות אנשים"  , Toast.LENGTH_SHORT).show();
                }else if(price.getText().toString().isEmpty()){
                    Toast.makeText(AddPlace.this ,"יש להזין מחיר"  , Toast.LENGTH_SHORT).show();
                }else if(ticketPrice.getText().toString().isEmpty()){

                    Toast.makeText(AddPlace.this ,"יש להזין מחיר כרטיס"  , Toast.LENGTH_SHORT).show();
                }else{

                    PlaceDBS placeDBS= new PlaceDBS();
                    placeDBS.namePlace=placeName.getText().toString();
                    placeDBS.numberOfPeople=Integer.parseInt(numberOfPepole.getText().toString());
                    placeDBS.price=Integer.parseInt(price.getText().toString());
                    placeDBS.musicianId=WelcomeActivity.currentMusician.id;
                    placeDBS.ticketPrice=Integer.parseInt(ticketPrice.getText().toString());

                    income= (double)((Integer.parseInt(ticketPrice.getText().toString())*Integer.parseInt(numberOfPepole.getText().toString()))-Integer.parseInt(price.getText().toString()));
                    placeDBS.income=income;




                    Thread addNewPlace=new Thread(new Runnable() {
                        @Override
                        public void run() {


                            placeDao.insertPlace(placeDBS);
                        }
                    });

                    addNewPlace.start();



                }
            }
        });




    }
}