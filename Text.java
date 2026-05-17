package com.example.finalproject;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.PlayListAndSongDAO_Impl;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.TextDBS;
import com.example.finalproject.DBC.TextDao;

import java.util.ArrayList;
import java.util.List;

public class Text extends AppCompatActivity {

    Button addText;
    EditText title;
    EditText text;

    TextAdapter textAdapter;
    RecyclerView textRc;
    LiveData<List<TextDBS>> allTexts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text);
        addText=findViewById(R.id.addText);
        textRc=findViewById(R.id.textRc);
        textAdapter= new TextAdapter(new ArrayList<>(), this);
        textRc.setAdapter(textAdapter);
        textRc.setLayoutManager(new LinearLayoutManager(this));



        // קבלת הDBS
        AppDBS appDBS= AppDBS.getDatabase(this);
        TextDao textDao= appDBS.textDao();
        PlayListAndSongDAO playListAndSongDAO= appDBS.playListAndSongDAO();
        allTexts=textDao.getAllTexts(WelcomeActivity.currentMusician.id);



        addText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                AlertDialog.Builder builder= new AlertDialog.Builder(Text.this);
                builder.setTitle("הוספת קטעי מעבר");
                View addText= getLayoutInflater().inflate(R.layout.add_text,null);
                builder.setView(addText );

                 title= addText.findViewById(R.id.title);
                 text= addText.findViewById(R.id.text);

                 builder.setPositiveButton("שמור", new DialogInterface.OnClickListener() {
                     @Override
                     public void onClick(DialogInterface dialog, int which) {


                         if(!title.getText().toString().isEmpty()&& !text.getText().toString().isEmpty()) {
                             TextDBS textDBS = new TextDBS();
                             textDBS.textTitle = title.getText().toString();
                             textDBS.text = text.getText().toString();
                             textDBS.musicianId = WelcomeActivity.currentMusician.id;

                             Thread addText = new Thread(new Runnable() {
                                 @Override
                                 public void run() {

                                      textDao.insertText(textDBS);

                                 }
                             });

                             addText.start();
                         }


                     }
                 });

                builder.setNegativeButton("ביטול", null);
                builder.create().show();


            }
        });

        // מחיקה בעת החלקה

        ItemTouchHelper itemTouchHelper= new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                int position= viewHolder.getLayoutPosition();
                TextDBS textDBS= textAdapter.getTextByIndex(position);

                Thread deleteText= new Thread(new Runnable() {
                    @Override
                    public void run() {

                        if(!playListAndSongDAO.isTextExsists(WelcomeActivity.currentMusician.id,textDBS.textId)){
                            textDao.Delete(textDBS);
                        }

                    }
                });
                deleteText.start();

            }
        });
        itemTouchHelper.attachToRecyclerView(textRc   );

        // הכנסה ל rc
        allTexts.observe(this, new Observer<List<TextDBS>>() {
            @Override
            public void onChanged(List<TextDBS> textDBS) {
                textAdapter.setText(textDBS);
            }
        });


    }
}