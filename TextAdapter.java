package com.example.finalproject;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.TextDBS;
import com.example.finalproject.DBC.TextDao;

import java.util.List;

public class TextAdapter extends RecyclerView.Adapter<TextAdapter.TextViewHolnder> {

    private List<TextDBS> texts;
    TextView title;
    TextView text;
    TextDao textDao;

    public  TextAdapter (List<TextDBS> texts, Context context){

        this.texts=texts;

        AppDBS appDBS= AppDBS.getDatabase(context);
         this.textDao=appDBS.textDao();
    }

    @NonNull
    @Override
    public TextAdapter.TextViewHolnder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.text_item, parent, false);
        TextViewHolnder textViewHolnder= new TextViewHolnder(view);

        return textViewHolnder;


    }

    @Override
    public void onBindViewHolder(@NonNull TextAdapter.TextViewHolnder holder, int position) {

        holder.TextItem.setText(texts.get(position).text);
        holder.titleItem.setText(texts.get(position).textTitle);



        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                AlertDialog.Builder builder= new AlertDialog.Builder(holder.itemView.getContext());
                builder.setTitle("שינוי קטעי מעבר");
                View addText = LayoutInflater.from(v.getContext()).inflate(R.layout.add_text, null);
                builder.setView(addText );

                title= addText.findViewById(R.id.title);
                text= addText.findViewById(R.id.text);

                title.setText(texts.get(position).textTitle);
                text.setText(texts.get(position).text);


                builder.setPositiveButton("שנה", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {



                            TextDBS textDBS = new TextDBS();
                            textDBS.textTitle = title.getText().toString();
                            textDBS.text = text.getText().toString();
                            textDBS.musicianId = WelcomeActivity.currentMusician.id;
                            textDBS.textId=texts.get(position).textId;

                            Thread editText = new Thread(new Runnable() {
                                @Override
                                public void run() {

                                    textDao.updateText(textDBS);

                                }
                            });

                            editText.start();



                    }
                });

                builder.setNegativeButton("ביטול", null);
                builder.create().show();

            }
        });


    }

    public class  TextViewHolnder extends  RecyclerView.ViewHolder{


        TextView titleItem;
        TextView TextItem;


        public TextViewHolnder (@NonNull View itemView ){
            super(itemView);

            titleItem=itemView.findViewById(R.id.titleItem);
            TextItem=itemView.findViewById(R.id.TextItem);

        }





    }

    @Override
    public int getItemCount() {
        return texts.size();
    }

    // קבלת טקטסט לפי מיקום
    public  TextDBS getTextByIndex(int index){

        return  this.texts.get(index);
    }


    // עדכון הטקסטים
    public  void setText(List<TextDBS> texts){

        this.texts=texts;
        notifyDataSetChanged();
    }
}
