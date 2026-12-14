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
import com.example.inventoryapp.models.InventoryModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddInventoryFragment extends Fragment {

    private DbApiClient.ApiInterface api;
    private InventoryModel inventoryRequest;

    public AddInventoryFragment() {
        super(R.layout.fragment_add_inventory);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        api = ((MainActivity) requireActivity()).getAPI();
        Button submitButton = view.findViewById(R.id.buttonSubmitNewInventory);
        submitButton.setOnClickListener(v -> {
            EditText inventoryNameField = view.findViewById(R.id.editTextNewInventoryName);
            EditText inventoryLocationField = view.findViewById(R.id.editTextInventoryLocation);
            EditText inventoryDescriptionField = view.findViewById(R.id.editTextInventoryDescription);
            String inventoryName = inventoryNameField.getText().toString().trim();
            String inventoryLocation = inventoryLocationField.getText().toString().trim();
            String inventoryDescription = inventoryDescriptionField.getText().toString().trim();

            inventoryRequest = new InventoryModel(inventoryName, inventoryLocation, null, inventoryDescription, null, 0,0);
            api.addInventory(inventoryRequest).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(),
                                "Inventory Created",
                                Toast.LENGTH_SHORT).show();
                        Fragment frag = new EventsFragment();
                        requireActivity()
                                .getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragmentContainer, frag)
                                .commit();

                    } else {
                        Toast.makeText(getContext(),
                                "Inventory Creation Failed",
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
