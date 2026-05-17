package com.example.finalproject;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlayListAndSongDAO;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.PlayListItem;
import com.example.finalproject.DBC.PlayListItemDAO;
import com.example.finalproject.DBC.SongDBS;
import com.example.finalproject.DBC.SongDao;
import com.example.finalproject.DBC.TextDBS;
import com.example.finalproject.DBC.TextDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class EditingPlayList extends AppCompatActivity {

    TextView editingName;
    PlayListDBS selctedPlayList;
    LiveData<List<SongDBS>> allSong;

    MaterialToolbar materialToolbar;
    EditText playListName;

    Spinner songSpinner;

    ArrayAdapter<String> songAdapter;
    List<SongDBS> songList = new ArrayList<>();
    int selectedSongId;

    EditText title;
    EditText text;
    RecyclerView playListItemRC;
    LiveData<List<PlayListItem>> allPlayListItemList;
    PlaylistItemAdapter adapter = new PlaylistItemAdapter(new ArrayList<>(), AppDBS.getDatabase(this));

    FloatingActionButton addButon;
    FloatingActionButton addSong;
    FloatingActionButton addText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_editing_play_list);
        editingName = findViewById(R.id.editName);
        materialToolbar = findViewById(R.id.materialToolbar);
        addButon = findViewById(R.id.addButon);
        addSong = findViewById(R.id.addSong);
        addText = findViewById(R.id.addText);
        View mainLayout = findViewById(R.id.main);

        materialToolbar.setTitle(" עריכת פלייליסט");

        addButon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addSong.setVisibility(View.VISIBLE);
                addText.setVisibility(View.VISIBLE);
            }
        });

        AppDBS appDBS = AppDBS.getDatabase(this);
        PlayListDao playListDao = appDBS.playListDao();
        SongDao songDao = appDBS.songDao();
        PlayListAndSongDAO playListAndSongDAO = appDBS.playListAndSongDAO();
        PlayListItemDAO playListItemDAO = appDBS.playListItemDAO();
        allSong = songDao.getAllSongs(WelcomeActivity.currentMusician.id);
        TextDao textDao = appDBS.textDao();

        addSong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addSong.setVisibility(View.GONE);
                addText.setVisibility(View.GONE);
                selectedSongId = 0;
                AlertDialog.Builder builder = new AlertDialog.Builder(EditingPlayList.this);
                View addSongToPlayList = getLayoutInflater().inflate(R.layout.add_song_to_playlist_dailog, null);
                builder.setView(addSongToPlayList);
                songSpinner = addSongToPlayList.findViewById(R.id.songSpinner);
                songAdapter = new ArrayAdapter<>(EditingPlayList.this, android.R.layout.simple_spinner_item, new ArrayList<>());
                songAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                songSpinner.setAdapter(songAdapter);

                songDao.getAllSongs(WelcomeActivity.currentMusician.id).observe(EditingPlayList.this, new Observer<List<SongDBS>>() {
                    @Override
                    public void onChanged(List<SongDBS> songDBS) {
                        if (songDBS != null) {
                            songList = songDBS;
                            List<String> songNames = new ArrayList<>();
                            for (SongDBS s : songDBS) {
                                songNames.add(s.songName);
                            }
                            songAdapter.clear();
                            songAdapter.addAll(songNames);
                            songAdapter.notifyDataSetChanged();
                        }
                    }
                });

                songSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                        if (songList != null && !songList.isEmpty()) {
                            selectedSongId = songList.get(position).songId;
                        }
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                        selectedSongId = 0;
                    }
                });

                builder.setPositiveButton("הוסף לפלייליסט", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        PlayListItem playListItem = new PlayListItem();
                        playListItem.playListId = selctedPlayList.playListId;
                        playListItem.itemType = "song";
                        playListItem.itemId = selectedSongId;
                        playListItem.musicianId = WelcomeActivity.currentMusician.id;
                        playListItem.itemOrder = adapter.getItemCount();
                        Thread addToPlayList = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                if (playListItemDAO.isItemExists(playListItem.itemType, playListItem.itemId, playListItem.musicianId, playListItem.playListId)) {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(EditingPlayList.this, "השיר כבר קיים", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } else {
                                    playListItemDAO.insertPlayListItem(playListItem);
                                }
                            }
                        });
                        addToPlayList.start();
                    }
                });
                builder.setNegativeButton("ביטול", null);
                builder.create().show();
            }
        });

        addText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addSong.setVisibility(View.GONE);
                addText.setVisibility(View.GONE);
                AlertDialog.Builder builder = new AlertDialog.Builder(EditingPlayList.this);
                View addTextToPlaylist = getLayoutInflater().inflate(R.layout.add_text, null);
                builder.setView(addTextToPlaylist);
                title = addTextToPlaylist.findViewById(R.id.title);
                text = addTextToPlaylist.findViewById(R.id.text);

                builder.setPositiveButton("הוסף", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (title.getText().toString().isEmpty() || text.getText().toString().isEmpty()) {
                            Toast.makeText(EditingPlayList.this, "נא למלא כותרת וטקסט", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        TextDBS textDBS = new TextDBS();
                        textDBS.textTitle = title.getText().toString();
                        textDBS.text = text.getText().toString();
                        textDBS.musicianId = WelcomeActivity.currentMusician.id;

                        Thread addTextThread = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                long generatedId = textDao.insertText(textDBS);
                                PlayListItem playListItem = new PlayListItem();
                                playListItem.musicianId = WelcomeActivity.currentMusician.id;
                                playListItem.itemType = "text";
                                playListItem.playListId = selctedPlayList.playListId;
                                playListItem.itemId = (int) generatedId;
                                playListItem.itemOrder = adapter.getItemCount();
                                playListItemDAO.insertPlayListItem(playListItem);
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(EditingPlayList.this, "הטקסט נוסף בהצלחה", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        });
                        addTextThread.start();
                    }
                });
                builder.setNegativeButton("ביטול", null);
                builder.create().show();
            }
        });

        mainLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addSong.setVisibility(View.GONE);
                addText.setVisibility(View.GONE);
            }
        });

        materialToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        Intent getIntent = getIntent();
        Thread getSelctedPlayList = new Thread(new Runnable() {
            @Override
            public void run() {
                selctedPlayList = playListDao.getPlayListById(getIntent.getIntExtra("id", 0));
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        editingName.setText(selctedPlayList.playListName.toString());
                    }
                });
            }
        });
        getSelctedPlayList.start();

        // שינוי של שם לפלייליסט
        editingName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(EditingPlayList.this);
                View editingPlayList = getLayoutInflater().inflate(R.layout.add_playlist_dialog, null);
                builder.setView(editingPlayList);
                playListName = editingPlayList.findViewById(R.id.playListName);
                playListName.setText(selctedPlayList.playListName.toString());
                builder.setPositiveButton("שנה", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        selctedPlayList.playListName = playListName.getText().toString();
                        editingName.setText(selctedPlayList.playListName.toString());
                        Thread editPlayList = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                playListDao.updatePlayList(selctedPlayList);
                            }
                        });
                        editPlayList.start();
                    }
                });
                builder.setNegativeButton("ביטול", null);
                builder.create().show();
            }
        });

        playListItemRC = findViewById(R.id.playListItemRC);
        playListItemRC.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(EditingPlayList.this));
        playListItemRC.setAdapter(adapter);

        int currentPlayListId = getIntent().getIntExtra("id", 0);
        allPlayListItemList = playListItemDAO.getItemsByPlaylist(currentPlayListId, WelcomeActivity.currentMusician.id);

        allPlayListItemList.observe(EditingPlayList.this, new Observer<List<PlayListItem>>() {
            @Override
            public void onChanged(List<PlayListItem> playListItems) {
                if (playListItems != null) {
                    adapter.setItems(playListItems);
                }
            }
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int itemPosition = viewHolder.getBindingAdapterPosition();
                AlertDialog.Builder builder = new AlertDialog.Builder(EditingPlayList.this);
                View addShow = getLayoutInflater().inflate(R.layout.clear, null);
                builder.setView(addShow);
                builder.setPositiveButton("אישור", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        PlayListItem playListItem = adapter.getItem(itemPosition);
                        if (playListItem.itemType.equals("song")) {
                            Thread deleteSong = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    playListItemDAO.deletePlayListItem(playListItem);
                                }
                            });
                            deleteSong.start();
                        }
                        if (playListItem.itemType.equals("text")) {
                            Thread deleteText = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    TextDBS textDBS = textDao.getTextById(playListItem.itemId, WelcomeActivity.currentMusician.id);
                                    if (textDBS != null) {
                                        playListItemDAO.deletePlayListItem(playListItem);
                                        textDao.Delete(textDBS);
                                    }
                                }
                            });
                            deleteText.start();
                        }
                    }
                });
                builder.setNegativeButton("ביטול", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        adapter.notifyItemChanged(itemPosition);
                    }
                });
                builder.create().show();
            }
        });
        itemTouchHelper.attachToRecyclerView(playListItemRC);
    }
}