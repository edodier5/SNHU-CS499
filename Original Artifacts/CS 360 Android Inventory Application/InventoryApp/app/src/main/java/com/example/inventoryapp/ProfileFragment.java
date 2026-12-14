package com.example.inventoryapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProfileFragment extends Fragment {
    List<Long> inventoryIDList;
    private long currentInventoryID;
    private long currentUserID;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        AppDatabase db = new AppDatabase(requireContext());
        currentUserID = ((MainActivity) requireActivity()).getCurrentUserID();
        inventoryIDList = db.getUserInventoryIDs(currentUserID);
        if (inventoryIDList.isEmpty()){
            currentInventoryID = -1;
        }else {
            currentInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
        }
        super.onViewCreated(view, savedInstanceState);

        // Update Profile name and information at top of screen
        TextView profileName = view.findViewById(R.id.textViewDisplayName);
        profileName.setText(db.getUserFullName(currentUserID));
        Button friendsButton = view.findViewById(R.id.buttonFriendCount);
        friendsButton.setText(getString(R.string.profileFriendsCount_button, db.getFriendCount(currentUserID)));
        Button inventoryButton = view.findViewById(R.id.buttonInventoryCount);
        int count = db.getUserInventoryIDs(currentUserID).size();
        if (count != 1){
            inventoryButton.setText(getString(R.string.profileInventoriesCount_button, String.valueOf(count)));
        }else{
            inventoryButton.setText(getString(R.string.profileInventoriesCountSingle_button, String.valueOf(count)));
        }

        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewInventoriesDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        List<InventoryModel> itemsList = db.getUserInventories(currentUserID);
        //Monitor for user clicking item in RecyclerView and use choice to set current inventory
        InventoryAdapter adapter = new InventoryAdapter(requireContext(), itemsList, item ->{
            currentInventoryID = item.id;
            ((MainActivity) requireActivity()).setCurrentInventoryID(currentInventoryID);
        });
        recyclerView.setAdapter(adapter);
    }
}
