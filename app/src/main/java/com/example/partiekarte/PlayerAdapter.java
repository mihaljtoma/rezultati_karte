package com.example.partiekarte;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private Context context;
    private List<Player> playerList;
    private OnItemClickListener listener;

    public PlayerAdapter(List<Player> playerList, OnItemClickListener listener) {
        this.playerList = playerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.player_item_layout, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        Player player = playerList.get(position);
        holder.bind(player);
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public interface OnItemClickListener {
        void onItemClick(Player player);
        void onItemLongClick(Player player);
    }

    public class PlayerViewHolder extends RecyclerView.ViewHolder {

        private TextView usernameTextView;
        private TextView nameTextView;
        private TextView lastGame;
        private TextView lastNameTextView;
        private ImageView gifImageView;
        private ImageView gifImageView2;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.text_view_username);
            nameTextView = itemView.findViewById(R.id.text_view_name);
            lastNameTextView = itemView.findViewById(R.id.text_view_last_name);
            gifImageView = itemView.findViewById(R.id.gifImageView);
            gifImageView2 = itemView.findViewById(R.id.gifImageView2);
            lastGame = itemView.findViewById(R.id.lastGame);


            // Load the GIF using Glide

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemClick(playerList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemLongClick(playerList.get(position));
                        return true; // Consume the long click event
                    }
                    return false;
                }
            });
        }

        public void bind(Player player) {
            usernameTextView.setText(" "+player.getUserName());
            nameTextView.setText(" "+capitalizeFirstLetter(player.getName()));
            lastNameTextView.setText(" "+capitalizeFirstLetter(player.getLastName()));
            if(player.getLastGame()==0)
                lastGame.setText("Zadnja igra danas");
            else if(player.getLastGame()<=9000)
lastGame.setText("Zadnja igra prije "+String.valueOf(player.getLastGame())+" dana");
            else
                lastGame.setText("Nikad odigrana");
            int winCount = player.getPartiesWinCount();
            int totalCount = player.getPartiesCount();
            if(totalCount!=0){
                gifImageView.setVisibility(View.INVISIBLE);
                gifImageView2.setVisibility(View.VISIBLE);
                float ratio = (float)winCount/(float)totalCount;
                Log.d("df", String.valueOf(player.getPartiesWinCount()));
                if( ratio!=0 && ratio>=0.8){
                    Glide.with(itemView.getContext())
                            .asGif()
                            .load(R.drawable.giphy1)
                            .into(gifImageView2);
                }else if(ratio!=0 && ratio>=0.6){
                    Glide.with(itemView.getContext())
                           .asGif()
                           .load(R.drawable.giphy2)
                           .into(gifImageView2);
                }
                else if(ratio!=0 && ratio>=0.4){
                    Glide.with(itemView.getContext())
                            .asGif()
                            .load(R.drawable.giphy3)
                            .into(gifImageView2);
                }else if(ratio!=0 && ratio>=0.2){
                    Glide.with(itemView.getContext())
                            .asGif()
                            .load(R.drawable.giphy4)
                            .into(gifImageView2);
                }else if( ratio>=0){
                    Glide.with(itemView.getContext())
                            .asGif()
                            .load(R.drawable.giphy5)
                            .into(gifImageView2);
                }
            }
        }
        public String capitalizeFirstLetter(String str) {
            if (str == null || str.isEmpty()) {
                return str;
            }
            return str.substring(0, 1).toUpperCase() + str.substring(1);
        }
    }


}