package com.example.finalproject;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListItem;
import com.example.finalproject.DBC.PlayListItemDAO;

import java.util.List;

public class PlayListAdapter extends ListAdapter< PlayListDBS,PlayListAdapter.playListViewHolnder> {


    List<String> allSongAndTextName;

    List<PlayListItem> allPlayListItem;
    PlayListItemDAO playListItemDAO;
    PlayListAndSongDAO playListAndSongDAO;


    // פעוטלה בונה

    public PlayListAdapter (List<PlayListDBS> playLists, Context context) {
        super(new DiffUtil.ItemCallback<PlayListDBS>() {
            @Override
            public boolean areItemsTheSame(@NonNull PlayListDBS oldItem, @NonNull PlayListDBS newItem) {
                    return  oldItem.playListId== newItem.playListId;
            }

            @Override
            public boolean areContentsTheSame(@NonNull PlayListDBS oldItem, @NonNull PlayListDBS newItem) {
                return oldItem.playListName.equals(newItem.playListName);
            }
        });

        AppDBS appDBS= AppDBS.getDatabase(context);
        playListAndSongDAO =appDBS.playListAndSongDAO();
        playListItemDAO=appDBS.playListItemDAO();




    }

    @NonNull
    @Override
    public playListViewHolnder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {


        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.playlist_rc, parent, false);
        playListViewHolnder playListViewHolnder  = new playListViewHolnder(view);

        return playListViewHolnder;

    }

    @Override
    public void onBindViewHolder(@NonNull PlayListAdapter.playListViewHolnder holder, int position) {

        holder.name_playList.setText(getItem(position).playListName);


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent moveToEditingPlayList= new Intent(view.getContext(),EditingPlayList.class);
                PlayListDBS playListDBS= getItem(position);
                moveToEditingPlayList.putExtra("id",playListDBS.playListId);
                view.getContext().startActivity(moveToEditingPlayList);

            }
        });










    }

    @Override
    public int getItemCount() {
        return this.getCurrentList().size();
    }

    // קבלת פלייליסט לפי מיקום
    public  PlayListDBS getPlayListByPostion(int postion){
        return getItem(postion);
    }



    public class  playListViewHolnder extends  RecyclerView.ViewHolder{


        TextView name_playList;
        TextView all_song;


        public playListViewHolnder (@NonNull View itemView ){
            super(itemView);


            name_playList= itemView.findViewById(R.id.titleItem);


        }






    }

    // עדכון פליליסטים
    public void setPlayLists(List<PlayListDBS> playList){

         submitList(playList);
    }
}
