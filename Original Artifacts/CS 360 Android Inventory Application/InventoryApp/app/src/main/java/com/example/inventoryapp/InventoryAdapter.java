package com.example.inventoryapp;

import android.content.Context;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {
    private Context context;
    private List<InventoryModel> itemsList;
    private AppDatabase db;
    private OnInventoryClickListener listener;

    public InventoryAdapter(Context context, List<InventoryModel> itemsList, OnInventoryClickListener listener){
        this.context = context;
        this.itemsList = itemsList;
        this.db = new AppDatabase(context);
        this.listener = listener;
    }

    public interface OnInventoryClickListener{
        void onInventoryClick(InventoryModel item);
    }

    public static class InventoryViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView totalItems;
        TextView location;
        TextView lastEvent;
        public InventoryViewHolder(View itemView){
            super(itemView);
            name = itemView.findViewById(R.id.textViewInventoryName);
            totalItems = itemView.findViewById(R.id.textViewItemQuantity);
            location = itemView.findViewById(R.id.textViewInventoryLocation);
            lastEvent = itemView.findViewById(R.id.textViewItemTimestamp);
        }
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_view_managed_inventory, parent, false);

        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        InventoryModel item = itemsList.get(position);
        holder.itemView.setOnClickListener(view -> {
            if (listener != null) {
                listener.onInventoryClick(item);
            }
        });
        holder.name.setText(item.inventoryName);
        holder.totalItems.setText(context.getString(R.string.inventoryTotalItems_text, item.totalItems));
        holder.location.setText(context.getString(R.string.inventoryLocation_text_2, item.location));
        holder.lastEvent.setText(context.getString(R.string.inventoryLastUpdated_text, item.lastEvent));
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }
}
