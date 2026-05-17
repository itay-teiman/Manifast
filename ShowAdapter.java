package com.example.finalproject;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.PlaceDBS;
import com.example.finalproject.DBC.PlaceDao;
import com.example.finalproject.DBC.PlayListDBS;
import com.example.finalproject.DBC.PlayListDao;
import com.example.finalproject.DBC.ShowDBS;
import com.example.finalproject.DBC.ShowDao;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


public class ShowAdapter  extends ListAdapter<ShowDBS,ShowAdapter.ShowrViewHolder> {






    private PlaceDao placeDao;
    private PlayListDao playListDao;
    private ShowDao showDao;

    private ShowDBS selectShow;


     TextView dialogShowName;
     Button dialogDate;
     Button dialogTime;
     Spinner dialogPlacesSpinner;
     Spinner dialogPlayListSpinner;

    ArrayAdapter<String> placesAdapter;
    List<PlaceDBS> placeList = new ArrayList<>();

    ArrayAdapter<String> playListAdapter;
    List<PlayListDBS> currentPlayList = new ArrayList<>();


     Long  selctedDate;
     int  selecteTime;
     int selectedPlaceId;
     int  selectedPlayListId;

    Button dialogNotificationTime;
    int notificationTime;

    public  ShowAdapter (List<ShowDBS> show , Context context){


        super(new DiffUtil.ItemCallback<ShowDBS>() {
            @Override
            public boolean areItemsTheSame(@NonNull ShowDBS oldItem, @NonNull ShowDBS newItem) {

                return  oldItem.showId==newItem.showId;
            }

            @Override
            public boolean areContentsTheSame(@NonNull ShowDBS oldItem, @NonNull ShowDBS newItem) {
                return
                        oldItem.showName.equals(newItem.showName) &&
                        oldItem.time == newItem.time &&
                        oldItem.playListId == newItem.playListId &&
                        oldItem.placeId == newItem.placeId &&
                        oldItem.date == newItem.date &&
                        oldItem.rating == newItem.rating;
            }
        });


        AppDBS appDBS= AppDBS.getDatabase(context);
        this.placeDao= appDBS.placeDao();
        this.playListDao=appDBS.playListDao();
        this.showDao=appDBS.showDao();

    }







    @NonNull
    @Override
    public ShowrViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_rc,parent,false);
        ShowrViewHolder showrViewHolder= new ShowrViewHolder(view);



        return showrViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ShowAdapter.ShowrViewHolder holder, int position) {

        holder.showName.setText(getItem(position).showName);

        int hour = getItem(position).time/60;
        int min = getItem(position).time%60;



        // מעבר לתצוגת הפלייליסט
        holder.PlayListName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent moveToEditingPlayList= new Intent(view.getContext(),EditingPlayList.class);
                ShowDBS showDBS= getItem(position);
                moveToEditingPlayList.putExtra("id",showDBS.playListId);
                view.getContext().startActivity(moveToEditingPlayList);


            }
        });








        holder.showTime.setText(hour+" "+" שעות"+" "+min+" "+"דקות");

        String name;

        Thread getPlace= new Thread(new Runnable() {
            @Override
            public void run() {
                PlaceDBS placeDBS= new PlaceDBS();
                placeDBS=placeDao.getPlaceById(getItem(position).placeId);

                if(placeDBS!=null){

                    holder.locationPlain.setText(placeDBS.namePlace);

                }

            }
        });

        getPlace.start();


        Thread getPlayListName = new Thread(new Runnable() {
            @Override
            public void run() {

                int playlistIdFromShow = getItem(position).playListId;

                PlayListDBS playListDBS = playListDao.getPlayListById(playlistIdFromShow);

                if (playListDBS != null) {
                    String name = playListDBS.playListName;
                    // חובה להשתמש ב-post כדי לעדכן את ה-UI
                    holder.itemView.post(new Runnable() {
                        @Override
                        public void run() {
                            holder.PlayListName.setText(name);
                        }
                    });
                }
            }
        });
        getPlayListName.start();


        long date = getItem(position).date;


        java.text.SimpleDateFormat dateFormat= new java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.getDefault());
        holder.ShowDate.setText(dateFormat.format(new java.util.Date(date)));
