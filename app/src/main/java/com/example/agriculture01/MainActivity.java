package com.example.agriculture01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    Button Login,Register;
    PakashDbhelper db;
    EditText edtEmail,edtpassword;
    TextView mkt,fruits,Livestock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activitymain);


        db=new PakashDbhelper(this);
        //mkt=findViewById(R.id.mkt);
        //fruits=findViewById(R.id.main1);
        //Livestock=findViewById(R.id.main2);


        edtEmail=findViewById(R.id.edtEmailLogin);
        edtpassword=findViewById(R.id.edtPasswordLogin);
        Login=findViewById(R.id.btnLogin);
        Register=findViewById(R.id.btnRegister);



        Login.setOnClickListener(v -> {
            //mkt.setOnClickListener(getCurrentFocus().getLocationInSurface());
            String email = edtEmail.getText().toString();
            String password = edtpassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = db.checkuser(email, password);
            if (success) {
                Toast.makeText(this, "Login successfully!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, Products.class));
                finish();


            }
        });
        Register.setOnClickListener(v-> {
            startActivity(new Intent(this, Home.class));
            finish();
        });

        }
    }
