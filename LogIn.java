package com.example.finalproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.CurrentUserDBS;
import com.example.finalproject.DBC.CurrentUserDao;
import com.example.finalproject.DBC.MusicianDBS;

public class LogIn extends Fragment {


    public interface LoginLisnear{

        void moveToSignIn();
        void goToMenu();
    }

    LoginLisnear longLisnear;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View inflate = inflater.inflate(R.layout.login, container,false);
        // בדיקה האם האקטיביטי מכירה את הממשק
        if(getActivity() instanceof LoginLisnear){
            // הכנסת הממשק לאקטיביטי
            longLisnear=(LoginLisnear) getActivity();
        }else{
            // זריקת שגיאה במקרה של חוסר בממשק
            throw new RuntimeException(getActivity().toString()+" must implement SignListener");
        }

        return inflate;

    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText logInNamePlain=view.findViewById(R.id.logInNamePlain);
        Button logInButton=view.findViewById(R.id.logInButton);
        EditText logInPasswordPlain=view.findViewById(R.id.logInPasswordPlain);
        Button backToSignIn=view.findViewById(R.id.backToSignIn);

        AppDBS dateBase= AppDBS.getDatabase(getContext());
        MusicianDBS.MusicianDao musicianDao=dateBase.musicianDao();
        CurrentUserDao currentUserDao=dateBase.currentUserDao();


        backToSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(longLisnear!=null){
                    longLisnear.moveToSignIn();
                }

            }
        });


        logInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean flage = true;


                // בדיקה האם תווית השם ריקה
                if (logInNamePlain.getText().toString().isEmpty()) {

                    flage = false;
                    Toast.makeText(getContext(), "הכנס שם", Toast.LENGTH_SHORT).show();
                } else {


                    //בדיקה האם השם מעל שני התווים
                    if (logInNamePlain.length() < 3) {

                        Toast.makeText(getContext(), "שם צריך להיות מעל שני תווים", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }


                    boolean hasDigit = false;
                    // בדיקה האם יש מספרים
                    for (char c : logInNamePlain.getText().toString().toCharArray()) {

                        if (Character.isDigit(c)) {

                            hasDigit = true;

                        }


                    }


                    if (hasDigit) {

                        Toast.makeText(getContext(), " אסור לשים מספרים בשם", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }




                }


                // בדיקה האם הסיסמה ריקה

                if(logInPasswordPlain.getText().toString().isEmpty()){

                    Toast.makeText(getContext(), " יש למלא סיסמה", Toast.LENGTH_SHORT).show();
                    flage = false;

                }else{

                    // בדיקה האם אורך הסיסמה מעל 8 תווים
                    if(logInPasswordPlain.length()<8){

                        Toast.makeText(getContext(), " סיסמה צריכה להיות לפחות 8 תווים", Toast.LENGTH_SHORT).show();
                        flage = false;

                    }

                    // בדיקה האם יש רווח בסיסמה
                    if(logInPasswordPlain.getText().toString().contains(" ")){
                        Toast.makeText(getContext(), "אסור רווחים בסיסמה", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }




                    boolean hasDigit=false;
                    boolean hasUpperCase=false;
                    for( char c: logInPasswordPlain.getText().toString().toCharArray() ){

                        // בדיקה האם הסיסמה מכילה מספר
                        if(Character.isDigit(c)){

                            hasDigit=true;

                        }

                        if(Character.isUpperCase(c)){
                            hasUpperCase=true;

                        }

                    }

                    if(!hasDigit){
                        Toast.makeText(getContext(), " סיסמה חייבת להכיל מספר", Toast.LENGTH_SHORT).show();
                        flage = false;

                    }

                    if(!hasUpperCase){

                        Toast.makeText(getContext(), " סיסמה חייבת להכיל אות גדולה", Toast.LENGTH_SHORT).show();
                        flage = false;

                    }



                }

                // בדיקה מול ה DBS
                if(flage){
                    String name= logInNamePlain.getText().toString().trim().toLowerCase();
                    String Password= logInPasswordPlain.getText().toString();

                    MusicianDBS musicianDBS= new MusicianDBS();
                    musicianDBS.name=name;
                    musicianDBS.password=Password;
                    WelcomeActivity.currentMusician=musicianDBS;






                    Thread chaek= new Thread(new Runnable() {
                        @Override
                        public void run() {
                            MusicianDBS user =musicianDao.getMusicianByName(name);

                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if(user==null) {
                                            Toast.makeText(getContext(), "המשתמש לא קיים", Toast.LENGTH_SHORT).show();
                                        }else if (!user.password.equals(Password)) {


                                                Toast.makeText(getContext(), " סיסמה שגויה", Toast.LENGTH_SHORT).show();

                                        }else{




                                            Thread saveUser= new Thread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    CurrentUserDBS currentUserDBS= new CurrentUserDBS();
                                                    currentUserDBS.musicianId=user.id;
                                                    currentUserDao.insertCurrentUser(currentUserDBS);


                                                    getActivity().runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            WelcomeActivity.currentMusician=user;
                                                            longLisnear.goToMenu();
                                                        }
                                                    });

                                                }
                                            });

                                            saveUser.start();





                                        }
                                    }
                                });










                        }
                    });

                    chaek.start();


                }







            }
        });





    }
}

