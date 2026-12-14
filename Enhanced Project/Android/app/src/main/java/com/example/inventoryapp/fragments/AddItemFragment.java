package com.example.inventoryapp.fragments;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.inventoryapp.R;
import com.example.inventoryapp.activities.MainActivity;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.InventoryItemModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddItemFragment extends Fragment {
    private DbApiClient.ApiInterface api;
    private InventoryItemModel itemRequest;
    private Long activeInventoryID;

    public AddItemFragment() {
        super(R.layout.fragment_add_item);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        api = ((MainActivity) requireActivity()).getAPI();
        Button submitButton = view.findViewById(R.id.buttonSubmitNewItem);
        submitButton.setOnClickListener(v -> {
            EditText itemNameField = view.findViewById(R.id.editTextNewItemName);
            EditText itemQuantityField = view.findViewById(R.id.editTextItemQuantity);
            EditText itemPriceField = view.findViewById(R.id.editTextItemPrice);
            EditText itemDescriptionField = view.findViewById(R.id.editTextItemDescription);
            String itemName = itemNameField.getText().toString().trim();
            String itemQuantity = itemQuantityField.getText().toString().trim();
            String itemPrice = itemPriceField.getText().toString().trim();
            String itemDescription = itemDescriptionField.getText().toString().trim();

            activeInventoryID = ((MainActivity) requireActivity()).getCurrentInventoryID();
            itemRequest = new InventoryItemModel(activeInventoryID, itemName, Integer.parseInt(itemQuantity), itemDescription, itemPrice);
            api.addItem(itemRequest).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(),
                                "Item Created",
                                Toast.LENGTH_SHORT).show();
                        Fragment frag = new EventsFragment();
                        requireActivity()
                                .getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragmentContainer, frag)
                                .commit();

                    } else {
                        Toast.makeText(getContext(),
                                "Item Creation Failed",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable throwable) {
                }
            });
        });
    }
}
