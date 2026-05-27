package com.example.chat_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.chat_app.databinding.FragmentChatsBinding;

public class ChatsFragment extends Fragment {

    FragmentChatsBinding binding;

    public ChatsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentChatsBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }
}