package com.example.agriculture01;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity2 extends AppCompatActivity {

    private ImageButton btnBack;
    private Button btnChangePhoto, btnOpenChat, btnChangePassword, btnLogout, btnUpload;
    private ImageView imagePreview;
    private TextView tvUsername;

    private PakashDbhelper db;
    private SharedPreferences sp;
    private String email;

    static final int PICK_IMAGE = 102;
    static final int PICK_VIDEO = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Using activity_settings layout as per Setting 1
        setContentView(R.layout.activity_settings);
        // Initialize Helpers
        db = new PakashDbhelper(this);
        sp = getSharedPreferences("MyApp", MODE_PRIVATE);
        email = sp.getString("email", "");

        // Initialize Views from activity_settings.xml
        imagePreview = findViewById(R.id.profileImage);
        tvUsername = findViewById(R.id.username);
        btnBack = findViewById(R.id.btnBack);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnUpload = findViewById(R.id.btnUpload);
        btnOpenChat = findViewById(R.id.btnOpenChat);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        // Load User Data
        if (email != null && !email.isEmpty()) {
            String usernameOnly = email.split("@")[0];
            tvUsername.setText("@" + usernameOnly);
            String savedImage = db.getProfileImage(email);
            if (savedImage != null) {
                try {
                    imagePreview.setImageURI(Uri.parse(savedImage));
                } catch (Exception e) {
                    imagePreview.setImageResource(R.drawable.ic_launcher_foreground);
                }
            }
        }

        // Click Listeners
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnChangePhoto != null) btnChangePhoto.setOnClickListener(v -> openImageGallery());

        if (btnUpload != null) btnUpload.setOnClickListener(v -> openVideoGallery());

        if (btnOpenChat != null) {
            btnOpenChat.setOnClickListener(v -> {
                startActivity(new Intent(this, Chat.class));
            });
        }

        if (btnChangePassword != null) btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                SharedPreferences.Editor editor = sp.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    private void openImageGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE);
    }

    private void openVideoGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("video/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_VIDEO);
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);

        EditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        Button btnSave = dialogView.findViewById(R.id.btnSavePassword);

        AlertDialog dialog = builder.create();

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String newPass = etNewPassword.getText().toString().trim();
                if (!newPass.isEmpty()) {
                    updatePasswordInDb(newPass);
                    dialog.dismiss();
                } else {
                    etNewPassword.setError("Password cannot be empty");
                }
            });
        }

        dialog.show();
    }

    private void updatePasswordInDb(String newPass) {
        android.database.sqlite.SQLiteDatabase database = db.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("password", newPass);
        int result = database.update("users", cv, "email=?", new String[]{email});
        if (result > 0) {
            Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                if (requestCode == PICK_IMAGE) {
                    db.updateProfileImage(email, uri.toString());
                    imagePreview.setImageURI(uri);
                    Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
                } else if (requestCode == PICK_VIDEO) {
                    // Fixed: Added the missing 5th parameter "General" for category
                    db.insertVideo(email, uri.toString(), "Farmer Post", "video", "General");
                    Toast.makeText(this, "Video upload successful", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
