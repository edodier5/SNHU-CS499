package com.example.inventoryapp;

import android.content.Context;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventsViewHolder> {
    private Context context;
    private List<EventsModel> itemsList;
    private AppDatabase db;
    public EventsAdapter(Context context, List<EventsModel> itemsList){
        this.context = context;
        this.itemsList = itemsList;
        this.db = new AppDatabase(context);
    }

    public static class EventsViewHolder extends RecyclerView.ViewHolder {
        TextView inventoryName;
        TextView event;
        TextView itemName;
        TextView lastEvent;

        public EventsViewHolder(View itemView){
            super(itemView);
            inventoryName = itemView.findViewById(R.id.textViewInventoryName);
            event = itemView.findViewById(R.id.textViewInventoryEvent);
            itemName = itemView.findViewById(R.id.textViewItemName);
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
        holder.inventoryName.setText(item.inventory);
        holder.event.setText(item.event);
        holder.itemName.setText(item.itemName);
        holder.lastEvent.setText(context.getString(R.string.inventoryLastUpdated_text, item.timestamp));
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }
}
