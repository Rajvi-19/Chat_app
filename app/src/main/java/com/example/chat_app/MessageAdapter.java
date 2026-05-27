package com.example.chat_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<MessageModel> messageList;
    private FirebaseAuth auth;

    public MessageAdapter(List<MessageModel> messageList) {

        // Prevent null list
        if (messageList != null) {
            this.messageList = messageList;
        } else {
            this.messageList = new ArrayList<>();
        }

        auth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);

        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {

        // Safety check
        if (position < 0 || position >= messageList.size()) {
            return;
        }

        MessageModel message = messageList.get(position);

        if (message == null) {
            return;
        }

        // Set message safely
        String text = message.getMessage();

        if (text != null) {
            holder.messageText.setText(text);
        } else {
            holder.messageText.setText("");
        }

        // Firebase user safety
        FirebaseUser currentUser = null;

        if (auth != null) {
            currentUser = auth.getCurrentUser();
        }

        if (currentUser == null) {
            return;
        }

        String currentUserId = currentUser.getUid();
        String senderId = message.getSenderId();

        // Sender / Receiver UI
        if (senderId != null && senderId.equals(currentUserId)) {

            holder.messageText.setBackgroundResource(R.drawable.bg_sender);

            holder.messageText.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);

        } else {

            holder.messageText.setBackgroundResource(R.drawable.bg_receiver);

            holder.messageText.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
        }
    }

    @Override
    public int getItemCount() {

        return messageList != null ? messageList.size() : 0;
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {

        TextView messageText;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            messageText = itemView.findViewById(R.id.messageText);

            // Extra safety
            if (messageText == null) {
                throw new RuntimeException("messageText TextView not found in item_message.xml");
            }
        }
    }
}