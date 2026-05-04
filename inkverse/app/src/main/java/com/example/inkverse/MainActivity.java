package com.example.inkverse;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Default to the login screen since Firebase is not in use
        Intent intent = new Intent(MainActivity.this, login.class);
        startActivity(intent);

        // Finish this activity so the user can't go back to it
        finish();
    }
}
