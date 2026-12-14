package com.example.inventoryapp.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.inventoryapp.adapters.InventoryItemAdapter;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.FriendModel;
import com.example.inventoryapp.models.InventoryItemModel;
import com.example.inventoryapp.models.InventoryModel;
import com.example.inventoryapp.tools.Quicksort;
import com.example.inventoryapp.R;
import com.example.inventoryapp.activities.MainActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventoryFragment extends Fragment {
    private DbApiClient.ApiInterface api;
    private List<InventoryItemModel> inventoryItemList;
    private InventoryModel inventory;
    private InventoryItemAdapter adapter;
    private List<FriendModel> inventoryUserList;
    private Long currentInventoryID;
    private boolean quantityAscDesc = true;
    private boolean alphabeticalAscDesc = true;

    private TextView inventoryLabel;
    private TextView inventoryOwner;
    private TextView inventoryItemCount;
    private TextView inventoryTimeStamp;
    private TextView inventoryUserCount;
    private EditText inventoryName;
    private EditText inventoryLocation;
    private EditText inventoryDescription;
    private CardView editScreen;

    public InventoryFragment() {
        super(R.layout.fragment_inventory);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        api = DbApiClient.getApiInterface(requireContext());
        currentInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
        inventoryItemList = new ArrayList<>();
        inventoryUserList = new ArrayList<>();
        inventory = new InventoryModel("Not Selected","","","",null,0,0);
        inventory.setId(currentInventoryID);

        // Update Inventory name and information at top of screen
        inventoryLabel = view.findViewById(R.id.textViewInventoryNameLabel);
        inventoryOwner = view.findViewById(R.id.textViewInventoryOwner);
        inventoryItemCount = view.findViewById(R.id.textViewInventoryItemCount);
        inventoryTimeStamp = view.findViewById(R.id.textViewInventoryTimestamp);
        inventoryUserCount = view.findViewById(R.id.buttonInventoryUserCount);
        updateLabels();

        // Define Edit Screen Items
        MaterialButton openEditButton = view.findViewById(R.id.buttonEditInventory);
        ImageButton exitEditButton = view.findViewById(R.id.imageButtonExitEditScreen);
        editScreen = view.findViewById(R.id.cardViewEditInventory);
        inventoryName = view.findViewById(R.id.editTextInventoryName);
        inventoryLocation = view.findViewById(R.id.editTextInventoryLocation);
        inventoryDescription = view.findViewById(R.id.editTextInventoryDescription);


        // Listen for openEdit button and open editScreen CardView
        openEditButton.setOnClickListener(v -> {
            if (currentInventoryID != -1L) {
                editScreen.setVisibility(View.VISIBLE);
                setEditScreenText();
            }
        });
        // Listen for CardView Delete and Save Buttons
        Button saveChangesButton = view.findViewById(R.id.buttonSaveChanges);
        saveChangesButton.setOnClickListener(v-> {
            updateInventoryDetails();
            editScreen.setVisibility(View.GONE);

        });
        Button deleteInventoryButton = view.findViewById(R.id.buttonDeleteInventory);
        deleteInventoryButton.setOnClickListener(v-> {
            deleteInventory();
        });
        // Listen for exitEdit button and close editScreen CardView
        exitEditButton.setOnClickListener(v -> {
            editScreen.setVisibility(View.GONE);
        });

        // Utilize GridView to display items of inventory
        GridView gridView = view.findViewById(R.id.gridViewInventoryDisplay);
        adapter = new InventoryItemAdapter(requireContext(), inventoryItemList);
        gridView.setAdapter(adapter);

        // Listen for inventoryUserCount button and open UsersListFragment
        inventoryUserCount.setOnClickListener(v -> {
            if (currentInventoryID != -1L) {
                Fragment frag = new UsersListFragment();
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, frag)
                        .commit();
            }
        });

        // Listen for sort button selection and sort list used in GridView
        ImageButton sortButton = view.findViewById(R.id.imageButtonFilters);
        sortButton.setOnClickListener(v->{
            PopupMenu popupOptions = new PopupMenu(requireContext(), sortButton);
            popupOptions.getMenu().add("Quantity");
            popupOptions.getMenu().add("Alphabetical Order");
            popupOptions.setOnMenuItemClickListener(item->{
                String filter = item.getTitle().toString();
                Toast.makeText(requireContext(),
                        "Inventory Sorted by " + filter,
                        Toast.LENGTH_SHORT).show();
                // Call quicksort on inventoryItemList using a comparator that sorts by item quantity integers
                if (filter.equals("Quantity")) {
                    if (quantityAscDesc){
                        Quicksort.quicksort(inventoryItemList, 0, inventoryItemList.size() - 1, Comparator.comparingInt(InventoryItemModel::getQuantity).reversed());
                    } else {
                        Collections.reverse(inventoryItemList);
                    }
                    // Invert value to allow second button click to reverse sorting order
                    quantityAscDesc = !quantityAscDesc;

                    // Reset alphabetical sort status
                    alphabeticalAscDesc = true;
                }
                // Call quicksort on inventoryItemList using a comparator that sorts by item name strings
                else if (filter.equals("Alphabetical Order")) {
                    if (alphabeticalAscDesc){
                        Quicksort.quicksort(inventoryItemList, 0, inventoryItemList.size() - 1, Comparator.comparing(InventoryItemModel::getItemName, String.CASE_INSENSITIVE_ORDER));
                    } else {
                        Collections.reverse(inventoryItemList);
                    }
                    // Invert value to allow second button click to reverse sorting order
                    alphabeticalAscDesc = !alphabeticalAscDesc;

                    // Reset quantity sort status
                    quantityAscDesc = true;
                }
                adapter.notifyDataSetChanged();
                return true;
            });
            popupOptions.show();
        });

        // Contact database to retrieve inventory, inventory items, and inventory user information
        getInventoryPageData();
    }

    public void updateLabels(){
        inventoryLabel.setText(inventory.getName());
        inventoryOwner.setText(getString(R.string.inventoryOwner_Text, inventory.getCreatorID()));
        inventoryItemCount.setText(getString(R.string.inventoryTotalItems_text, String.valueOf(inventoryItemList.size())));
        inventoryTimeStamp.setText(getString(R.string.inventoryLastUpdated_text, inventory.getLastEvent()));
        inventoryUserCount.setText(getString(R.string.inventoryUsers_text, String.valueOf(inventoryUserList.size())));
    }

    public void setEditScreenText(){
        if (currentInventoryID != -1){
            inventoryName.setText(inventory.getName());
            inventoryLocation.setText(inventory.getLocation());
            inventoryDescription.setText(inventory.getDescription());
        }
    }

    public void updateInventoryDetails(){
        inventory.setName(inventoryName.getText().toString());
        inventory.setLocation(inventoryLocation.getText().toString());
        inventory.setDescription(inventoryDescription.getText().toString());

        api.updateInventory(inventory.getId(), inventory).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(),
                            "Inventory Details Updated",
                            Toast.LENGTH_SHORT).show();
                    getInventoryPageData();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to update Inventory",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void deleteInventory(){
        api.removeInventory(inventory.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(),
                            "Inventory has been removed",
                            Toast.LENGTH_SHORT).show();
                    ((MainActivity) requireActivity()).setCurrentInventoryID(-1L);
                    Fragment frag = new EventsFragment();
                    requireActivity()
                            .getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, frag)
                            .commit();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to remove inventory",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void getInventoryPageData(){
        if (currentInventoryID == -1L){
            Toast.makeText(requireContext(),
                    "Please create or select an inventory",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        inventory.setId(currentInventoryID);
        // Gather information about selected inventory
        api.getInventory(currentInventoryID).enqueue(new Callback<InventoryModel>() {
            @Override
            public void onResponse(Call<InventoryModel> call, Response<InventoryModel> response) {
                if (response.isSuccessful()) {
                    inventory = response.body();
                    updateLabels();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get inventory",
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<InventoryModel> call, Throwable throwable) {
            }
        });

        // Gather information about items of inventory
        api.getInventoryItems(inventory.getId()).enqueue(new Callback<List<InventoryItemModel>>() {
            @Override
            public void onResponse(Call<List<InventoryItemModel>> call, Response<List<InventoryItemModel>> response) {
                if (response.isSuccessful()) {
                    inventoryItemList.clear();
                    inventoryItemList.addAll(response.body());
                    updateLabels();
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to get items",
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<InventoryItemModel>> call, Throwable throwable) {
            }
        });

        // Gather information about inventory user count
        api.getUsersOfInventory(inventory.getId()).enqueue(new Callback<List<FriendModel>>() {
            @Override
            public void onResponse(Call<List<FriendModel>> call, Response<List<FriendModel>> response) {
                if (response.isSuccessful()) {
                    inventoryUserList.clear();
                    inventoryUserList.addAll(response.body());
                    updateLabels();
                }
            }
            @Override
            public void onFailure(Call<List<FriendModel>> call, Throwable throwable) {
            }
        });
    }
}
