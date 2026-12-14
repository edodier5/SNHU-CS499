package com.example.inventoryapp.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.adapters.InventoryAdapter;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.FriendModel;
import com.example.inventoryapp.models.InventoryItemModel;
import com.example.inventoryapp.models.InventoryModel;
import com.example.inventoryapp.R;
import com.example.inventoryapp.activities.MainActivity;
import com.example.inventoryapp.models.requests.AccountRegistrationRequest;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private DbApiClient.ApiInterface api;
    private List<InventoryModel> inventoryList;
    private InventoryAdapter inventoryAdapter;
    private List<FriendModel> friendList;
    private AccountRegistrationRequest account;
    private Long currentInventoryID;
    private TextView profileName;
    private Button friendsButton;
    private Button inventoryButton;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        api = DbApiClient.getApiInterface(requireContext());
        account = new AccountRegistrationRequest("","","","","");
        inventoryList = new ArrayList<>();
        friendList = new ArrayList<>();
        currentInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
        super.onViewCreated(view, savedInstanceState);

        // Update Profile name and information at top of screen
        profileName = view.findViewById(R.id.textViewDisplayName);
        friendsButton = view.findViewById(R.id.buttonFriendCount);
        inventoryButton = view.findViewById(R.id.buttonInventoryCount);
        updateLabels();

        // Listen for and open FriendsList Fragment
        friendsButton.setOnClickListener(v -> {
            Fragment frag = new FriendsListFragment();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, frag)
                    .commit();
        });

        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewInventoriesDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        //Monitor for user clicking item in RecyclerView and use choice to set current inventory
         inventoryAdapter = new InventoryAdapter(requireContext(), inventoryList, item ->{
            currentInventoryID = item.getId();
            ((MainActivity) requireActivity()).setCurrentInventoryID(currentInventoryID);
        });
        recyclerView.setAdapter(inventoryAdapter);

        getProfilePageData();
    }

    public void updateLabels(){
        profileName.setText(account.getName());
        friendsButton.setText(getString(R.string.profileFriendsCount_button, String.valueOf(friendList.size())));
        int count = inventoryList.size();
        if (count != 1){
            inventoryButton.setText(getString(R.string.profileInventoriesCount_button, String.valueOf(count)));
        }else{
            inventoryButton.setText(getString(R.string.profileInventoriesCountSingle_button, String.valueOf(count)));
        }
    }
    public void getInventoryCounts(){
        for (InventoryModel inventoryItem : inventoryList){
            api.getUsersOfInventory(inventoryItem.getId()).enqueue(new Callback<List<FriendModel>>() {
                @Override
                public void onResponse(Call<List<FriendModel>> call, Response<List<FriendModel>> response) {
                    if (response.isSuccessful()) {
                        inventoryItem.setUserCount(response.body().size());
                        inventoryAdapter.notifyItemChanged(inventoryList.indexOf(inventoryItem));
                    }
                }
                @Override
                public void onFailure(Call<List<FriendModel>> call, Throwable throwable) {
                }
            });
            api.getInventoryItems(inventoryItem.getId()).enqueue(new Callback<List<InventoryItemModel>>() {
                @Override
                public void onResponse(Call<List<InventoryItemModel>> call, Response<List<InventoryItemModel>> response) {
                    if (response.isSuccessful()) {
                        inventoryItem.setItemCount(response.body().size());
                        inventoryAdapter.notifyItemChanged(inventoryList.indexOf(inventoryItem));
                    }
                }
                @Override
                public void onFailure(Call<List<InventoryItemModel>> call, Throwable throwable) {
                }
            });
        }
    }
    public void getProfilePageData(){
        // Get users Account Information
        api.getUserAccount().enqueue(new Callback<AccountRegistrationRequest>() {
            @Override
            public void onResponse(Call<AccountRegistrationRequest> call, Response<AccountRegistrationRequest> response) {
                if (response.isSuccessful()) {
                    account = response.body();
                    updateLabels();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get account details",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AccountRegistrationRequest> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });
        // Get inventories of user
        api.getUsersInventories().enqueue(new Callback<List<InventoryModel>>() {
            @Override
            public void onResponse(Call<List<InventoryModel>> call, Response<List<InventoryModel>> response) {
                if (response.isSuccessful()) {
                    inventoryList.clear();
                    inventoryList.addAll(response.body());
                    getInventoryCounts();
                    inventoryAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get account inventories",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<InventoryModel>> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Get friends list
        api.getUsersFriends().enqueue(new Callback<List<FriendModel>>() {
            @Override
            public void onResponse(Call<List<FriendModel>> call, Response<List<FriendModel>> response) {
                if (response.isSuccessful()) {
                    friendList.clear();
                    friendList.addAll(response.body());
                    updateLabels();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get friends",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<FriendModel>> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
