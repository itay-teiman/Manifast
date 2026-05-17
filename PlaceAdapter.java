package com.example.finalproject;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.ShowDBS;

import java.util.List;

public class PlaceAdapter extends ListAdapter<PlaceDBS,PlaceAdapter.placeViewHolder> {

    private List<PlaceDBS> palces;
    EditText dialogEditingPlaceName;
    EditText dialogEditingNumberOfPeople;
    EditText dialogEditingPrice;

    EditText dialogEditingTicketPrice;

    PlaceDao placeDao;

    // פעולה בונה
    public  PlaceAdapter (List<PlaceDBS> palces, Context context){
        super(new DiffUtil.ItemCallback<PlaceDBS>() {
            @Override
            public boolean areItemsTheSame(@NonNull PlaceDBS oldItem, @NonNull PlaceDBS newItem) {
                return oldItem.palceId==newItem.palceId;
            }

            @Override
            public boolean areContentsTheSame(@NonNull PlaceDBS oldItem, @NonNull PlaceDBS newItem) {
                return oldItem.namePlace.equals(newItem.namePlace) && oldItem.numberOfPeople== newItem.numberOfPeople
                        && oldItem.price==newItem.price && oldItem.income==newItem.income && oldItem.ticketPrice==newItem.ticketPrice;
            }
        });


        AppDBS appDBS=AppDBS.getDatabase(context);
        this.placeDao=appDBS.placeDao();

    }



    // חיבור ה xml לקובץ הקוד
    @NonNull
    @Override
    public placeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.place_item, parent, false);
        placeViewHolder placeViewHolder= new placeViewHolder(view);
        
        return  placeViewHolder;
       
    }

    // הכנסת שדות הנתונים לתוך שדות הקלט

    @Override
    public void onBindViewHolder(@NonNull PlaceAdapter.placeViewHolder holder, int position) {
        holder.namePlace_plain.setText(getItem(position).namePlace);
        holder.pricePlain.setText(String.valueOf(getItem(position).price));
        holder.numberOfPepolePlain.setText(String.valueOf(getItem(position).numberOfPeople));
        holder.ticketPricePlain.setText(String.valueOf(getItem(position).ticketPrice));
        holder.incomPlain.setText(String.valueOf(getItem(position).income));


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PlaceDBS selectedPlace= getItem(holder.getBindingAdapterPosition());

                AlertDialog.Builder builder= new AlertDialog.Builder(view.getContext());
                LayoutInflater inflater = LayoutInflater.from(view.getContext());
                View addPlace = inflater.inflate(R.layout.edit_place_doalog, null);
                builder.setView(addPlace );

                dialogEditingPlaceName=addPlace.findViewById(R.id.dialogEditingPlaceName);
                dialogEditingNumberOfPeople=addPlace.findViewById(R.id.dialogEditingNumberOfPeople);
                dialogEditingPrice=addPlace.findViewById(R.id.dialogEditingPrice);
                dialogEditingTicketPrice=addPlace.findViewById(R.id.dialogEditingTicketPrice);

                // הכנסת הנתונים הקייימים
                dialogEditingPlaceName.setText(selectedPlace.namePlace);
                dialogEditingNumberOfPeople.setText(String.valueOf(selectedPlace.numberOfPeople));
                dialogEditingPrice.setText(String.valueOf(selectedPlace.price));
                dialogEditingTicketPrice.setText(String.valueOf(selectedPlace.ticketPrice));

                builder.setPositiveButton("שנה", new DialogInterface.OnClickListener() {
                    @SuppressLint("NewApi")
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {




                        if(dialogEditingPlaceName.getText().isEmpty()){
                            Toast.makeText(view.getContext(),  "יש להכניס שם"  , Toast.LENGTH_SHORT).show();
                        }else if(dialogEditingNumberOfPeople.getText().isEmpty()){
                            Toast.makeText(view.getContext(),  "יש להכניס כמות אנשים"  , Toast.LENGTH_SHORT).show();
                        }else if(dialogEditingPrice.getText().isEmpty()){
                            Toast.makeText(view.getContext(),  "יש להכניס מחיר מקום"  , Toast.LENGTH_SHORT).show();
                        }else if(dialogEditingTicketPrice.getText().isEmpty()){
                            Toast.makeText(view.getContext(),  "יש להכניס מחיר כרטיס"  , Toast.LENGTH_SHORT).show();
                        }else {

                            selectedPlace.namePlace=dialogEditingPlaceName.getText().toString();
                            selectedPlace.numberOfPeople=Integer.parseInt(dialogEditingNumberOfPeople.getText().toString());
                            selectedPlace.price=Integer.parseInt(dialogEditingPrice.getText().toString());
                            selectedPlace.ticketPrice=Integer.parseInt(dialogEditingTicketPrice.getText().toString());
                            selectedPlace.income= (Integer.parseInt(dialogEditingTicketPrice.getText().toString())*Integer.parseInt(dialogEditingNumberOfPeople.getText().toString()))-Integer.parseInt(dialogEditingPrice.getText().toString());


                            Thread addPlace= new Thread(new Runnable() {
                                @Override
                                public void run() {

                                    placeDao.updatePlace(selectedPlace);


                                }
                            });


                            addPlace.start();

                        }



                    }
                });



                builder.setNegativeButton("ביטול", null);
                builder.create().show();


//                Intent moveToEditingPlace=new Intent(view.getContext(), EditingPlace.class);
//                PlaceDBS selctedPlace=palces.get(holder.getBindingAdapterPosition());
//                moveToEditingPlace.putExtra("id",selctedPlace.palceId);
//                view.getContext().startActivity(moveToEditingPlace);

            }
        });



    }

    @Override
    public int getItemCount() {
        return getCurrentList().size();
    }

    // החזרת הופעה לפי מיקום
    public PlaceDBS getPlace(int position) {
        return getItem(position);
    }

    public class placeViewHolder extends  RecyclerView.ViewHolder{

        TextView namePlace_plain;
        TextView numberOfPepolePlain;
        TextView pricePlain;
        TextView ticketPricePlain;
        TextView incomPlain;



        public placeViewHolder (@NonNull View itemView ){

            super(itemView);
            namePlace_plain= itemView.findViewById(R.id.titleItem);
            numberOfPepolePlain= itemView.findViewById(R.id.numberOfPepolePlain);
            pricePlain=itemView.findViewById(R.id.pricePlain);
            ticketPricePlain=itemView.findViewById(R.id.ticketPricePlain);
            incomPlain=itemView.findViewById(R.id.incomPlain);




        }





    }
    // עדכון הלקוחות
    public  void setPlaces(List<PlaceDBS> places){
      submitList(places);
    }
}
