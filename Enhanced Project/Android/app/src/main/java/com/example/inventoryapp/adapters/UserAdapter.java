package com.example.inventoryapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.R;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.FriendModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private DbApiClient.ApiInterface api;
    private Context context;
    private List<FriendModel> usersList;
    private Long currentInventoryID;

    private UserAdapter.OnUserClickListener listener;

    public UserAdapter(Context context, List<FriendModel> usersList, Long currentInventoryID){
        this.context = context;
        this.usersList = usersList;
        this.api = DbApiClient.getApiInterface(context);
        this.currentInventoryID = currentInventoryID;
    }
    public interface OnUserClickListener{
        void onUserClick(FriendModel item);
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView username;
        FloatingActionButton deleteButton;
        public UserViewHolder(View itemView){
            super(itemView);
            name = itemView.findViewById(R.id.textViewFriendName);
            username = itemView.findViewById(R.id.textViewFriendUsername);
            deleteButton = itemView.findViewById(R.id.floatingActionButtonDeleteFriend);
        }
    }

    @NonNull
    @Override
    public UserAdapter.UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_view_friend, parent, false);

        return new UserAdapter.UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserAdapter.UserViewHolder holder, int position) {
        FriendModel user = usersList.get(position);
        holder.name.setText(user.getName());
        holder.username.setText(context.getString(R.string.FriendUsername_text, String.valueOf(user.getUsername())));
        holder.deleteButton.setOnClickListener(v ->{
            removeUser(user);
        });
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public void removeUser(FriendModel user) {
        api.removeUserFromInventory(currentInventoryID, user.getUsername()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Integer pos = usersList.indexOf(user);
                    usersList.remove(user);
                    notifyItemRemoved(pos);
                    Toast.makeText(context,
                            "User has been removed!",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context,
                            "Failed to remove user",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(context,
                        "Failed to remove user",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
