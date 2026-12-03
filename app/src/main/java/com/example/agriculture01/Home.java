package com.example.agriculture01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class Home extends AppCompatActivity {
    EditText ed0, ed1, edphone;
    Button btn4;
    PakashDbhelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ed0 = findViewById(R.id.edEmail);
        ed1 = findViewById(R.id.password);
        edphone = findViewById(R.id.edPhone);
        btn4 = findViewById(R.id.btnRegister1);
        db = new PakashDbhelper(this);

        btn4.setOnClickListener(v -> {
            String EM = ed0.getText().toString();
            String EW = ed1.getText().toString();
            String EP = edphone.getText().toString();

            if (EM.isEmpty() || EW.isEmpty() || EP.isEmpty()) {
                Toast.makeText(this, "fill All spaces", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.registerUser(EM, EP, EW);
            if (success) {
                // Save session & credentials immediately after successful registration
                SharedPreferences sp = getSharedPreferences("MyApp", MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                editor.putString("email", EM);
                editor.putString("saved_email", EM);
                editor.putString("saved_password", EW);
                editor.apply();

                Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                
                // Go direct to Agri-1 Video Feed
                startActivity(new Intent(Home.this, VideoFeedActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Registration failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
