package com.example.inventoryapp;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;


public class EventsFragment extends Fragment {
    private long currentUserID;
    private ActivityResultLauncher<String> smsPermissionLauncher;

    public EventsFragment() {
        super(R.layout.fragment_events);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        AppDatabase db = new AppDatabase(requireContext());
        currentUserID = ((MainActivity) requireActivity()).getCurrentUserID();
        ImageButton openNotificationButton = view.findViewById(R.id.imageButtonNotifications);
        CardView notificationsScreen = view.findViewById(R.id.cardViewNotificationScreen);
        ImageButton exitNotificationButton = view.findViewById(R.id.imageButtonExitNotificationScreen);

        // Open Enable Notifications Screen
        openNotificationButton.setOnClickListener(v -> {
            notificationsScreen.setVisibility(View.VISIBLE);
        });
        // Close Enable Notifications Screen
        exitNotificationButton.setOnClickListener(v -> {
            notificationsScreen.setVisibility(View.GONE);
        });
        // Monitor toggle switch and prompt for SMS permission
        SwitchCompat notifSwitch = view.findViewById(R.id.switchNotificationsToggle);
        smsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                            if (isGranted) {
                                db.setNotifications(currentUserID, true);
                                notifSwitch.setChecked(true);
                                Toast.makeText(requireContext(),
                                        "SMS Permission Granted",
                                        Toast.LENGTH_SHORT).show();
                            }
                            else {
                                db.setNotifications(currentUserID, false);
                                notifSwitch.setChecked(false);
                                Toast.makeText(requireContext(),
                                        "Permission Denied",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                );
        notifSwitch.setChecked(db.getNotifications(currentUserID));
        notifSwitch.setOnCheckedChangeListener((buttonView, value) ->{
            if (value) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
                    return;
                }
            }
            db.setNotifications(currentUserID, value);
            Toast.makeText(requireContext(),
                    "Notifications Preference Updated",
                    Toast.LENGTH_SHORT).show();
        });

        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewEventsDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        List<EventsModel> itemsList = db.getUserEvents(currentUserID);
        EventsAdapter adapter = new EventsAdapter(requireContext(), itemsList);
        recyclerView.setAdapter(adapter);
    }
}
