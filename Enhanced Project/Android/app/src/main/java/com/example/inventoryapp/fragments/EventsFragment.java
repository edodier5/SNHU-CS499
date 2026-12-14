package com.example.inventoryapp.fragments;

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
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.inventoryapp.adapters.EventsAdapter;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.EventsModel;
import com.example.inventoryapp.R;
import com.example.inventoryapp.activities.MainActivity;
import com.example.inventoryapp.models.requests.SMSRequest;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EventsFragment extends Fragment {

    private ActivityResultLauncher<String> smsPermissionLauncher;
    private DbApiClient.ApiInterface api;
    private List<EventsModel> eventsList;

    private EventsAdapter eventsAdapter;

    private SMSRequest smsRequest;

    public EventsFragment() {
        super(R.layout.fragment_events);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        api = ((MainActivity) requireActivity()).getAPI();
        smsRequest = new SMSRequest(false);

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
                                smsRequest.setNotifications(true);
                                updateNotificationPreference(notifSwitch);
                                notifSwitch.setChecked(true);
                                Toast.makeText(requireContext(),
                                        "SMS Permission Granted",
                                        Toast.LENGTH_SHORT).show();
                            }
                            else {
                                updateNotificationPreference(notifSwitch);
                                notifSwitch.setChecked(false);
                                Toast.makeText(requireContext(),
                                        "Permission Denied",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                );
        notifSwitch.setChecked(smsRequest.getNotifications());
        notifSwitch.setOnCheckedChangeListener((buttonView, value) ->{
            if (value) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
                    return;
                }
            }
            smsRequest.setNotifications(value);
            updateNotificationPreference(notifSwitch);
        });


        // Recycler View
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewEventsDisplay);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        eventsList = new ArrayList<>();
        eventsAdapter = new EventsAdapter(requireContext(), eventsList);
        recyclerView.setAdapter(eventsAdapter);

        getEventsPageData(notifSwitch);
    }
    private void updateNotificationPreference(SwitchCompat notifSwitch){
        api.updateNotifications(smsRequest).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    notifSwitch.setChecked(smsRequest.getNotifications());
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to update notifications preference",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(requireContext(),
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void getEventsPageData(SwitchCompat notifSwitch){
        // Retrieve SMS Setting
        api.getNotifications().enqueue(new Callback<SMSRequest>() {
            @Override
            public void onResponse(Call<SMSRequest> call, Response<SMSRequest> response) {
                if (response.isSuccessful()) {
                    smsRequest.setNotifications(response.body().getNotifications());
                    notifSwitch.setChecked(smsRequest.getNotifications());
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to retrieve notifications preference",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SMSRequest> call, Throwable throwable) {
            }
        });

        // Retrieve events
        api.getUsersEvents().enqueue(new Callback<List<EventsModel>>() {
            @Override
            public void onResponse(Call<List<EventsModel>> call, Response<List<EventsModel>> response) {
                if (response.isSuccessful()) {
                    eventsList.clear();
                    eventsList.addAll(response.body());
                    eventsAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(requireContext(),
                            "Event Retrieval Failed",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<EventsModel>> call, Throwable throwable) {
            }
        });
    }
}
