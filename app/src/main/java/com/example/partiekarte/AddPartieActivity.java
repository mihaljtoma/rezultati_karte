package com.example.partiekarte;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

    import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddPartieActivity extends AppCompatActivity {
    private AddedPlayersAdapter partieAdapter;
    List<Player> playersList=new ArrayList<>();
    List<String> playersnamesList=new ArrayList<>();
    private  Snackbar snackbar;

    private String gameName;
    private RecyclerView recyclerViewParties;

    private PartieViewModel partieViewModel;
    PartieDatabase partieDB;
    Spinner spinnerGameType;
    ArrayAdapter<String> adapterForAddedUserNames;
    List<Partie> partiesList=new ArrayList<>();
    EditText  edtPlayerName, edtWinnerPlayers, edtNumRounds, edtAllPlayers;
    AutoCompleteTextView autoCompleteTextView,autoCompleteTextViewWinnerPlayers;
    List<String> addedPlayers;
    List<String> winnerPlayers=new ArrayList<>();
    List<String> allPlayers;
    private PartieDatabase partieDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_partie);
        edtAllPlayers = findViewById(R.id.edtAllPlayers);
        //edtPlayerName = findViewById(R.id.edtPlayerName);
        edtWinnerPlayers = findViewById(R.id.edtWinnerPlayers);
        edtNumRounds = findViewById(R.id.edtNumRounds);
        addedPlayers = new ArrayList<>();
        allPlayers = new ArrayList<>();
        partieDatabase = PartieDatabase.getInstance(getApplicationContext());
        spinnerGameType = findViewById(R.id.spinnerGameType);
        List<String> gameNamesList = new ArrayList<>();
        gameNamesList = getGameNamesFromSharedPreferences();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_text, gameNamesList);
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown);
        spinnerGameType.setAdapter(adapter);
        spinner();
        addDataFromIntentExtra();
        adapterForAddedUserNamesData();
        addPlayer();
        addWinner();
        partieViewModel = new ViewModelProvider(this).get(PartieViewModel.class);
        partieViewModel.getAllParties().observe(this, parties -> {
            // Handle the updated parties list if needed
            // For logging purposes, you can call the logRetrievedParties() method
            partieViewModel.logRetrievedParties();
        });
        partieDB = Room.databaseBuilder(getApplicationContext(),
                PartieDatabase.class, "partie_database").build();
        // Trigger data loading (if needed)
        partieViewModel.loadParties();

        btnSavepartie();

