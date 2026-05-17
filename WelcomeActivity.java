package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.finalproject.DBC.MusicianDBS;


public class WelcomeActivity extends AppCompatActivity implements SignIn.SignInListener, LogIn.LoginLisnear {
    public  static MusicianDBS currentMusician;

    // יצירת מופע של אובייקט ההרשמה
    SignIn signIn= new SignIn();
    LogIn logIn= new LogIn();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);



        //   Fragmen שמנהל את כל ה באקטיביטי הנוכחי  Fragmen שקיימים
        FragmentManager fragmentManager= getSupportFragmentManager();
        // קבלת אוסף של פקודות שהפגמנט יכול לבצע
        FragmentTransaction transaction= fragmentManager.beginTransaction();



        //   מקבלת את מיקום הפרגמנט במסך מחלקת ההרשמה כלומר ה oncreat על מנת ליצור את התצוגה ושם על מנת לעשות פעולות עם הפרגמנט
        transaction.replace(R.id.signIn_fragment,logIn,"logIn");

        // הפעלה של הההצגה
        transaction.commit();







    }


    @Override
    public void changeFragmentToLogIn() {

        FragmentManager fragmentManager= getSupportFragmentManager();

        FragmentTransaction transaction= fragmentManager.beginTransaction();

        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);

        transaction.replace(R.id.signIn_fragment, logIn,"logIn");
        transaction.commit();



    }

//    @Override
//    public void goTomenu() {
//        Intent GoTomenu=new Intent(WelcomeActivity.this,MenuActivity.class);
//        startActivity(GoTomenu);
//    }

    @Override
    public void moveToSignIn() {
        FragmentManager fragmentManager= getSupportFragmentManager();

        FragmentTransaction transaction= fragmentManager.beginTransaction();

        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);

        transaction.replace(R.id.signIn_fragment, signIn,"sighIn");
        transaction.commit();
    }

    @Override
    public void goToMenu() {

        Intent GoToMenu = new Intent(WelcomeActivity.this,MenuActivity.class);
        startActivity(GoToMenu);

    }
}