package com.example.partiekarte;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.eazegraph.lib.charts.PieChart;
import org.eazegraph.lib.models.PieModel;

import java.text.DecimalFormat;
import java.util.List;

public class PlayerAdapter2 extends RecyclerView.Adapter<PlayerAdapter2.PlayerViewHolder> {

    private Context context;
    private List<Player> playerList;
    private PlayerAdapter2.OnItemClickListener listener;


    public PlayerAdapter2(Context context, List<Player> playerList,OnItemClickListener listener) {
        this.context = context;
        this.playerList = playerList;
        this.listener = listener;
    }

    public void updateData(List<Player> newPlayersList) {
        playerList.clear(); // Clear the existing list
        playerList.addAll(newPlayersList); // Add the new list of players
        notifyDataSetChanged(); // Notify the adapter that the dataset has changed
    }
    public interface OnItemClickListener {
        void onItemClick(Player player);
        void onItemLongClick(Player player);
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.player_item_layout2, parent, false);
        return new PlayerViewHolder(view, context); // Pass context to the ViewHolder constructor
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

    public class PlayerViewHolder extends RecyclerView.ViewHolder {
        private PieChart pieChart;
        private TextView usernameTextView;
        private TextView nameTextView;
        private TextView lastNameTextView;
        public TextView partiesCountTextView;
        public TextView partiesWinCountTextView;
        public TextView partiesUdio;
        private Context context; // Add context variable

        public PlayerViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            this.context = context;
            usernameTextView = itemView.findViewById(R.id.text_view_username);
            nameTextView = itemView.findViewById(R.id.text_view_name);
            lastNameTextView = itemView.findViewById(R.id.text_view_last_name);
            partiesCountTextView = itemView.findViewById(R.id.party_count_text_view);
            partiesWinCountTextView = itemView.findViewById(R.id.party_win_count_text_view);
            partiesUdio = itemView.findViewById(R.id.party_udio);
            pieChart = itemView.findViewById(R.id.pieChart);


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
                        RotateAnimation rotateAnimation = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                        rotateAnimation.setDuration(1000); // Set duration for rotation (in milliseconds)
                        rotateAnimation.setInterpolator(new LinearInterpolator()); // Use linear interpolator for smooth rotation
                        rotateAnimation.setRepeatCount(Animation.INFINITE); // Set repeat count to infinite for continuous rotation
                        pieChart.startAnimation(rotateAnimation);
                        itemView.setScaleX(0.95f);
                        itemView.setScaleY(0.95f);
                        return true; // Consume the long click event
                    }


                    // Handle long click event here
                    // Return true if the event is consumed, false otherwise
                    return false;
                }
            });
        }

        public void bind(Player player) {
            usernameTextView.setText("" + player.getUserName());
            nameTextView.setText("Name: " + player.getName());
            lastNameTextView.setText("Lastname: " + player.getLastName());
            partiesCountTextView.setText("Broj partija: " + String.valueOf(player.getPartiesCount()));
            partiesWinCountTextView.setText("Broj pobjeda: " + String.valueOf(player.getPartiesWinCount()));
            setUdio();
            createPieChart(player.getPartiesWinCount(), player.getPartiesCount() - player.getPartiesWinCount()); // Pass the number of wins to create the chart

        }

        private void setUdio() {
            // Get the player at the current adapter position
            Player player = playerList.get(getAdapterPosition());

            // Calculate the ratio of parties won to total parties attended
            float winCount = player.getPartiesWinCount();
            float totalCount = player.getPartiesCount();
            float ratio = (winCount != 0) ? (winCount / totalCount) : 0;
ratio*=100;
            // Check if the ratio is a valid number
            if (!Float.isNaN(ratio) && !Float.isInfinite(ratio)) {
                // Create a DecimalFormat object with pattern for two decimal places
                DecimalFormat decimalFormat = new DecimalFormat("#.##");

                // Format the ratio using DecimalFormat
                String formattedValue = decimalFormat.format(ratio);

                // Display the formatted ratio
                partiesUdio.setText("Udio: " + formattedValue+"%");
            } else {
                // If the ratio is not valid, display default value
                partiesUdio.setText("Udio: 0%");
            }
        }

        private void createPieChart(int wins,int losses) {
            itemView.setScaleX(1f);
            itemView.setScaleY(1f);
            pieChart.clearChart();
            pieChart.addPieSlice(new PieModel("Wins", wins, context.getResources().getColor(R.color.colorPrimary)));
            pieChart.addPieSlice(new PieModel("Losses",losses , context.getResources().getColor(R.color.black)));

            pieChart.startAnimation();
        }

    }
}
