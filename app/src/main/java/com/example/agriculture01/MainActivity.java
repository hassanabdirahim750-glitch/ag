package com.example.agriculture01;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    Button Login, Register;
    PakashDbhelper db;
    EditText edtEmail, edtpassword;
    TextView mkt, fruits, Livestock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        SharedPreferences sp = getSharedPreferences("MyApp", MODE_PRIVATE);
        String savedEmail = sp.getString("email", null);

        if (savedEmail != null && !savedEmail.isEmpty()) {
            // User is already logged in, skip to Products page
            startActivity(new Intent(MainActivity.this, VideoFeedActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activitymain);

        db = new PakashDbhelper(this);

        edtEmail = findViewById(R.id.edtEmailLogin);
        edtpassword = findViewById(R.id.edtPasswordLogin);
        Login = findViewById(R.id.btnLogin);
        Register = findViewById(R.id.btnRegister);

        // Auto-fill saved login details if user email exists
        String savedUserEmail = sp.getString("saved_email", "");
        String savedUserPass = sp.getString("saved_password", "");
        if (!savedUserEmail.isEmpty()) {
            edtEmail.setText(savedUserEmail);
        }
        if (!savedUserPass.isEmpty()) {
            edtpassword.setText(savedUserPass);
        }

        Login.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtpassword.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = sp.edit();
            editor.putString("email", email);
            editor.putString("saved_email", email);
            if (!password.isEmpty()) {
                editor.putString("saved_password", password);
            }
            editor.apply();

            // Insert into DB if not exists
            if (!db.checkuser(email, password)) {
                SQLiteDatabase database = db.getWritableDatabase();
                ContentValues cv = new ContentValues();
                cv.put("email", email);
                cv.put("password", password);
                database.insert("users", null, cv);
            }

            Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, VideoFeedActivity.class));
            finish();
        });

        Register.setOnClickListener(v -> {
            startActivity(new Intent(this, Home.class));
            // Usually we don't finish() here if we want users to be able to come back to login
        });
    }


    public void onBackPressedDispatcher() {
        new AlertDialog.Builder(this)
                .setTitle("Exit")
                .setMessage("Are you sure you want to go back?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show();
    }
}
