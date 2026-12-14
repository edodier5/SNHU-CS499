package com.example.inventoryapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


public class AddInventoryFragment extends Fragment {

    public AddInventoryFragment() {
        super(R.layout.fragment_add_inventory);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        Button submitButton = view.findViewById(R.id.buttonSubmitNewInventory);
        submitButton.setOnClickListener(v -> {
            EditText inventoryNameField = view.findViewById(R.id.editTextNewInventoryName);
            EditText inventoryLocationField = view.findViewById(R.id.editTextInventoryLocation);
            EditText inventoryDescriptionField = view.findViewById(R.id.editTextInventoryDescription);
            String inventoryName = inventoryNameField.getText().toString().trim();
            String inventoryLocation = inventoryLocationField.getText().toString().trim();
            String inventoryDescription = inventoryDescriptionField.getText().toString().trim();

            AppDatabase db = new AppDatabase(requireContext());
            long num = db.addInventory(inventoryName, inventoryLocation, inventoryDescription, ((MainActivity) requireActivity()).getCurrentUserID());
            if (num != -1){
                Toast.makeText(getContext(),
                        "Inventory Created",
                        Toast.LENGTH_SHORT).show();
                Fragment frag = new EventsFragment();
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, frag)
                        .commit();
                return;
            }
            Toast.makeText(getContext(),
                    "Inventory Creation Failed",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
