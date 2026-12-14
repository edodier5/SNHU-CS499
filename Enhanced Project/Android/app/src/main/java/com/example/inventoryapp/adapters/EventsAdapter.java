package com.example.inventoryapp.adapters;

import android.content.Context;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.models.EventsModel;
import com.example.inventoryapp.R;

import java.util.List;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventsViewHolder> {
    private Context context;
    private List<EventsModel> itemsList;

    public EventsAdapter(Context context, List<EventsModel> itemsList){
        this.context = context;
        this.itemsList = itemsList;
    }

    public static class EventsViewHolder extends RecyclerView.ViewHolder {
        TextView inventoryName;
        TextView event;
        TextView lastEvent;

        public EventsViewHolder(View itemView){
            super(itemView);
            inventoryName = itemView.findViewById(R.id.textViewInventoryName);
            event = itemView.findViewById(R.id.textViewInventoryEvent);
            lastEvent = itemView.findViewById(R.id.textViewTimestamp);
        }
    }

    @NonNull
    @Override
    public EventsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_view_event, parent, false);

        return new EventsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventsViewHolder holder, int position) {
        EventsModel item = itemsList.get(position);
        holder.inventoryName.setText(item.getInventoryID());
        holder.event.setText(item.getEvent());

        holder.lastEvent.setText(context.getString(R.string.inventoryLastUpdated_text, item.getTimestamp()));
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }
}
