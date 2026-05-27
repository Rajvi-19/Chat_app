package com.example.chat_app;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupChatActivity extends AppCompatActivity {

    private EditText messageInput;
    private ImageView sendButton;
    private RecyclerView recyclerView;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<MessageModel> messageList;
    private MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);

        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        recyclerView = findViewById(R.id.recyclerView);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadMessages();

        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {

        String msg = messageInput.getText().toString().trim();

        if (TextUtils.isEmpty(msg)) return;

        Map<String, Object> map = new HashMap<>();
        map.put("message", msg);
        map.put("senderId", auth.getCurrentUser().getUid());
        map.put("timestamp", System.currentTimeMillis());

        db.collection("group_messages").add(map);

        messageInput.setText("");
    }

    private void loadMessages() {

        db.collection("group_messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {

                    messageList.clear();

                    if (value != null) {
                        value.getDocuments().forEach(doc -> {
                            messageList.add(doc.toObject(MessageModel.class));
                        });
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}