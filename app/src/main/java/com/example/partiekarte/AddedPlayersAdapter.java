package com.example.partiekarte;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AddedPlayersAdapter extends RecyclerView.Adapter<AddedPlayersAdapter.PlayerViewHolder> {

    private Context mContext;
    private List<String> mPlayersList;
    private OnItemClickListener listener;

    public AddedPlayersAdapter(Context context, List<String> playersList, OnItemClickListener listener) {
        mContext = context;
        mPlayersList = playersList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_added_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        holder.bind(mPlayersList.get(position));
    }

    @Override
    public int getItemCount() {
        return mPlayersList.size();
    }

    public interface OnItemClickListener {
        void onItemClick(String player);
        void onItemLongClick(String player);
    }

    public class PlayerViewHolder extends RecyclerView.ViewHolder {

        private TextView playerTextView;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            playerTextView = itemView.findViewById(R.id.player_name);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemClick(mPlayersList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemLongClick(mPlayersList.get(position));
                        return true; // Consume the long click event
                    }
                    return false;
                }
            });
        }

        public void bind(String playerName) {
            playerTextView.setText(playerName);
        }
    }
}