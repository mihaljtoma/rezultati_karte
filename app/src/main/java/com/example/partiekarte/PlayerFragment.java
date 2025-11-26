package com.example.partiekarte;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;


public class PlayerFragment extends Fragment {

    private PartieDatabase partieDB;
    private PlayerAdapter playerAdapter;
    private PlayerDAO playerDao;
    private RecyclerView recyclerViewPlayers;
    List<Player> playersList=new ArrayList<>();
    private EditText editTextUsername, editTextName, editTextLastName;
    FloatingActionButton buttonSave,buttonGetData;
    private Switch switchMZ;
    private TextView txt1,txt2;
    private int daysBetween;
    private View view;
   // private PlayerFragmentBinding binding;
   public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
       inflater.inflate(R.menu.bottom_navigation_menu, menu);
       super.onCreateOptionsMenu(menu, inflater);
   }
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        view = inflater.inflate(R.layout.fragment_player, container, false);
        setHasOptionsMenu(true);

        // Ensure that the view is not null
        if (view == null) {
            Log.d("PartieFragment", "onCreateView: View is null");
            return null;
        }

        //binding = FragmentFirstBinding.inflate(inflater, container, false);

        //setContentView(R.layout.activity_player);
        playerDao = PartieDatabase.getInstance(getContext()).playerDAO();

        partieDB = PartieDatabase.getInstance(getContext());

        editTextUsername = view.findViewById(R.id.edit_text_username);
        editTextName = view.findViewById(R.id.edit_text_name);
        editTextLastName = view.findViewById(R.id.edit_text_lastname);
        buttonSave = view.findViewById(R.id.button_save);
        switchMZ=  view.findViewById(R.id.switchPlayer1);
        txt1=view.findViewById(R.id.txtswitchPlayer1);
        txt2=view.findViewById(R.id.txtswitchPlayer2);
        recyclerViewPlayers = view.findViewById(R.id.recycler_view_players);
        recyclerViewPlayers.setLayoutManager(new LinearLayoutManager(getActivity()));
        playerAdapter = new PlayerAdapter(playersList, new PlayerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Player player) {
                Log.d("PlayerActivity", "Item clicked: " + player.getUserName());
            }

            @Override
            public void onItemLongClick(Player player) {
                FloatingActionButton btnDelete = view.findViewById(R.id.deletePlayer);
                if (btnDelete.getVisibility() == View.VISIBLE) {
                    btnDelete.setVisibility(View.GONE);
                } else {
                    btnDelete.setVisibility(View.VISIBLE);
                    btnDelete.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            deletePlayer(player);
                            btnDelete.setVisibility(View.GONE);
                        }
                    });
                }
                Log.d("PlayerActivity", "Item long clicked: " + player.getUserName());
            }
        });
        recyclerViewPlayers.setAdapter(playerAdapter);

        getPlayersInBackground();
        getAddPlayer();
        ImageView btnDelete=view.findViewById(R.id.btnDelete2);
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


            }
        });
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextUsername.setVisibility(View.GONE);
                editTextName.setVisibility(View.GONE);
                editTextLastName.setVisibility(View.GONE);
                buttonSave.setVisibility(View.GONE);
                txt1.setVisibility(View.GONE);
                txt2.setVisibility(View.GONE);
                switchMZ.setVisibility(View.GONE);
                savePlayer();
            }
        });




