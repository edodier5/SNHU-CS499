package com.example.inventoryapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


public class AddItemFragment extends Fragment {

    public AddItemFragment() {
        super(R.layout.fragment_add_item);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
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

            AppDatabase db = new AppDatabase(requireContext());
            long num = db.addItem(itemName, itemQuantity, itemDescription, itemPrice, ((MainActivity) requireActivity()).getCurrentInventoryID());
            if (num != -1){
                Toast.makeText(getContext(),
                        "Item Added",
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
                    "Adding Item Failed",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
