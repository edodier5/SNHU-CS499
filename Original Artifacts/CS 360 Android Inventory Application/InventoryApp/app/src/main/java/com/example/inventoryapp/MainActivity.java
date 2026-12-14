package com.example.inventoryapp;

import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private long currentUserID;
    private long currentInventoryID;
    private AppDatabase db;
    List<Long> inventoryIDList;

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
        currentUserID = getIntent().getLongExtra("_id", -1);
        db = new AppDatabase(this);
        inventoryIDList = db.getUserInventoryIDs(currentUserID);
        if (inventoryIDList.isEmpty()){
            currentInventoryID = -1;
        }
        else {
            currentInventoryID = inventoryIDList.get(inventoryIDList.size() - 1);
        }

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
    public long getCurrentUserID(){
        return currentUserID;
    }
    public long getCurrentInventoryID(){
        return currentInventoryID;
    }
    public void setCurrentInventoryID(long id){
        currentInventoryID = id;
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