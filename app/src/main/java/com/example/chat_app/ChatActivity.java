package com.example.chat_app;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

//import com.example.myapplication.MessageAdapter;
//import com.example.myapplication.MessageModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private EditText messageInput;
    private ImageView sendButton;
    private RecyclerView recyclerView;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<MessageModel> messageList;
    private MessageAdapter adapter;

    private String senderId, receiverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        recyclerView = findViewById(R.id.recyclerView);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        // ✅ FIX 1: prevent crash
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        senderId = user.getUid();
        receiverId = getIntent().getStringExtra("userId");

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadMessages();

        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {

        String message = messageInput.getText().toString().trim();

        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> msg = new HashMap<>();
        msg.put("message", message);
        msg.put("senderId", senderId);
        msg.put("receiverId", receiverId);
        msg.put("timestamp", System.currentTimeMillis());

        db.collection("messages")
                .add(msg)
                .addOnSuccessListener(documentReference -> messageInput.setText(""))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show()
                );
    }

    private void loadMessages() {

        db.collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {

                    if (error != null || value == null) return;

                    messageList.clear();

                    for (DocumentChange dc : value.getDocumentChanges()) {

                        MessageModel msg = dc.getDocument().toObject(MessageModel.class);

                        // ✅ FIX 2: null safety check
                        if (msg.getSenderId() == null || msg.getReceiverId() == null) continue;

                        if (
                                (msg.getSenderId().equals(senderId) && msg.getReceiverId().equals(receiverId)) ||
                                        (msg.getSenderId().equals(receiverId) && msg.getReceiverId().equals(senderId))
                        ) {
                            messageList.add(msg);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    // ✅ FIX 3: safe scroll
                    if (!messageList.isEmpty()) {
                        recyclerView.scrollToPosition(messageList.size() - 1);
                    }
                });
    }
}