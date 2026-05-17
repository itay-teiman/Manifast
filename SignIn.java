package com.example.finalproject;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.finalproject.DBC.AppDBS;
import com.example.finalproject.DBC.MusicianDBS;


public class SignIn extends Fragment {

    boolean nameIsExiste=false;

    public interface SignInListener{
        void changeFragmentToLogIn();



    }

    SignInListener signInListener;



    //   פעולה היוצרת מופע של תצוגה במקרה שלנו מסך הרשמה
    //    בעזרת קבלה של מסמך XML סוג תצוגה ואיפה הוא נשמר
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View inflate = inflater.inflate(R.layout.sign_in_layout, container,false);



        // בדיקה האם האקטיביטי מכירה את הממשק
        if(getActivity() instanceof SignInListener){

            // הכנסת הממשק לאקטיביטי
            signInListener=(SignInListener) getActivity();

        }else{
            // זריקת שגיאה במקרה של חוסר בממשק
             throw new RuntimeException(getActivity().toString()+" must implement SignListener");

        }



        return inflate;

    }





    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button moveToLogin= view.findViewById(R.id.Login);
        Button send=view.findViewById(R.id.send);
        EditText namePlain= view.findViewById(R.id.NamePlain);
        EditText passwordPlain= view.findViewById(R.id.passwordPlain);
        EditText passwordCheckPlain= view.findViewById(R.id.PasswordCheckPlain);
        TextView details= view.findViewById(R.id.details);

        // הבאת הDBS
        AppDBS database= AppDBS.getDatabase(getContext());
        // קבלת ה dao
         MusicianDBS.MusicianDao musicianDao=database.musicianDao();

        moveToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(signInListener!=null){
                    signInListener.changeFragmentToLogIn();
                }

            }
        });




//
        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean flage=true;



                // בדיקה האם תווית השם ריקה
                if(namePlain.getText().toString().isEmpty()) {

                    flage=false;
                    Toast.makeText(getContext(), "הכנס שם", Toast.LENGTH_SHORT).show();
                }else {



                    //בדיקה האם השם מעל שני התווים
                    if (namePlain.length() < 3) {

                        Toast.makeText(getContext(), "שם צריך להיות מעל שני תווים", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }

                    boolean hasDigit=false;
                    // בדיקה האם יש מספרים
                    for( char c: namePlain.getText().toString().toCharArray() ){

                        if(Character.isDigit(c)){

                            hasDigit=true;

                        }



                    }


                    if(hasDigit){

                        Toast.makeText(getContext(), " אסור לשים מספרים בשם", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }









         
                }

                // בדיקה האם הסיסמה ריקה

                if(passwordPlain.getText().toString().isEmpty()){

                    Toast.makeText(getContext(), " יש למלא סיסמה", Toast.LENGTH_SHORT).show();
                    flage = false;

                }else{

                    // בדיקה האם אורך הסיסמה מעל 8 תווים
                    if(passwordPlain.length()<8){

                        Toast.makeText(getContext(), " סיסמה צריכה להיות לפחות 8 תווים", Toast.LENGTH_SHORT).show();
                        flage = false;

                    }

                    // בדיקה האם יש רווח בסיסמה
                    if(passwordPlain.getText().toString().contains(" ")){
                        Toast.makeText(getContext(), "אסור רווחים בסיסמה", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }


                    boolean hasDigit=false;
                    boolean hasUpperCase=false;
                    for( char c: passwordPlain.getText().toString().toCharArray() ){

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

                // בדיקה האם אימות הסיסמה ריק
                if(passwordCheckPlain.getText().toString().isEmpty()){

                    Toast.makeText(getContext(), " יש לאמת את הסיסמה ", Toast.LENGTH_SHORT).show();
                    flage = false;
                }else{

                    // בדיקה האם הסיסמאות זהות
                    if(!passwordCheckPlain.getText().toString().equals(passwordPlain.getText().toString())){

                        Toast.makeText(getContext(), " הסיסמאות לא זהות ", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }
                    // בדיקה האם יש רווח בסיסמה
                    if(passwordCheckPlain.getText().toString().contains(" ")){
                        Toast.makeText(getContext(), "אסור רווחים בסיסמה", Toast.LENGTH_SHORT).show();
                        flage = false;
                    }

                }






                if(flage){


                    AlertDialog.Builder builder= new AlertDialog.Builder(getContext());

                    builder.setTitle("אישור פרטי ההרשמה");
                    builder.setMessage( "שם: "  +" \n"+ namePlain.getText().toString()+"\n"+" סיסמה:"  +"\n "+ passwordPlain.getText().toString());

                    builder.setPositiveButton("כן", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {

                            String name= namePlain.getText().toString().trim().toLowerCase();
                            String password= passwordPlain.getText().toString();

                            Thread add = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    MusicianDBS musicianDBS= new MusicianDBS();
                                    musicianDBS.name=name;
                                    musicianDBS.password=password;

                                    musicianDao.insertMusician(musicianDBS);

                                }
                            });
                            add.start();
                            signInListener.changeFragmentToLogIn();



                        }
                    });


                    builder.setNegativeButton(    "תקן את הפרטים" , null);

                    // בדיקה האם השם קיים

                    Thread cheak= new Thread(new Runnable() {
                        @Override
                        public void run() {

                            boolean exists=musicianDao.isMusicianDBSExists(namePlain.getText().toString());

//

                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if(exists) {
                                            Toast.makeText(getContext(), " השם כבר קיים ", Toast.LENGTH_SHORT).show();
                                        }else{

                                            builder.show();
                                        }


                                    }
                                });



                        }
                    });
                    cheak.start();






                }








            }






        });



    }


    // מחיקת הקשר בין הפרגמנט לאקטיביטי על מנת ליצור מעבר חלק
    @Override
    public void onDetach() {
        super.onDetach();
        signInListener= null;
    }
}
