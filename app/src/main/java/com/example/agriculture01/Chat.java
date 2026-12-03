package com.example.agriculture01;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.ArrayList;

public class Chat extends AppCompatActivity {

    private LinearLayout suggestionsContainer;
    private ImageView btngallery;
    private ImageButton btnVoice, btnMenu;
    private TextView tvTypingIndicator;

    private EditText editMessage;
    private ListView listView;

    private ChatHelper dbHelper;
    private PakashDbhelper dbPakash;
    private ArrayList<String> chatList;
    private ArrayAdapter<String> adapter;

    private MediaRecorder recorder = null;
    private String fileName = null;
    private boolean isRecording = false;
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;

    private final Handler typingHandler = new Handler(Looper.getMainLooper());
    private final Runnable typingRunnable = () -> tvTypingIndicator.setVisibility(View.GONE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        btngallery = findViewById(R.id.btngallery1);
        setContentView(R.layout.activity_chat);

        // Initialize UI components
        suggestionsContainer = findViewById(R.id.suggestionsContainer);
        btnVoice = findViewById(R.id.btnVoice);
        btnMenu = findViewById(R.id.btnMenu); 
        tvTypingIndicator = findViewById(R.id.tvTypingIndicator);

        editMessage = findViewById(R.id.etMessage);
        listView = findViewById(R.id.listView);

        dbPakash = new PakashDbhelper(this);
        dbHelper = new ChatHelper(this);
        chatList = new ArrayList<>();

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, chatList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = view.findViewById(android.R.id.text1);
                if (textView != null) {
                    textView.setTextColor(Color.BLACK);
                    textView.setTextSize(15);
                    textView.setTypeface(null, Typeface.BOLD);
                }
                return view;
            }
        };
        listView.setAdapter(adapter);

        if (getExternalCacheDir() != null) {
            fileName = getExternalCacheDir().getAbsolutePath() + "/audiorecord.3gp";
        }

        // Setup Chat Suggestions
        setupTapsSuggestions();

        // Click Listeners
        btnMenu.setOnClickListener(this::showChatMenu);
        btngallery.setOnClickListener(v -> openGallery());

        editMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessageFromInput();
                return true;
            }
            return false;
        });

        editMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    tvTypingIndicator.setVisibility(View.VISIBLE);
                    typingHandler.removeCallbacks(typingRunnable);
                    typingHandler.postDelayed(typingRunnable, 2000);
                } else {
                    tvTypingIndicator.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String msg = chatList.get(position);
            new AlertDialog.Builder(Chat.this)
                    .setTitle("Delete Message")
                    .setMessage("Do you want to delete this message?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteMessage(msg);
                        loadMessages();
                        Toast.makeText(Chat.this, "Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnVoice.setOnClickListener(v -> {
            if (!isRecording) {
                if (checkPermission()) {
                    startRecording();
                    btnVoice.setImageResource(android.R.drawable.ic_media_pause);
                    Toast.makeText(this, "Recording started...", Toast.LENGTH_SHORT).show();
                } else {
                    requestPermission();
                }
            } else {
                stopRecording();
                btnVoice.setImageResource(android.R.drawable.ic_btn_speak_now);
                Toast.makeText(this, "Recording saved", Toast.LENGTH_SHORT).show();
                sendMessage("[Voice Note Sent]");
            }
            isRecording = !isRecording;
        });

        loadMessages();
        setupNavigation();
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.chatBottomNavigation);
        if (nav != null) {
            nav.setSelectedItemId(R.id.nav_chat);
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, VideoFeedActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_chat) {
                    return true;
                } else if (id == R.id.nav_market) {
                    startActivity(new Intent(this, MarketplaceActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_location) {
                    startActivity(new Intent(this, MapsActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    /**
     * Initializes the Agriculture quick-tap suggestions chips.
     */
    private void setupTapsSuggestions() {
        if (suggestionsContainer == null) return;
        suggestionsContainer.removeAllViews();

        String[] suggestions = {
                "Latest Market Prices",
                "Weather Update",
                "Pest Identification",
                "Fertilizer Guide",
                "Soil Testing Help",
                "Irrigation Tips",
                "Talk to Agri-Expert"
        };

        for (String text : suggestions) {
            MaterialButton chip = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            chip.setLayoutParams(params);
            chip.setText(text);
            chip.setAllCaps(false);
            chip.setTextSize(12);
            chip.setCornerRadius(40);
            chip.setPadding(32, 0, 32, 0);
            chip.setOnClickListener(v -> {
                sendMessage(text);
                Toast.makeText(this, "Searching: " + text, Toast.LENGTH_SHORT).show();
            });
            suggestionsContainer.addView(chip);
        }
    }

    private void showChatMenu(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenuInflater().inflate(R.menu.chat_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_audio_call) {
                Toast.makeText(this, "Starting Audio Call...", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.menu_video_call) {
                Toast.makeText(this, "Starting Video Call...", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.menu_mute) {
                Toast.makeText(this, "Chat muted", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.menu_block) {
                showBlockDialog();
                return true;
            } else if (id == R.id.menu_delete_chat) {
                showDeleteChatDialog();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showBlockDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Block User")
                .setMessage("Are you sure you want to block this user?")
                .setPositiveButton("Block", (dialog, which) -> {
                    Toast.makeText(this, "User has been blocked", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteChatDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete History")
                .setMessage("This will clear all messages in this conversation. Continue?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.clearMessages();
                    loadMessages();
                    Toast.makeText(this, "Chat history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        startActivityForResult(intent, 2);
    }

    private void sendMessageFromInput() {
        String msg = editMessage.getText().toString().trim();
        if (!msg.isEmpty()) {
            sendMessage(msg);
            editMessage.setText("");
            tvTypingIndicator.setVisibility(View.GONE);
            typingHandler.removeCallbacks(typingRunnable);
        }
    }

    private void sendMessage(String msg) {
        if (dbHelper.insertMessage(msg)) {
            loadMessages();
            hideKeyboard();
        }
    }

    private void loadMessages() {
        chatList.clear();
        Cursor cursor = dbHelper.getMessages();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                chatList.add(cursor.getString(1)); // Index 1 is the 'message' column
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        listView.setSelection(adapter.getCount() - 1);
    }

    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
    }

    private void startRecording() {
        recorder = new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        recorder.setOutputFile(fileName);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        try {
            recorder.prepare();
            recorder.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void stopRecording() {
        if (recorder != null) {
            try {
                recorder.stop();
            } catch (RuntimeException stopException) {
                // handle cleanup
            }
            recorder.release();
            recorder = null;
        }
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2 && resultCode == RESULT_OK && data != null) {
            Uri selectedMedia = data.getData();
            if (selectedMedia != null) {
                Toast.makeText(this, "Media Selected", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
