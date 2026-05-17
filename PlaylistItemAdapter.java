package com.example.finalproject;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;


import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListItem;
import com.example.finalproject.DBC.SongDBS;
import com.example.finalproject.DBC.TextDBS;
import com.example.finalproject.DBC.TextDao;
import com.bumptech.glide.Glide;

import java.time.Instant;
import java.util.List;

public class PlaylistItemAdapter  extends ListAdapter<PlayListItem,RecyclerView.ViewHolder > {


    private AppDBS appDBS;


    private static final int VIEW_TYPE_SONG = 1;
    private static final int VIEW_TYPE_TEXT = 2;


    public PlaylistItemAdapter(List<PlayListItem> items, AppDBS appDBS) {

        super(new DiffUtil.ItemCallback<PlayListItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull PlayListItem oldItem, @NonNull PlayListItem newItem) {
                return oldItem.itemId == newItem.itemId && oldItem.itemType.equals(newItem.itemType);
            }


            @Override
            public boolean areContentsTheSame(@NonNull PlayListItem oldItem, @NonNull PlayListItem newItem) {
                return oldItem.equals(newItem);
            }
        });



        this.appDBS = appDBS;
        TextDao textDao= appDBS.textDao();


    }

    // קבלת פריט לפי מיקום
    public  PlayListItem getItem(int index){
        return super.getItem(index);

    }

    @Override
    public int getItemViewType(int position) {



       PlayListItem currentItem= getItem(position);

        if (currentItem.itemType.equals("song")) {
            return VIEW_TYPE_SONG;
        } else if (currentItem.itemType.equals("text")) {
            return VIEW_TYPE_TEXT;
        }


        // החזרה של item ריק במקרה שאין בחירה של item
        return  super.getItemViewType(position);


    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        if(viewType==VIEW_TYPE_SONG) {

            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.song_item, parent, false);
            return new SongViewHolder(view);
        }else{

            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.text_item, parent, false);
            return new TextViewHolder(view);
        }

    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        PlayListItem item = getItem(position);
        holder.itemView.setTag(position);
        if(holder instanceof SongViewHolder){
            ((SongViewHolder) holder).loadSongData(item.itemId, position);
        }else{
            ((TextViewHolder) holder).loadTextData(item.itemId, position );
        }


    }



    public   class SongViewHolder extends RecyclerView.ViewHolder {
        TextView titleItem;
        ImageView imgWordsPreview;
        ImageView imgChordsPreview;

        TextView wordsBtn;
        TextView chordsBtn;
        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            titleItem=itemView.findViewById(R.id.titleItem);
            imgWordsPreview=itemView.findViewById(R.id.imgWordsPreview);
            imgChordsPreview=itemView.findViewById(R.id.imgChordsPreview);
            wordsBtn = itemView.findViewById(R.id.words);
            chordsBtn = itemView.findViewById(R.id.cords);
        }

        void loadSongData(int songId,int position) {
            titleItem.setText("טוען...");
            imgWordsPreview.setImageDrawable(null);
            imgChordsPreview.setImageDrawable(null);


            this.itemView.setTag(position);

            Thread showSong = new Thread(new Runnable() {
                @Override
                public void run() {

                    SongDBS songEntry = appDBS.songDao().getSongByIdAndMusicianId(songId,WelcomeActivity.currentMusician.id);
                    if(songEntry!= null) {

                        ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                if((int)itemView.getTag()== position) {
                                    titleItem.setText(songEntry.songName);


                                    if (songEntry.wordsPdfUrl != null) {
                                        Glide.with(itemView.getContext())
                                                .load(Uri.parse(songEntry.wordsPdfUrl))
                                                .centerCrop()
                                                .into(imgWordsPreview);
                                    }

                                    if (songEntry.CordsPdfUrl != null) {
                                        Glide.with(itemView.getContext())
                                                .load(Uri.parse(songEntry.CordsPdfUrl))
                                                .centerCrop()
                                                .into(imgChordsPreview);
                                    }
                                }

                                wordsBtn.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {


                                        Thread getSong= new Thread(new Runnable() {
                                            @Override
                                            public void run() {
                                                SongDBS songEntry = appDBS.songDao().getSongByIdAndMusicianId(songId,WelcomeActivity.currentMusician.id);
                                                String pdFurlWords= songEntry.wordsPdfUrl;

                                            ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {

                                                    if(songEntry== null|| pdFurlWords.trim().isEmpty()|| pdFurlWords.equals(" ")){
                                                        return;
                                                    }else {
                                                        try{

                                                            // המרת הכתובת בDBS חזרה לכתובת
                                                            android.net.Uri uri= android.net.Uri.parse(pdFurlWords);
                                                            Intent intent= new Intent(Intent.ACTION_VIEW);

                                                            // בדיקה מה סוג הקובץ על מנת לדעת באיזזה אפליקציה לפתוח אותו
                                                            intent.setDataAndType(uri,v.getContext().getContentResolver().getType(uri));

                                                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                                            v.getContext().startActivity(intent);
                                                        }catch (Exception e){
                                                            Toast.makeText(v.getContext(), "שגיאה בפתיחת הקובץ" , Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                }
                                            });
                                            }
                                        });
                                        getSong.start();



                                    }
                                });

                                chordsBtn.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {


                                        Thread getSong= new Thread(new Runnable() {
                                            @Override
                                            public void run() {
                                                SongDBS songDBS=appDBS.songDao().getSongByIdAndMusicianId(songId,WelcomeActivity.currentMusician.id);
                                                String pdFurlcords=songDBS.CordsPdfUrl;

                                                 ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {

                                                        if(pdFurlcords== null|| pdFurlcords.trim().isEmpty()|| pdFurlcords.equals(" ")) {
                                                            return;
                                                        }else{
                                                            try{

                                                                // המרת הכתובת בDBS חזרה לכתובת
                                                                android.net.Uri uri= android.net.Uri.parse(pdFurlcords);
                                                                Intent intent= new Intent(Intent.ACTION_VIEW);

                                                                // בדיקה מה סוג הקובץ על מנת לדעת באיזזה אפליקציה לפתוח אותו
                                                                intent.setDataAndType(uri,v.getContext().getContentResolver().getType(uri));

                                                                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                                                v.getContext().startActivity(intent);
                                                            }catch (Exception e){
                                                                Toast.makeText(v.getContext(), "שגיאה בפתיחת הקובץ" , Toast.LENGTH_SHORT).show();
                                                            }
                                                        }
                                                    }
                                                });

                                            }
                                        });

                                        getSong.start();



                                    }
                                });






                            }
                        });




                    }



                }
            });

            showSong.start();

        }
    }

    public  class TextViewHolder extends RecyclerView.ViewHolder {

        TextView titleItem;
        TextView TextItem;
        public TextViewHolder(@NonNull View itemView) {
            super(itemView);
            titleItem=itemView.findViewById(R.id.titleItem);
            TextItem=itemView.findViewById(R.id.TextItem);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    int position = getBindingAdapterPosition();
                    AlertDialog.Builder builder= new AlertDialog.Builder(itemView.getContext());
                    LayoutInflater inflater = LayoutInflater.from(itemView.getContext());
                    View editText = inflater.inflate(R.layout.add_text, null);
                    builder.setView(editText );

                    TextView titleInDialog = editText.findViewById(R.id.title);
                    TextView textInDialog = editText.findViewById(R.id.text);

                    Thread getSelectedText= new Thread(new Runnable() {
                        @Override
                        public void run() {

                            TextDBS selectedText= appDBS.textDao().getTextById(getItem(position).itemId, WelcomeActivity.currentMusician.id);

                            ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    titleInDialog.setText(selectedText.textTitle);
                                    textInDialog.setText(selectedText.text);
                                }
                            });

                        }
                    });

                    getSelectedText.start();









                    builder.setPositiveButton("ערוך", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {



                            TextDBS textDBS = new TextDBS();
                            textDBS.musicianId=WelcomeActivity.currentMusician.id;
                            textDBS.textId= getItem(position).itemId;
                            textDBS.textTitle=titleInDialog.getText().toString();
                            textDBS.text=textInDialog.getText().toString();


                            Thread editText= new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    appDBS.textDao().updateText(textDBS);

                                    ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {


                                            // עדכון הרשימה במיקום המבוקש
                                            notifyItemChanged(position);

                                        }
                                    });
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

        void loadTextData(int textId, int position) {
            titleItem.setText("טוען...");
            TextItem.setText("");

            new Thread(new Runnable() {
                @Override
                public void run() {

                    TextDBS textEntry = appDBS.textDao().getTextById( textId,WelcomeActivity.currentMusician.id);




                    if(textEntry!=null) {





                        ((Activity) itemView.getContext()).runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if ((int) itemView.getTag() == position) {

                                    titleItem.setText(textEntry.textTitle);
                                    TextItem.setText(textEntry.text);
                                }
                            }
                        });

                    }









                }
            }).start();


        }


    }
    public void setItems(List<PlayListItem> items) {
      submitList(items);
    }

}
