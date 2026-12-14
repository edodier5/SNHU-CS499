package com.example.inventoryapp.adapters;

import android.content.Context;
import android.view.View;
import android.widget.BaseAdapter;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.InventoryItemModel;
import com.example.inventoryapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventoryItemAdapter extends BaseAdapter {
    private DbApiClient.ApiInterface api;
    private Context context;
    private List<InventoryItemModel> itemsList;

    public InventoryItemAdapter(Context context, List<InventoryItemModel> itemsList){
        this.context = context;
        this.itemsList = itemsList;
        this.api = DbApiClient.getApiInterface(context);
    }

    @Override
    public int getCount(){
        return itemsList.size();
    }

    @Override
    public Object getItem(int pos){
        return itemsList.get(pos);
    }

    @Override
    public long getItemId(int position) {
        return itemsList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.grid_view_inventory_item, parent, false);
        }

        TextView name = convertView.findViewById(R.id.textViewItemNameLarge);
        TextView qty = convertView.findViewById(R.id.textViewItemQuantityNumber);
        FloatingActionButton reduce = convertView.findViewById(R.id.floatingActionButtonSubtract);
        FloatingActionButton increase = convertView.findViewById(R.id.floatingActionButtonAdd);
        InventoryItemModel item = itemsList.get(position);

        // Monitor Button to reduce quantity and delete items
        reduce.setOnClickListener(v ->{
            int intQuantity = item.getQuantity();
            if (intQuantity > 0){
                intQuantity--;
                item.setQuantity(intQuantity);
                updateQuantity(item);

            }
            else {
                removeItem(itemsList.get(position));
                itemsList.remove(position);

            }
            notifyDataSetChanged();
        });

        // Monitor Button to increase quantity
        increase.setOnClickListener(v ->{
            int intQuantity = item.getQuantity();
            intQuantity++;
            item.setQuantity(intQuantity);
            updateQuantity(item);

            notifyDataSetChanged();
        });

        name.setText(item.getItemName());
        qty.setText(String.valueOf(item.getQuantity()));

        // Switch button icon to trash when quantity is zero
        if (item.getQuantity() == 0){
            reduce.setImageResource(R.drawable.icon_garbage);
        }
        else{
            reduce.setImageResource(R.drawable.icon_subtract);
        }

        return convertView;
    }

    public void removeItem(InventoryItemModel item){
        api.removeItem(item.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(context,
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void updateQuantity(InventoryItemModel item){
        api.updateItemQuantity(item.getId(), item).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(context,
                        "Failed to reach application server",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
