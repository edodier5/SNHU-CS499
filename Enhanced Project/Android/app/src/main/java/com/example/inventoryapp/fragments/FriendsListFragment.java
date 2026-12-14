package com.example.inventoryapp.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.R;
import com.example.inventoryapp.adapters.FriendAdapter;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.FriendModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FriendsListFragment extends Fragment {
    private DbApiClient.ApiInterface api;
    private FriendAdapter friendAdapter;
    private List<FriendModel> friendList;
    private FriendModel friend;
    private CardView searchScreen;
    private EditText usernameField;

    public FriendsListFragment() {
        super(R.layout.fragment_friends_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        api = DbApiClient.getApiInterface(requireContext());
        friendList = new ArrayList<>();
        friend = new FriendModel("","");
        super.onViewCreated(view, savedInstanceState);


        // Open Search Pop up Screen
        ImageButton plusButton = view.findViewById(R.id.imageButtonAddFriendPopUp);
        searchScreen = view.findViewById(R.id.cardViewSearchScreen);
        plusButton.setOnClickListener(v -> {
            searchScreen.setVisibility(View.VISIBLE);
        });
        // Close Search Pop up Screen
        ImageButton exitSearchButton = view.findViewById(R.id.imageButtonExitSearchScreen);
        exitSearchButton.setOnClickListener(v -> {
            searchScreen.setVisibility(View.GONE);
        });
        // Call method to add friend
        MaterialButton addFriendButton = view.findViewById(R.id.buttonAddFriend);
        usernameField = view.findViewById(R.id.editTextUsername);
        addFriendButton.setOnClickListener(v -> {
            addFriend();
        });


        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewFriendDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        //Monitor for user clicking item in RecyclerView and use choice to remove friend
        friendAdapter = new FriendAdapter(requireContext(), friendList);
        recyclerView.setAdapter(friendAdapter);

        getFriendsListPageData();
    }

    public void addFriend() {
        friend.setUsername(usernameField.getText().toString());
        searchScreen.setVisibility(View.GONE);

        api.addFriend(friend).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(),
                            "Friend has been added!",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to add friend",
                            Toast.LENGTH_SHORT).show();
                }
                getFriendsListPageData();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to add friend",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void getFriendsListPageData(){
        // Get users Account Information
        api.getUsersFriends().enqueue(new Callback<List<FriendModel>>() {
            @Override
            public void onResponse(Call<List<FriendModel>> call, Response<List<FriendModel>> response) {
                if (response.isSuccessful()) {
                    friendList.clear();
                    friendList.addAll(response.body());
                    friendAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get account inventories",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<FriendModel>> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to load friends",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
