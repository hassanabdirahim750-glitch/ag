package com.example.agriculture01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class Products extends AppCompatActivity {

    MaterialCardView cardLivestock, cardvegetable;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_products);

        cardLivestock = findViewById(R.id.liv1);
        cardvegetable = findViewById(R.id.v1);


        cardLivestock.setOnClickListener(v -> {
            startActivity(new Intent(this, Livestock.class));
            finish();

        });


        cardvegetable.setOnClickListener(v -> {
            startActivity(new Intent(this, Vegetable.class));
            finish();

        });
    }

}