return view;
        // return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //binding = null;
    }
    private void getAddPlayer() {
        FloatingActionButton fbAddPlayer=view.findViewById(R.id.btnOpenAddPlayer);
        fbAddPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextUsername.setVisibility(View.VISIBLE);
                editTextName.setVisibility(View.VISIBLE);
                editTextLastName.setVisibility(View.VISIBLE);
                buttonSave.setVisibility(View.VISIBLE);
                txt1.setVisibility(View.VISIBLE);
                txt2.setVisibility(View.VISIBLE);
                switchMZ.setVisibility(View.VISIBLE);
            }
        });
    }

    private void onItemClick(){


        playerAdapter = new PlayerAdapter(playersList, new PlayerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Player player) {
                // Handle item click here

                Log.d("PlayerActivity", "Item clicked: " + player.getUserName());
            }

            @Override
            public void onItemLongClick(Player player) {

                FloatingActionButton btnDelete=view.findViewById(R.id.deletePlayer);

                if(btnDelete.getVisibility() == View.VISIBLE){
                    btnDelete.setVisibility(View.GONE);
                }else{
                    btnDelete.setVisibility(View.VISIBLE);
                    btnDelete.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            deletePlayer(player);
                            btnDelete.setVisibility(View.GONE);

                        }
                    });

                }

                // Handle long item click here
                Log.d("PlayerActivity", "Item long clicked: " + player.getUserName());
            }
        });
        recyclerViewPlayers.setAdapter(playerAdapter);
    }
    public void deletePlayer(Player player) {
        if (playerDao != null) {
            new DeletePlayerAsyncTask().execute(player);
        } else {
            // Handle null playerDao case
        }
    }

    // AsyncTask to delete player from the databas
    private class DeletePlayerAsyncTask extends AsyncTask<Player, Void, Void> {
        private PlayerDAO playerDao = PartieDatabase.getInstance(getContext()).playerDAO();


        // Constructor to initialize PlayerDAO
        public DeletePlayerAsyncTask() {
            this.playerDao = playerDao;
        }

        @Override
        protected Void doInBackground(Player... players) {
            // Check if playerDao is not null before invoking deletePlayer
            if (playerDao != null && players.length > 0) {
                playerDao.deletePlayer(players[0]);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Update UI or perform any post-execution tasks if needed
        }
    }


    // AsyncTask to delete all players from the database
    private class DeleteAllPlayersTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            // Perform database operation in background thread
            playerDao.deleteAllPlayers();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Update UI or perform any post-execution tasks if needed
        }
    }


    private void savePlayer() {
        String username = editTextUsername.getText().toString().trim();
        String name = editTextName.getText().toString().trim();
        String lastName = editTextLastName.getText().toString().trim();

        if (username.isEmpty() || name.isEmpty() || lastName.isEmpty()) {
            View parentLayout = view.findViewById(android.R.id.content);
            Snackbar.make(view, "Failed to add to players", Snackbar.LENGTH_SHORT).show();
            return;
        }
        for (Player player : playersList) {
            if(player.getUserName().equals(username)){
                View parentLayout = view.findViewById(android.R.id.content);
                Snackbar.make(view, "Failed to add to players[TAKEN USERNAME]", Snackbar.LENGTH_SHORT).show();
                return;
            }
        }
        Player player = new Player(username, name, lastName);
        editTextUsername.setText("");
        editTextName.setText("");
        editTextLastName.setText("");
        // Perform database operation to insert the player
        new Thread(new Runnable() {
            @Override
            public void run() {
                partieDB.playerDAO().insertPlayer(player);
            }
        }).start();
    }


    private void getPlayersInBackground() {
        partieDB.playerDAO().getAllPlayers().observe(getActivity(), new Observer<List<Player>>() {
            @Override
            public void onChanged(List<Player> players) {
                playersList.clear();

                getPartiesInBackground(new Consumer<List<Partie>>() {
                    @Override
                    public void accept(List<Partie> parties) {
                        for (Player player : players) {
                            player.setLastGame(10000);
                            player.setPartiesWinCount(0);
                            player.setPartiesCount(0);
                            for (Partie partie : parties) {
                                Log.d("Plaaasdyer", String.valueOf(partie.getAllPlayerList().size()));
                                for (String pl : partie.getAllPlayerList()) {
                                    pl = pl.trim();
                                    if (pl.equals(player.getUserName().trim())) {
                                        player.setPartiesCount(player.getPartiesCount() + 1);
                                        LocalDate today = null;
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            today = LocalDate.now();
                                        }
                                        Date anotherDate = partie.getDateTime();
                                        LocalDate anotherLocalDate = null;
                                        if (anotherDate != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            anotherLocalDate = anotherDate.toInstant()
                                                    .atZone(ZoneId.systemDefault())
                                                    .toLocalDate();
                                        }
                                        int daysBetween = 10000;
                                        if (anotherLocalDate != null && today != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            daysBetween = (int) ChronoUnit.DAYS.between(anotherLocalDate, today);
                                        }

                                        player.setLastGame(daysBetween);
                                        break;
                                    }
                                }

                                for (String pl : partie.getWinnerPlayerList()) {
                                    pl = pl.trim();
                                    if (pl.equals(player.getUserName().trim())) {
                                        player.setPartiesWinCount(player.getPartiesWinCount() + 1);

                                    }}}

                            Log.d("Plaayer", String.valueOf(player.getPartiesWinCount()) + " " + player.getUserName() + " " + String.valueOf(player.getPartiesCount()));
                            playersList.add(player);
                        }
                        playerAdapter.notifyDataSetChanged();  // Notify the adapter of data changes
                    }
                });
            }
        });
    }


    public List<Partie> getPartiesInBackground(final Consumer<List<Partie>> callback) {
        List<Partie> partiesForExport = new ArrayList<>();
        partieDB.partieDAO().getAllParties().observe(this.getActivity(), new Observer<List<Partie>>() {
            @Override
            public void onChanged(List<Partie> parties) {
                partiesForExport.addAll(parties);
                callback.accept(parties); // Pass parties to the callback
            }
        });
        Log.d("pfe",String.valueOf(partiesForExport.size()));
        return partiesForExport;
    }
}