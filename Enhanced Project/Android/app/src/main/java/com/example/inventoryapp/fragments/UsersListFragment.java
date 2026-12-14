package com.example.inventoryapp.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.R;
import com.example.inventoryapp.activities.MainActivity;
import com.example.inventoryapp.adapters.UserAdapter;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.FriendModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersListFragment extends Fragment {
    private DbApiClient.ApiInterface api;
    private UserAdapter userAdapter;
    private List<FriendModel> userList;
    private FriendModel user;
    private CardView searchScreen;
    private EditText usernameField;
    private Long currentInventoryID;

    public UsersListFragment() {
        super(R.layout.fragment_friends_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        api = DbApiClient.getApiInterface(requireContext());
        userList = new ArrayList<>();
        user = new FriendModel("","");
        currentInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
        super.onViewCreated(view, savedInstanceState);

        // Update page labels to fit context
        TextView pageLabel = view.findViewById(R.id.textViewFriendsListPageLabel);
        pageLabel.setText(R.string.UsersListScreen_header);
        TextView searchLabel = view.findViewById(R.id.textViewFriendsSearchLabel);
        searchLabel.setText(R.string.UsersListSearch_text);
        Button searchButton = view.findViewById(R.id.buttonAddFriend);
        searchButton.setText(R.string.AddUser_button);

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

        // Call method to add User to inventory
        usernameField = view.findViewById(R.id.editTextUsername);
        searchButton.setOnClickListener(v -> {
            addUserToInventory();
        });

        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewFriendDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Monitor for user clicking item in RecyclerView and use choice to remove user from inventory
        userAdapter = new UserAdapter(requireContext(), userList, currentInventoryID);
        recyclerView.setAdapter(userAdapter);

        getUsersListPageData();
    }

    public void addUserToInventory() {
        user.setUsername(usernameField.getText().toString());
        searchScreen.setVisibility(View.GONE);

        api.addUserToInventory(currentInventoryID, user).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {

                    Toast.makeText(requireContext(),
                            "Friend has been added to inventory!",
                            Toast.LENGTH_SHORT).show();
                } else if (response.code() == 403) {
                    Toast.makeText(requireContext(),
                            "User must be an account friend",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to add friend to inventory",
                            Toast.LENGTH_SHORT).show();
                }
                getUsersListPageData();
            }
            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to add friend to inventory" + throwable.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void getUsersListPageData(){
        // Get users Account Information
        api.getUsersOfInventory(currentInventoryID).enqueue(new Callback<List<FriendModel>>() {
            @Override
            public void onResponse(Call<List<FriendModel>> call, Response<List<FriendModel>> response) {
                if (response.isSuccessful()) {
                    userList.clear();
                    userList.addAll(response.body());
                    userAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get inventory users",
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<FriendModel>> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to get inventory users",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
