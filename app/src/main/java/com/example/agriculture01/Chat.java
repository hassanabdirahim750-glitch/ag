package com.example.agriculture01;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class Chat extends AppCompatActivity {


    LinearLayout statusContainer;
    Button btnStatus;
    ImageButton btnsend;

    EditText editMessage;
    Button sendMessage;
    ListView listView;

    ChatHelper dbHelper;
    ArrayList<String> chatList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        statusContainer = findViewById(R.id.statusContainer);

        btnStatus = findViewById(R.id.btnStatus);
        btnsend = findViewById(R.id.btnSend);



        editMessage = findViewById(R.id.etMessage);


        listView = findViewById(R.id.listView);

        dbHelper = new ChatHelper(this);
        chatList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, chatList);


        btnStatus.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 2); // different request code
        });
        EditText etMessage = findViewById(R.id.etMessage);

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {

                String message = etMessage.getText().toString().trim();

                if (!message.isEmpty()) {
                    sendMessage(message);  // your method
                    etMessage.setText(""); // clear input
                }

                return true;
            }
            return false;
        });



        listView.setAdapter(adapter);

        loadStatus();

        loadMessages(); // load saved messages

        btnsend.setOnClickListener(v -> {
            String msg = editMessage.getText().toString();

            if (!msg.isEmpty()) {
                dbHelper.insertMessage(msg);
                chatList.add(msg);
                adapter.notifyDataSetChanged();
                editMessage.setText("");
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 2 && resultCode == RESULT_OK && data != null) {

            Uri imageUri = data.getData();

            dbHelper.insertStatus(imageUri.toString());
            addStatusView(imageUri.toString());
        }
    }
    private void sendMessage(String message) {
        dbHelper.insertMessage(message);
        chatList.add(message);
        adapter.notifyDataSetChanged();
    }


    private void addStatusView(String imagePath) {

        ImageView imageView = new ImageView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(200, 200);

        params.setMargins(10, 10, 10, 10);

        imageView.setLayoutParams(params);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        imageView.setImageURI(Uri.parse(imagePath));

        statusContainer.addView(imageView);
    }


    private void loadStatus() {
        Cursor cursor = dbHelper.getStatus();

        if (cursor.moveToFirst()) {
            do {
                addStatusView(cursor.getString(1));
            } while (cursor.moveToNext());
        }
    }


    private void loadMessages() {
        Cursor cursor = dbHelper.getMessages();

        if (cursor.moveToFirst()) {
            do {
                chatList.add(cursor.getString(1));
            } while (cursor.moveToNext());
        }
    }

}