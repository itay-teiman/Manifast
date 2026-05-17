package com.example.finalproject;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.finalproject.DBC.SongDBS;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class SongAdapter extends ListAdapter< SongDBS,SongAdapter.SongViewHolnder> {



    public SongAdapter (List<SongDBS> songs){
        super(new DiffUtil.ItemCallback<SongDBS>() {
            @Override
            public boolean areItemsTheSame(@NonNull SongDBS oldItem, @NonNull SongDBS newItem) {


                return  oldItem.songId== newItem.songId;
            }

            @Override
            public boolean areContentsTheSame(@NonNull SongDBS oldItem, @NonNull SongDBS newItem) {
                return  oldItem.songName.equals(newItem.songName) && oldItem.wordsPdfUrl.equals(newItem.wordsPdfUrl) && oldItem.CordsPdfUrl.equals(newItem.CordsPdfUrl);
            }
        });


    }

    @NonNull
    @Override
    public SongViewHolnder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.song_item, parent, false);
        SongViewHolnder songViewHolnder= new SongViewHolnder(view);


        return  songViewHolnder;



    }

    @Override
    public void onBindViewHolder(@NonNull SongAdapter.SongViewHolnder holder, int position) {

        holder.name_song.setText(getItem(position).songName);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent moveToEditingPlayList=new Intent(view.getContext(), EditingSong.class);
                SongDBS songDBS=getItem(holder.getBindingAdapterPosition());
                moveToEditingPlayList.putExtra("id",songDBS.songId);
                view.getContext().startActivity(moveToEditingPlayList);

            }
        });

        // . הצגת תמונת המילים
        String wordsUrl = getItem(position).wordsPdfUrl;
        if (wordsUrl != null && !wordsUrl.trim().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(Uri.parse(wordsUrl))
                    .centerCrop()
                    .into(holder.imgWordsPreview);

            holder.imgWordsPreview.setPadding(0, 0, 0, 0);
        } else {
            holder.imgWordsPreview.setImageResource(R.drawable.music_ic);
            holder.imgWordsPreview.setPadding(30, 30, 30, 30);
        }

        String chordsUrl = getItem(position).CordsPdfUrl;
        if (chordsUrl != null && !chordsUrl.trim().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(Uri.parse(chordsUrl))
                    .centerCrop()
                    .into(holder.imgChordsPreview);

            holder.imgChordsPreview.setPadding(0, 0, 0, 0);
        } else {
            holder.imgChordsPreview.setImageResource(R.drawable.music_ic);
            holder.imgChordsPreview.setPadding(30, 30, 30, 30);
        }

        holder.words.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {




                String pdFurlWords=getItem(position).wordsPdfUrl;

                if(pdFurlWords== null|| pdFurlWords.trim().isEmpty()|| pdFurlWords.equals(" ")){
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


        holder.cords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pdFurlcords=getItem(position).CordsPdfUrl;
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



    @Override
    public int getItemCount() {
        return this.getCurrentList().size();
    }

    // החזרת שיר לפי id
    public SongDBS getSongByPosition(int position){
     return this.getItem(position);
    }



    public class  SongViewHolnder extends  RecyclerView.ViewHolder{



        TextView name_song;
        TextView words;
        TextView cords;

        ShapeableImageView imgWordsPreview;
        ShapeableImageView imgChordsPreview;

        public SongViewHolnder (@NonNull View itemView ){
            super(itemView);

            name_song= itemView.findViewById(R.id.titleItem);
            words=itemView.findViewById(R.id.words);
            cords=itemView.findViewById(R.id.cords);
            imgWordsPreview=itemView.findViewById(R.id.imgWordsPreview);
            imgChordsPreview=itemView.findViewById(R.id.imgChordsPreview);



        }





    }

    // עדכון השירים

    public  void setSongs(List<SongDBS> songs){
       submitList(songs);
    }

}