searchButton();

        partieDB = PartieDatabase.getInstance(this);

        getPlayersInBackground();
        ArrayAdapter<String> adapterForReccomendUserNames = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, playersnamesList);
        autoCompleteTextView = findViewById(R.id.autoCompleteTextView);
        autoCompleteTextView.setAdapter(adapterForReccomendUserNames);

        autoCompleteTextViewWinnerPlayers = findViewById(R.id.autoCompleteTextViewWinnerPlayers);
        autoCompleteTextViewWinnerPlayers.setAdapter(adapterForAddedUserNames);

        btnDeleteAll();
    }

    private void searchButton() {
        Button btnAddPlayer=findViewById(R.id.btnAddPlayer);
        FloatingActionButton searchButton = findViewById(R.id.searchPlayers);
        searchButton.setVisibility(View.VISIBLE);
        if (autoCompleteTextView != null) {
            autoCompleteTextView.setVisibility(View.VISIBLE);
        } else {
            Log.e("AddPartieActivity", "AutoCompleteTextView is null");
        }
        btnAddPlayer.setVisibility(View.GONE);
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(autoCompleteTextView.getVisibility() == View.GONE) {
                    autoCompleteTextView.setVisibility(View.VISIBLE);
                    btnAddPlayer.setVisibility(View.VISIBLE);
                }else{
                    autoCompleteTextView.setVisibility(View.GONE);
                    btnAddPlayer.setVisibility(View.GONE);
                }

            }
        });
    }

    private void btnDeleteAll() {
        ImageView btnDelete=findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar snackbar = Snackbar.make(view, "DELETE ALL[WARNING]", Snackbar.LENGTH_LONG)
                        .setAction("Yes", new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                // Your action when "Yes" is pressed
                                // For example, you can perform some action or navigate to another activity
                                partieViewModel.deleteAllParties();

                            }
                        });
                snackbar.show();

            }
        });
    }

    private void btnSavepartie() {
        FloatingActionButton btnSavePartie = findViewById(R.id.btnSavePartie);
        btnSavePartie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (partieDB != null) {
                    // Database instance is not null, proceed with operations
                    savePartie();
                } else {
                    // Handle the case where database instance is null
                    // Display an error message or perform alternative actions
                }
            }
        });
    }

    private void addWinner() {
        Button btnAddWinner = findViewById(R.id.btnAddWinner);
        btnAddWinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addDataFromIntentExtra();

                String playerName = autoCompleteTextViewWinnerPlayers.getText().toString().trim();
                if (!playerName.isEmpty() && addedPlayers.contains(playerName) && !winnerPlayers.contains(playerName)) {
                    winnerPlayers.add(playerName);
                    updateWinnerPlayersTextView();
                    autoCompleteTextViewWinnerPlayers.setText("");
                }
            }
        });
    }

    private void displayAddedPlayers() {
        TextView tvWinnerPlayers = findViewById(R.id.tvWinnerPlayers);
        tvWinnerPlayers.setVisibility(View.VISIBLE);
        recyclerViewParties = findViewById(R.id.recycler_view_added_players);
        recyclerViewParties.setLayoutManager(new LinearLayoutManager(AddPartieActivity.this,LinearLayoutManager.HORIZONTAL,false));
        partieAdapter = new AddedPlayersAdapter(AddPartieActivity.this, addedPlayers, new AddedPlayersAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String player) {
                if (!player.isEmpty() && addedPlayers.contains(player) && !winnerPlayers.contains(player)) {
                    winnerPlayers.add(player);
                    updateWinnerPlayersTextView();
                    autoCompleteTextViewWinnerPlayers.setText("");
                }
                Log.d("G", "onItemClick");
            }

            @Override
            public void onItemLongClick(String player) {

            }
        });
        recyclerViewParties.setAdapter(partieAdapter);
    }

    private void displayWinnerPlayers() {
        recyclerViewParties = findViewById(R.id.recycler_view_winner_players);
        recyclerViewParties.setLayoutManager(new LinearLayoutManager(AddPartieActivity.this,LinearLayoutManager.HORIZONTAL,false));
        partieAdapter = new AddedPlayersAdapter(AddPartieActivity.this, winnerPlayers, new AddedPlayersAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String player) {
                    winnerPlayers.remove(player);
                    updateWinnerPlayersTextView();
                    autoCompleteTextViewWinnerPlayers.setText("");
                Log.d("G", "onItemClick");
            }

            @Override
            public void onItemLongClick(String player) {

            }
        });
        recyclerViewParties.setAdapter(partieAdapter);
    }



    private void addPlayer() {
        Button btnAddPlayer = findViewById(R.id.btnAddPlayer);
        btnAddPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String playerName = autoCompleteTextView.getText().toString().trim();
                if (!playerName.isEmpty() && playersnamesList.contains(playerName) && !addedPlayers.contains(playerName)) {
                    addedPlayers.add(playerName);
                    allPlayers.add(playerName); // Add to allPlayers list as well
                    updateAddedPlayersTextView();
                    autoCompleteTextView.setText("");


                }
            }
        });
        addDataFromIntentExtra();
    }

    private void adapterForAddedUserNamesData() {
        addDataFromIntentExtra();
        adapterForAddedUserNames = new ArrayAdapter<>(AddPartieActivity.this,
                android.R.layout.simple_dropdown_item_1line, addedPlayers);
        adapterForAddedUserNames.clear();
        adapterForAddedUserNames.addAll(addedPlayers);

    }

    private void addDataFromIntentExtra() {
        Log.d("fwe","s");
        List<String> receivedStringList = getIntent().getStringArrayListExtra("allPlayersList");
        if (receivedStringList != null && addedPlayers.size() == 0) {
            for (String receivedString : receivedStringList) {
                String trimmedString = receivedString.trim();
                if (!trimmedString.isEmpty()) {
                    addedPlayers.add(trimmedString);
                    allPlayers.add(trimmedString);
                }
            }
            updateAddedPlayersTextView();
            View parentLayout = findViewById(android.R.id.content);
            Snackbar.make(parentLayout, "ADDED PLAYERS", Snackbar.LENGTH_SHORT).show();
        }

    }

    private void updateAddedPlayersTextView() {
        StringBuilder sb = new StringBuilder();
        for (String playerName : addedPlayers) {
            sb.append(playerName).append(", ");
        }
        String playersText = sb.toString();
        TextView tvAddedPlayers = findViewById(R.id.tvAddedPlayers);
        tvAddedPlayers.setText("Added Players: " + playersText);

        edtAllPlayers.setText(playersText);
        displayAddedPlayers();
    }
    private void updateWinnerPlayersTextView() {
        StringBuilder sb = new StringBuilder();
        for (String playerName : winnerPlayers) {
            sb.append(playerName).append(", ");
        }
        String playersText = sb.toString();
        edtWinnerPlayers.setText(playersText);
        displayWinnerPlayers();
    }
    public void spinner() {
        spinnerGameType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedGame = parent.getItemAtPosition(position).toString();
                gameName=selectedGame;
           }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Handle no selection if needed
            }
        });
    }
    private void savePartie() {
        spinner();
        if (gameName == null) {
            gameName="BRISKULA";
        }
        String winnerPlayersText = edtWinnerPlayers.getText().toString().trim();
        List<String> winnerPlayers = Arrays.asList(winnerPlayersText.split(","));
        Integer numRounds = 0;
        String allPlayersText = edtAllPlayers.getText().toString().trim();
        List<String> allPlayers = Arrays.asList(allPlayersText.split(","));

        if (!TextUtils.isEmpty(edtNumRounds.getText().toString().trim())) {
            numRounds = Integer.parseInt(edtNumRounds.getText().toString().trim());
        }

        Partie newPartie = new Partie(gameName,winnerPlayers,allPlayers,numRounds);
        addNewPartie(newPartie);

        Intent intent = new Intent(AddPartieActivity.this, FragmentActivity.class);
        startActivity(intent);
    }


    public void addNewPartie(Partie partie) {
        // Create a new Partie object
        Partie newPartie = partie;

        // Insert the new Partie object into the database
        new InsertPartieAsyncTask().execute(newPartie);
    }

    private class InsertPartieAsyncTask extends AsyncTask<Partie, Void, Void> {
        @Override
        protected Void doInBackground(Partie... parties) {
            partieDatabase.partieDAO().insertPartieWithDateTime(parties[0]);
            return null;
        }
    }




    public void getPlayersInBackground() {

        partieDB.playerDAO().getAllPlayers().observe(this, new Observer<List<Player>>() {
            @Override
            public void onChanged(List<Player> players) {
                // Clear the global list before adding new players to avoid duplicates
                playersList.clear();
                playersnamesList.clear();
                for (Player player : players) {
                    // Add each player to the global list
                    playersList.add(player);
                    playersnamesList.add(player.getUserName().toString());
                }

            }
        });
    }
    private List<String> getGameNamesFromSharedPreferences() {
        // Get SharedPreferences instance
        SharedPreferences sharedPreferences = this.getSharedPreferences("MyPrefs", this.MODE_PRIVATE);

        // Retrieve JSON string from SharedPreferences using the unique key
        String gameNamesJson = sharedPreferences.getString("gameNames", null);

        // Convert JSON string back to a List<String>
        Gson gson = new Gson();
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> gameNames = gson.fromJson(gameNamesJson, type);

        return gameNames;
    }
}