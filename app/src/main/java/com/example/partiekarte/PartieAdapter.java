package com.example.partiekarte;

import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;

public class PartieAdapter extends RecyclerView.Adapter<PartieAdapter.PartieViewHolder>  {

    private List<Partie> partieList;


    public PartieAdapter(List<Partie> partieList) {
        this.partieList = partieList;
    }

    public interface OnItemClickListener {
        void onItemClick(Partie partie);
        void onItemLongClick(Partie partie);
        void onItemDoubleClick(Partie partie);
    }
    private OnItemClickListener listener;
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PartieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.party_item_layout, parent, false);
        return new PartieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PartieViewHolder holder, int position) {
        Partie partie = partieList.get(position);
        holder.bind(partie);
    }

    @Override
    public int getItemCount() {
        int itemCount = partieList != null ? partieList.size() : 0;
        return itemCount;
    }


    public class PartieViewHolder extends RecyclerView.ViewHolder {

        private TextView textViewPartieName;
        private TextView textViewNumRounds;

        private TextView textViewWinnerPlayers;
        private TextView textViewAllPlayers,textViewDate;
        private GestureDetectorCompat gestureDetector;

        public PartieViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewPartieName = itemView.findViewById(R.id.text_view_party_name);
            textViewNumRounds = itemView.findViewById(R.id.text_view_num_rounds);
            textViewWinnerPlayers = itemView.findViewById(R.id.text_view_winner_players);
            textViewAllPlayers = itemView.findViewById(R.id.text_view_all_players);
            textViewDate= itemView.findViewById(R.id.text_view_date);

            gestureDetector = new GestureDetectorCompat(itemView.getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    // Handle single tap action here
                    if (listener != null) {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            listener.onItemClick(partieList.get(position));
                        }
                    }
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    // Handle double tap action here
                    if (listener != null) {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            listener.onItemDoubleClick(partieList.get(position));
                            Log.d("fds", "onItemDoubleClick");
                        }
                    }
                    return true;
                }
            });

            // Set touch listener to detect gestures

        }


        public void bind(Partie partie) {
            //textViewPartieName.setText(partie.getName());
            GradientTextHelper.setGradientText(textViewPartieName, partie.getName(), R.color.startColor, R.color.endColor);
            textViewNumRounds.setVisibility(View.GONE);
            textViewAllPlayers.setVisibility(View.GONE);

            textViewWinnerPlayers.setVisibility(View.GONE);
            if(partie.getNumOfRounds()!=0){
                textViewNumRounds.setText("Bodovni prag: "+String.valueOf(partie.getNumOfRounds()));
            }else {
                textViewNumRounds.setText("Bodovni prag: UNKNOWN");

            }

            // Set winner players
            StringBuilder winnerPlayers = new StringBuilder("Dobitnici:  ");
            for (String winner : partie.getWinnerPlayerList()) {
                winnerPlayers.append(winner).append(" | ");
            }
            String stringWithoutLastChar = winnerPlayers.toString().substring(0, winnerPlayers.toString().length() - 2);
            textViewWinnerPlayers.setText(stringWithoutLastChar);

            // Set all players
            StringBuilder allPlayers = new StringBuilder("Igrači:  ");
            for (String player : partie.getAllPlayerList()) {
                allPlayers.append(player).append(" | ");
            }
            String stringWithoutLastChar2 = allPlayers.toString().toString().substring(0, allPlayers.toString().toString().length() - 2);

            textViewAllPlayers.setText(stringWithoutLastChar2);


            if (partie.getDateTime() != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy. \n      HH:mm");
                String formattedDate = dateFormat.format(partie.getDateTime().getTime());
                textViewDate.setText(formattedDate);

            }
        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onItemClick(partieList.get(position));
                            if(textViewNumRounds.getVisibility() == View.GONE) {
                                textViewNumRounds.setVisibility(View.VISIBLE);
                                textViewAllPlayers.setVisibility(View.VISIBLE);
                                textViewWinnerPlayers.setVisibility(View.VISIBLE);
                            }else{
                                textViewNumRounds.setVisibility(View.GONE);
                                textViewAllPlayers.setVisibility(View.GONE);
                                textViewWinnerPlayers.setVisibility(View.GONE);
                            }

                    }

                }
            }
        });
            itemView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return gestureDetector.onTouchEvent(event);
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    if (listener != null) {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            listener.onItemLongClick(partieList.get(position));
                        }
                    }
                    return true;
                }
            });

            itemView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            break;
                        case MotionEvent.ACTION_UP:
                       break;

                    }
                    return gestureDetector.onTouchEvent(event);
                }
            });


        }



    }
}