package com.example.chat_app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private List<UserModel> userList;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.usersRecyclerView);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        // ✅ FIX 1: prevent crash
        if (user == null) {
            finish();
            return;
        }

        currentUserId = user.getUid();

        userList = new ArrayList<>();
        adapter = new UserAdapter(this, userList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {

        db.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    userList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        UserModel user = doc.toObject(UserModel.class);

                        // ✅ FIX 2: null safety
                        if (user == null || user.getUserId() == null) continue;

                        // Don't show current user
                        if (!user.getUserId().equals(currentUserId)) {
                            userList.add(user);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}