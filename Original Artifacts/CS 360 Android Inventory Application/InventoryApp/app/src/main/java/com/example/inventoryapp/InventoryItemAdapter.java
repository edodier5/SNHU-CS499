package com.example.inventoryapp;

import android.content.Context;
import android.view.View;
import android.widget.BaseAdapter;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class InventoryItemAdapter extends BaseAdapter {
    private Context context;
    private List<InventoryItemModel> itemsList;
    private AppDatabase db;

    public InventoryItemAdapter(Context context, List<InventoryItemModel> itemsList){
        this.context = context;
        this.itemsList = itemsList;
        this.db = new AppDatabase(context);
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
        return itemsList.get(position).id;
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
            int intQuantity = Integer.parseInt(item.quantity);
            if (intQuantity > 0){
                intQuantity--;
                boolean valid = db.setItemQuantity(item.id, Integer.toString(intQuantity));

            }
            else {
                itemsList.remove(position);
                boolean valid = db.removeItem(item.id);
            }
            item.quantity = Integer.toString(intQuantity);
            notifyDataSetChanged();
        });

        // Monitor Button to increase quantity
        increase.setOnClickListener(v ->{
            int intQuantity = Integer.parseInt(item.quantity);
            intQuantity++;
            item.quantity = Integer.toString(intQuantity);
            boolean valid = db.setItemQuantity(item.id, Integer.toString(intQuantity));

            notifyDataSetChanged();
        });

        name.setText(item.itemName);
        qty.setText(item.quantity);

        // Switch button icon to trash when quantity is zero
        if (Integer.parseInt(item.quantity) == 0){
            reduce.setImageResource(R.drawable.icon_garbage);
        }
        else{
            reduce.setImageResource(R.drawable.icon_subtract);
        }

        return convertView;
    }
}
