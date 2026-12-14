package com.example.inventoryapp.activities;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.fragments.AddInventoryFragment;
import com.example.inventoryapp.fragments.AddItemFragment;
import com.example.inventoryapp.fragments.EventsFragment;
import com.example.inventoryapp.fragments.InventoryFragment;
import com.example.inventoryapp.fragments.ProfileFragment;
import com.example.inventoryapp.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


public class MainActivity extends AppCompatActivity {
    private Long currentInventoryID;
    private DbApiClient.ApiInterface api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (savedInstanceState == null){
            getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, new EventsFragment()).commit();
        }
        currentInventoryID = -1L;

        // Create Button Navigation Bar to navigate between fragments
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment;
            int id = item.getItemId();

            if (id == R.id.nav_inventory) {
                selectedFragment = new InventoryFragment();
            }
            else if (id == R.id.nav_events) {
                selectedFragment = new EventsFragment();
            }
            else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }
            else {
                return false;
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, selectedFragment)
                    .commit();
            return true;
        });
        api = DbApiClient.getApiInterface(this);

        // Define and Listen for Floating Action Button, used for opening add inventory or item fragments
        FloatingActionButton floatingActionButtonMenu = findViewById(R.id.floatingActionButtonMenu);
        FloatingActionButton floatingActionButtonAddInventory = findViewById(R.id.floatingActionButtonAddInventory);
        floatingActionButtonMenu.setOnClickListener(v -> {
            // Open Action Button Menu
            if (floatingActionButtonAddInventory.getVisibility() == View.GONE) {
                floatingActionButtonAddInventory.setVisibility(View.VISIBLE);
                findViewById(R.id.floatingActionButtonAddItem).setVisibility(View.VISIBLE);
            }
            // Close Action Button Menu
            else {
                floatingActionButtonAddInventory.setVisibility(View.GONE);
                findViewById(R.id.floatingActionButtonAddItem).setVisibility(View.GONE);
            }
        });
    }
    // Define methods for fragments to access currentInventoryID
    public Long getCurrentInventoryID(){
        return currentInventoryID;
    }
    public void setCurrentInventoryID(Long id){
        currentInventoryID = id;
    }
    public DbApiClient.ApiInterface getAPI() {
        return api;
    }

    // Use onClick attribute instead of listener to monitor Add Item Button
    public void onAddItemFABClick(View view){
        // Close Action Button Menu
        findViewById(R.id.floatingActionButtonAddInventory).setVisibility(View.GONE);
        findViewById(R.id.floatingActionButtonAddItem).setVisibility(View.GONE);
        // Open add item screen fragment
        Fragment frag = new AddItemFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, frag)
                .commit();
    }

    // Use onClick attribute instead of listener to monitor Add Inventory Button
    public void onAddInventoryFABClick(View view){
        // Close Action Button Menu
        findViewById(R.id.floatingActionButtonAddInventory).setVisibility(View.GONE);
        findViewById(R.id.floatingActionButtonAddItem).setVisibility(View.GONE);
        // Open add inventory screen fragment
        Fragment frag = new AddInventoryFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, frag)
                .commit();
    }
}