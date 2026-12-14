package com.example.inventoryapp.adapters;

import android.content.Context;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.models.InventoryModel;
import com.example.inventoryapp.R;

import java.util.List;


public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {
    private Context context;
    private List<InventoryModel> itemsList;
    private OnInventoryClickListener listener;

    public InventoryAdapter(Context context, List<InventoryModel> itemsList, OnInventoryClickListener listener){
        this.context = context;
        this.itemsList = itemsList;
        this.listener = listener;
    }

    public interface OnInventoryClickListener{
        void onInventoryClick(InventoryModel item);
    }

    public static class InventoryViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView userCount;
        TextView totalItems;
        TextView location;
        TextView lastEvent;
        public InventoryViewHolder(View itemView){
            super(itemView);
            name = itemView.findViewById(R.id.textViewInventoryName);
            userCount = itemView.findViewById(R.id.textViewInventoryUserCount);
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
        holder.name.setText(item.getName());
        holder.userCount.setText(context.getString(R.string.inventoryUsers_text, String.valueOf(item.getUserCount())));
        holder.totalItems.setText(context.getString(R.string.inventoryTotalItems_text, String.valueOf(item.getItemCount())));
        holder.location.setText(context.getString(R.string.inventoryLocation_text_2, item.getLocation()));
        holder.lastEvent.setText(context.getString(R.string.inventoryLastUpdated_text, String.valueOf(item.getLastEvent())));

    }
    @Override
    public int getItemCount(){
        return itemsList.size();
    }
}
