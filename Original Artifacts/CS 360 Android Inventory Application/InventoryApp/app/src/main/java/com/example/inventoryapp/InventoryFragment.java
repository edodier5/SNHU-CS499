package com.example.inventoryapp;

import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.List;

public class InventoryFragment extends Fragment {
    List<Long> inventoryIDList;
    private long currentInventoryID;
    private long currentUserID;

    public InventoryFragment() {
        super(R.layout.fragment_inventory);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppDatabase db = new AppDatabase(requireContext());
        currentUserID = ((MainActivity) requireActivity()).getCurrentUserID();
        inventoryIDList = db.getUserInventoryIDs(currentUserID);

        if (inventoryIDList.isEmpty()){
            currentInventoryID = -1;
        }else {
            currentInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
        }

        // Update Inventory name and information at top of screen
        TextView inventoryLabel = view.findViewById(R.id.textViewInventoryNameLabel);
        inventoryLabel.setText(db.getInventoryName(currentInventoryID));
        TextView inventoryOwner = view.findViewById(R.id.textViewInventoryOwner);
        inventoryOwner.setText(getString(R.string.inventoryOwner_Text, db.getUserFullName(currentUserID)));
        TextView inventoryItemCount = view.findViewById(R.id.textViewInventoryItemCount);
        inventoryItemCount.setText(getString(R.string.inventoryTotalItems_text, db.getItemCount(currentInventoryID)));
        TextView inventoryTimeStamp = view.findViewById(R.id.textViewInventoryTimestamp);
        inventoryTimeStamp.setText(getString(R.string.inventoryLastUpdated_text, db.getLastEvent(currentInventoryID)));

        // Grid View
        GridView gridView = view.findViewById(R.id.gridViewInventoryDisplay);
        List<InventoryItemModel> itemsList = db.getAllItems(currentInventoryID);
        InventoryItemAdapter adapter = new InventoryItemAdapter(requireContext(), itemsList);
        gridView.setAdapter(adapter);
    }
}