//
//        holder.itemView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent goToEditingShow = new Intent(view.getContext(),EditingShow.class);
//                ShowDBS selectShow= show.get(holder.getBindingAdapterPosition());
//                goToEditingShow.putExtra("Name",selectShow.showName);
//                goToEditingShow.putExtra("Date", selectShow.date);
//                goToEditingShow.putExtra("id",selectShow.showId);
//
//
//
//
//
//                view.getContext().startActivity(goToEditingShow);
//
//
//            }
//        });




        // פתיחת אלרט דיאלוג לעריכה
        holder.itemView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {


                AlertDialog.Builder builder= new AlertDialog.Builder(view.getContext());
                // קבלת הפונקציה מהאקטיביטי המקושר
                LayoutInflater inflater = LayoutInflater.from(view.getContext());
                View editShow = inflater.inflate(R.layout.edit_show_dialog, null);
                builder.setView(editShow );
                java.text.SimpleDateFormat dateFormat=new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());

                dialogShowName=editShow.findViewById(R.id.dialogShowName);
                dialogDate=editShow.findViewById(R.id.dialogDate);
                dialogTime=editShow.findViewById(R.id.dialogTime);
                dialogPlacesSpinner=editShow.findViewById(R.id.dialogPlacesSpinner);
                dialogPlayListSpinner=editShow.findViewById(R.id.dialogPlayListSpinner);


                dialogNotificationTime = editShow.findViewById(R.id.dialogNotificationTime);
                notificationTime = getItem(position).notificationTime;

                int nHour = notificationTime / 60;
                int nMin = notificationTime % 60;
                dialogNotificationTime.setText(String.format("%02d:%02d", nHour, nMin));

                dialogNotificationTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        TimePickerDialog timePickerDialog = new TimePickerDialog(v.getContext(), new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hourSelect, int minuteSelect) {
                                notificationTime = (hourSelect * 60) + minuteSelect;
                                dialogNotificationTime.setText(String.format("%02d:%02d", hourSelect, minuteSelect));
                            }
                        }, nHour, nMin, true);
                        timePickerDialog.show();
                    }
                });


                selctedDate =getItem(position).date;
                selecteTime = getItem(position).time;
                selectedPlaceId =getItem(position).placeId;
                selectedPlayListId = getItem(position).playListId;
                String name= getItem(position).showName;





                placesAdapter= new ArrayAdapter<>(view.getContext(), android.R.layout.simple_spinner_item,new ArrayList<>());
                placesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                dialogPlacesSpinner.setAdapter(placesAdapter);


                playListAdapter= new ArrayAdapter<>(view.getContext(), android.R.layout.simple_spinner_item,new ArrayList<>());
                playListAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                dialogPlayListSpinner.setAdapter(playListAdapter);

                dialogShowName.setText(name);
                dialogDate.setText(dateFormat.format(new java.util.Date(selctedDate)));
                dialogTime.setText(selecteTime/60+":"+selecteTime%60);

                // (androidx.lifecycle.LifecycleOwner) view.getContext() מראה מתי האקטיביט פועלת ומתי לא
                placeDao.getAllPlaces(WelcomeActivity.currentMusician.id).observe((androidx.lifecycle.LifecycleOwner) view.getContext(), new Observer<List<PlaceDBS>>() {
                    @Override
                    public void onChanged(List<PlaceDBS> placeDBSList) {
                        if (placeDBSList != null) {
                            placeList = placeDBSList;
                            List<String> placeNames = new ArrayList<>();

                            int selectedIndex=0;
                            int conter=0;

                            for (PlaceDBS place : placeDBSList) {
                                placeNames.add(place.namePlace);

                                if(place.palceId==selectedPlaceId){
                                    selectedIndex=conter;
                                }

                                conter++;
                            }
                            placesAdapter.clear();
                            placesAdapter.addAll(placeNames);
                            placesAdapter.notifyDataSetChanged();

                            dialogPlacesSpinner.setSelection(selectedIndex);
                        }
                    }
                });


                playListDao.getAllPlayList(WelcomeActivity.currentMusician.id).observe((androidx.lifecycle.LifecycleOwner) view.getContext(), new Observer<List<PlayListDBS>>() {
                    @Override
                    public void onChanged(List<PlayListDBS> playListDBSList) {
                        if (playListDBSList != null) {
                            currentPlayList = playListDBSList;
                            List<String> playlistNames = new ArrayList<>();

                            int selectedIndex=0;
                            int conter=0;
                            for (PlayListDBS playlist : playListDBSList) {
                                playlistNames.add(playlist.playListName);
                                if(playlist.playListId==selectedPlayListId){
                                    selectedIndex=conter;
                                }

                                conter++;
                            }



                            playListAdapter.clear();
                            playListAdapter.addAll(playlistNames);
                            playListAdapter.notifyDataSetChanged();
                            dialogPlayListSpinner.setSelection(selectedIndex);

                        }
                    }
                });


                // הכנסת פליליסט להופעה
                dialogPlayListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if(currentPlayList!=null){
                            selectedPlayListId=currentPlayList.get(position).playListId;
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedPlayListId=0;
                    }
                });


                // הכנסת המקומות
                dialogPlacesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                        if( placeList!= null && !placeList.isEmpty()){
                            selectedPlaceId= placeList.get(position).palceId;
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedPlaceId = 0;
                    }
                });




                // עדכון ויזואלי של כל שדות קלט
                selectShow= getItem(position);

                // תאריך
                dialogDate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Calendar c = Calendar.getInstance();
                        if (selctedDate != null && selctedDate != 0) {
                            c.setTimeInMillis(selctedDate);
                        }


                        int  year= c.get(Calendar.YEAR);
                        int month=c.get(Calendar.MONTH);
                        int day= c.get(c.DAY_OF_MONTH);

                        DatePickerDialog datePickerDialog= new DatePickerDialog(view.getContext(), new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int selectedYear, int selectedMoth, int selectedDay) {
                                Calendar calendar=Calendar.getInstance();
                                calendar.set(selectedYear,selectedMoth,selectedDay);
                                selctedDate=calendar.getTimeInMillis();

                                // יש לשים פלוס אחד כי החודשים באנדרויד הם מ 0 עד 11
                                dialogDate.setText(selectedDay+"/"+(selectedMoth+1)+"/"+selectedYear);
                            }
                        }, year,month,day);

                        datePickerDialog.show();

                    }
                });


                // זמן
                dialogTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {




                        int  hour=0;
                        int  minute=0;

                        if (selecteTime != 0) {
                            hour = selecteTime / 60;
                            minute = selecteTime % 60;
                        } else {
                            Calendar c = Calendar.getInstance();
                            hour = c.get(Calendar.HOUR_OF_DAY);
                            minute = c.get(Calendar.MINUTE);
                        }

                        TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(), new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker timePicker, int hourSelect , int minuteSelect) {

                                selecteTime= (hourSelect*60)+minuteSelect;
                                dialogTime.setText(String.format("%02d:%02d", hourSelect, minuteSelect));
                            }
                        },hour,minute,true);


                        timePickerDialog.show();








                    }

                });


                builder.setPositiveButton("שנה", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ShowDBS updatedShow = new ShowDBS();
                        updatedShow.showId = selectShow.showId;
                        updatedShow.musicianId = selectShow.musicianId;
                        updatedShow.showName = dialogShowName.getText().toString();
                        updatedShow.date = selctedDate;
                        updatedShow.time = selecteTime;
                        updatedShow.placeId = selectedPlaceId;
                        updatedShow.playListId = selectedPlayListId;
                        updatedShow.rating = selectShow.rating;
                        updatedShow.notificationTime=notificationTime;

                        android.app.AlarmManager alarmManager= ( android.app.AlarmManager) view.getContext().getSystemService(Context.ALARM_SERVICE);

                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(selctedDate);
                        calendar.set(Calendar.HOUR_OF_DAY, notificationTime / 60);
                        calendar.set(Calendar.MINUTE, notificationTime % 60);
                        calendar.set(Calendar.SECOND, 0);
                        calendar.set(Calendar.MILLISECOND, 0);


                        Intent intent = new Intent(view.getContext(), MyBroadcastReceiver.class);
                        intent.putExtra("SHOW_NAME", updatedShow.showName);

                        int requestCode = (int) updatedShow.showId;
                        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
                                view.getContext(),
                                requestCode,
                                intent,
                                android.app.PendingIntent.FLAG_IMMUTABLE |android.app.PendingIntent.FLAG_UPDATE_CURRENT
                        );

                        if (alarmManager != null && calendar.getTimeInMillis() > System.currentTimeMillis()) {
                            alarmManager.cancel(pendingIntent);

                            // בדיקה איזו גרסת אנדרויד קיימת אם שש ומעלה או לא
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                            } else {
                                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                            }
                        }


                        Thread editShow= new Thread(new Runnable() {
                            @Override
                            public void run() {
                                showDao.update(updatedShow);
                            }
                        });

                        editShow.start();




                    }
                });
                builder.setNegativeButton("ביטול", null);
                builder.create().show();




            }
        });


        holder.showRatinBar.setRating((getItem(position).rating));

        holder.showRatinBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {


                // בדיקה האם המשתמש נגע בכוכבים

                if(fromUser){

                    ShowDBS showDBS= getItem(holder.getBindingAdapterPosition());
                    showDBS.rating=rating;

                    Thread setRating=new Thread(new Runnable() {
                        @Override
                        public void run() {
                            showDao.update(showDBS);
                        }
                    });

                    setRating.start();

                    Toast.makeText(ratingBar.getContext(), "דירוג עודכן ל: " + rating, Toast.LENGTH_SHORT).show();


                }

            }
        });




    }

    @Override
    public int getItemCount() {

        return this.getCurrentList().size();
    }

    // החזרת הופעה לפי מיקום
    public  ShowDBS getShow(int id){
        return this.getItem(id);
    }




    public class ShowrViewHolder extends  RecyclerView.ViewHolder{
        TextView showName;
        TextView ShowDate;
        TextView showTime;
        TextView locationPlain;
        TextView PlayListName;
        RatingBar showRatinBar;


        public ShowrViewHolder (@NonNull View itemView ){

            super(itemView);

            showName=itemView.findViewById(R.id.titleItem);
            ShowDate=itemView.findViewById(R.id.numberOfPepolePlain);
            showTime=itemView.findViewById(R.id.pricePlain);
            locationPlain=itemView.findViewById(R.id.locationPlain);
            PlayListName=itemView.findViewById(R.id.TextItem);
            showRatinBar=itemView.findViewById(R.id.showRatinBar);


        }

    }


    // עדכון הלקוחות
    public  void setShow(List<ShowDBS> show){
         super.submitList(show);

    }
}





