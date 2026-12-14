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

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {
    private DbApiClient.ApiInterface api;
    private Context context;
    private List<FriendModel> friendsList;
    private OnFriendClickListener listener;

    public FriendAdapter(Context context, List<FriendModel> friendsList){
        this.context = context;
        this.friendsList = friendsList;
        this.api = DbApiClient.getApiInterface(context);
    }
    public interface OnFriendClickListener{
        void onFriendClick(FriendModel item);
    }

    public static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView username;
        FloatingActionButton deleteButton;
        public FriendViewHolder(View itemView){
            super(itemView);
            name = itemView.findViewById(R.id.textViewFriendName);
            username = itemView.findViewById(R.id.textViewFriendUsername);
            deleteButton = itemView.findViewById(R.id.floatingActionButtonDeleteFriend);
        }
    }

    @NonNull
    @Override
    public FriendAdapter.FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_view_friend, parent, false);

        return new FriendAdapter.FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendAdapter.FriendViewHolder holder, int position) {
        FriendModel friend = friendsList.get(position);
        holder.name.setText(friend.getName());
        holder.username.setText(context.getString(R.string.FriendUsername_text, String.valueOf(friend.getUsername())));
        holder.deleteButton.setOnClickListener(v ->{
            removeFriend(friend);
        });
    }

    @Override
    public int getItemCount() {
        return friendsList.size();
    }

    public void removeFriend(FriendModel friend) {
        api.removeFriend(friend.getUsername()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Integer pos = friendsList.indexOf(friend);
                    friendsList.remove(friend);
                    notifyItemRemoved(pos);
                    Toast.makeText(context,
                            "Friend has been removed!",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context,
                            "Failed to remove friend",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                Toast.makeText(context,
                        "Failed to remove friend",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
