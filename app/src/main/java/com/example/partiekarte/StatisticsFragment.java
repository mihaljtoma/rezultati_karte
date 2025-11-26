package com.example.partiekarte;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;


public class StatisticsFragment extends Fragment {
    List<Partie> partiesList = new ArrayList<>();
    private PartieViewModel partieViewModel;
    ArrayAdapter<String> adapterForAddedUserNames;
    Spinner spinnerGameType;
    private String gameName="SVE";
    private Boolean isOnlyChoosen=false;
    private PartieDatabase partieDB;
    private PlayerAdapter2 playerAdapter;
    private RecyclerView recyclerViewPlayers;
    List<Player> playersList = new ArrayList<>();
    List<Player> players = new ArrayList<>();
    private AutoCompleteTextView autoCompleteTextViewStat;
    private Button btnAddPlayerStat;
    private Switch switchToggle;
    private TextView tvAddedPlayersStat,txtSwitch1Stat,txtSwitch2Stat;
    List<Player> filteredPlayers = new ArrayList<>();
    private List<String> addedPlayers = new ArrayList<>();
    List<String> playersNamesList = new ArrayList<>();
    private int numWinners=0;
    View view;
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.bottom_navigation_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_statitistics, container,false);
        setHasOptionsMenu(true);
        partieDB = PartieDatabase.getInstance(this.getActivity());
        txtSwitch1Stat=view.findViewById(R.id.txtswitch1);
        txtSwitch2Stat=view.findViewById(R.id.txtswitch2);
        autoCompleteTextViewStat = view.findViewById(R.id.autoCompleteTextViewStat);
        btnAddPlayerStat = view.findViewById(R.id.btnAddPlayerStat);
        tvAddedPlayersStat = view.findViewById(R.id.tvAddedPlayersStat);
        switchToggle = view.findViewById(R.id.switch1);

        getPartiesInBackground();
        getPlayersInBackground();
        searchButton();
        displayPlayers();
spinner();

        switchToggle.setVisibility(View.GONE);
        txtSwitch1Stat.setVisibility(View.GONE);
        txtSwitch2Stat.setVisibility(View.GONE);

        ArrayAdapter<String> adapterText = new ArrayAdapter<>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, playersNamesList);
        autoCompleteTextViewStat.setAdapter(adapterText);
        addPlayerStat();
        //generateData();

        return view;
    }
    @Override
    public void onResume() {
        super.onResume();
        spinner();
        ViewPager viewPager;
        viewPager = view.findViewById(R.id.view_pager);

        CustomPagerAdapter adapter = new CustomPagerAdapter(getContext(),numWinners,players);
        viewPager.setAdapter(adapter);
        if (viewPager != null && adapter != null) {
            adapter.startAnimation(viewPager.getCurrentItem());
        }
    }

    private void displayPlayers() {
        recyclerViewPlayers = view.findViewById(R.id.recycler_view_players_stat);
        recyclerViewPlayers.setLayoutManager(new LinearLayoutManager(getActivity()));

        partieViewModel = new ViewModelProvider(this).get(PartieViewModel.class);
        partieViewModel.getAllParties().observe(this.getActivity(), parties -> {
            // Update partiesList and playerAdapter here
            partiesList.clear();
            partiesList.addAll(parties);
            updatePlayersList();
        });
    }

    private void searchButton() {
        FloatingActionButton searchButton = view.findViewById(R.id.searchButton);
        searchButton.setVisibility(View.VISIBLE);
        autoCompleteTextViewStat.setVisibility(View.GONE);
        btnAddPlayerStat.setVisibility(View.GONE);
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(autoCompleteTextViewStat.getVisibility() == View.VISIBLE){
                    autoCompleteTextViewStat.setVisibility(View.GONE);
                    btnAddPlayerStat.setVisibility(View.GONE);
                }else{
                    autoCompleteTextViewStat.setVisibility(View.VISIBLE);
                    btnAddPlayerStat.setVisibility(View.VISIBLE);
                }


            }
        });
    }
    private void resetView() {
       //PieChart pieChart = view.findViewById(R.id.pieChartStat);
       // pieChart.setVisibility(View.GONE);
        LinearLayout linearLayout=view.findViewById(R.id.customViewsLin);
        linearLayout.setVisibility(View.GONE);

        switchToggle.setVisibility(View.GONE);
        txtSwitch1Stat.setVisibility(View.GONE);
        txtSwitch2Stat.setVisibility(View.GONE);
//        RecyclerView leg = view.findViewById(R.id.legendLayoutRecyclerView);
//leg.setVisibility(View.GONE);
        filteredPlayers.clear();
        addedPlayers.clear();
        getPlayersInBackground();
        getPartiesInBackground();

        updatePlayersList();
        updateAddedPlayersTextView();
        displayPlayers();

    }
    private void goBackButton() {
        FloatingActionButton goBackButton = view.findViewById(R.id.goBackButton);
        goBackButton.setVisibility(View.VISIBLE);

        goBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
resetView();
                goBackButton.setVisibility(View.GONE);
            }
        });
    }





    private void addPieChart() {
        if(filteredPlayers.size()>= 1) {
            LinearLayout linearLayout=view.findViewById(R.id.customViewsLin);
            linearLayout.setVisibility(View.VISIBLE);
            ViewPager viewPager;
            viewPager = view.findViewById(R.id.view_pager);
setupTabTitles();
            CustomPagerAdapter adapter = new CustomPagerAdapter(getContext(),numWinners,players);
            viewPager.setAdapter(adapter);
            TabLayout tabLayout;
            tabLayout = view.findViewById(R.id.tab_layout);
            tabLayout.setupWithViewPager(viewPager);

            // Optionally, set custom tab names
            setupTabTitles();
            goBackButton();
//            RelativeLayout relativeLayout=view.findViewById(R.id.pieChartStatLayout);
//            relativeLayout.setVisibility(View.VISIBLE);

//            createPieChart(pieChart, players, calculateTotalWins(pieChart,players));
            viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                    // Not needed
                }

                @Override
                public void onPageSelected(int position) {
                    // Start animation for the newly selected page
                    adapter.startAnimation(position);
                }

                @Override
                public void onPageScrollStateChanged(int state) {
                    // Not needed
                }
            });
        }

    }
    private void setupTabTitles() {
        TabLayout tabLayout;
        tabLayout = view.findViewById(R.id.tab_layout);
        TabLayout.Tab tabOne = tabLayout.getTabAt(0);
        if (tabOne != null) {
            tabOne.setIcon(R.drawable.vec_piechart);
            tabLayout.getTabAt(0).getIcon().setTint(Color.BLACK); // Set the tint color of the first tab icon
        }
        TabLayout.Tab tabTwo = tabLayout.getTabAt(1);
        if (tabTwo != null) {
            tabTwo.setIcon(R.drawable.vec_bar);
            tabLayout.getTabAt(1).getIcon().setTint(Color.BLACK);
        }
        TabLayout.Tab tabThree = tabLayout.getTabAt(2);
        if (tabThree != null) {
            tabThree.setIcon(R.drawable.vc_value_line);
        }
    }

    private void addPlayerStat() {
        btnAddPlayerStat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = autoCompleteTextViewStat.getText().toString().trim();
                if (!username.isEmpty() && playersNamesList.contains(username)  && !addedPlayers.contains(username)) {
                    addPlayer(username);
                    autoCompleteTextViewStat.setText("");
                }
            }
        });
    }

    public void switchForStats(){
        updateAddedPlayersTextView();
        addPieChart();
        switchToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    isOnlyChoosen=true;
                    updateAddedPlayersTextView();
                    addPieChart();

                } else {
                    isOnlyChoosen=false;
                    updateAddedPlayersTextView();
                    addPieChart();

                }
            }

        });

    }


    public void spinner() {

        spinnerGameType = (Spinner) view.findViewById(R.id.spinnerGameType2);
        List<String> gameNamesList = new ArrayList<>();

        gameNamesList = getGameNamesFromSharedPreferences();
        gameNamesList.add(0,"SVE");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), R.layout.spinner_text, gameNamesList);
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown);
        spinnerGameType.setAdapter(adapter);

        spinnerGameType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedGame = parent.getItemAtPosition(position).toString();
                // Do something with the selected game

                gameName=selectedGame;
                Log.d("SelectedGameInStart", "Selected game: " + selectedGame);
                if(filteredPlayers.size()>1){
                    updateAddedPlayersTextView();
                    addPieChart();
                }else{
                    updatePlayersList();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Handle no selection if needed
                gameName="SVE";
                updatePlayersList();
                Log.d("SelectedGameinNothingSeleted", "Selected game: " + gameName);

            }
        });
    }
//    private void setupPieChart() {
//        PieChart pieChart = view.findViewById(R.id.pieChartStat);
//        pieChart.setVisibility(View.VISIBLE);
//        pieChart.clearChart();
//        createPieChart(pieChart, players);
//    }
//
//    private int calculateTotalWins(PieChart pieChart, List<Player> playerList) {
//        int totalWins = 0;
//        for (Player player : playerList) {
//            totalWins += player.getPartiesWinCount(); // Assuming you have a method to get the wins of a player
//        }
//
//        int wins = numWinners - totalWins;
//        if (wins > 0) {
//            pieChart.addPieSlice(new PieModel("ostali", wins, Color.BLACK));
//        }
//
//        return totalWins;
//    }
//
//    private void createPieChart(PieChart pieChart, List<Player> playerList) {
//        List<LegendItem> legendItemList = new ArrayList<>();
//        for (PieModel pie : pieChart.getData()) {
//            if (pie.getLegendLabel().equals("ostali")) {
//                setLegendItemsForRest(legendItemList);
//            }
//        }
//        for (Player player : playerList) {
//            int wins = player.getPartiesWinCount();
//            int color = getColorForPlayer();
//            setLegendItems(legendItemList, color, player.getUserName());
//            pieChart.addPieSlice(new PieModel(player.getName(), wins, color));
//        }
//        populateLegendItems(legendItemList);
//        pieChart.startAnimation();
//    }
//
//    private void populateLegendItems(List<LegendItem> legendItemList) {
//        RecyclerView legendRecyclerView = view.findViewById(R.id.legendLayoutRecyclerView);
//        legendRecyclerView.setVisibility(View.VISIBLE);
//        LegendItemAdapter legendAdapter = new LegendItemAdapter(legendItemList);
//        legendRecyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));
//        legendRecyclerView.setAdapter(legendAdapter);
//    }
//
//    private void setLegendItems(List<LegendItem> legendItems, int color, String name) {
//        legendItems.add(new LegendItem(color, name));
//    }
//
//    private void setLegendItemsForRest(List<LegendItem> legendItems) {
//        legendItems.add(new LegendItem(Color.BLACK, "Ostali"));
//    }
//
//    private int getColorForPlayer() {
//        Random random = new Random();
//        // Generate RGB values within the range (0, 256) to create a color
//        int r = random.nextInt(256);
//        int g = random.nextInt(256);
//        int b = random.nextInt(256);
//        // Combine RGB values to create the color
//        return Color.rgb(r, g, b);
//    }
    private void addPlayer(String player) {
        addedPlayers.add(player);
        Log.d("hfgarhgoi", "fga  "+filteredPlayers.size());

        if(filteredPlayers.size()>= 1){
            Log.d("sg","fds");
            if (switchToggle != null) {
                // The Switch object is not null, so it's safe to call methods on it
                switchToggle.setVisibility(View.VISIBLE);
                txtSwitch1Stat.setVisibility(View.VISIBLE);
                txtSwitch2Stat.setVisibility(View.VISIBLE);

                switchForStats();

            } else {
                // The Switch object is null, so it was not found in the layout
                Log.e("Statitistics", "Switch object is null");
            }

        }
        updateAddedPlayersTextView();
    }

    // Method to update the added players TextView
    private void updateAddedPlayersTextView() {
        // Clear filteredPlayers if addedPlayers list is updated
        if (addedPlayers.size() == 1) {
            filteredPlayers.clear();
        }

        // Iterate over addedPlayers and players to find matching usernames
        for (String add : addedPlayers) {
            for (Player player : playersList) {
                if (add.trim().equals(player.getUserName().trim())) {
                    // Add the player to filteredPlayers if it's not already there
                    if (!filteredPlayers.contains(player)) {
                        filteredPlayers.add(player);

                    }
                    break; // No need to continue searching once a match is found
                }
            }
        }


        // Update the filtered players list with party counts
        updatePlayersList();

        // Update the adapter with the updated filtered players list
        if (playerAdapter != null) {
            playerAdapter.updateData(filteredPlayers);
            playerAdapter.notifyDataSetChanged();
        } else {
            playerAdapter = new PlayerAdapter2(this.getActivity(), filteredPlayers,new PlayerAdapter2.OnItemClickListener() {
                @Override
                public void onItemClick(Player player) {
                    // Handle item click here

                    Log.d("PlayerActivity", "Item clicked: " + player.getUserName());
                }

                @Override
                public void onItemLongClick(Player player) {


                    Log.d("PlayerActivity", "Item clicked: " + player.getUserName());

                }});
            recyclerViewPlayers.setAdapter(playerAdapter);

        }
    }


    private void updatePlayersList() {
        numWinners=0;
        // Only update RecyclerView when both partiesList and playersList are populated
        if (!partiesList.isEmpty() && !playersList.isEmpty()) {
            players.clear();
            if (filteredPlayers.size() > 1) {
                for (Player player : filteredPlayers) {
                    player.setPartiesCount(0);
                    player.setPartiesWinCount(0);
                    if(isOnlyChoosen){
                        numWinners=0;
                        for (Partie partie : partiesList)
                        {

                            if(!gameName.equals("SVE1") && !gameName.equals("SVE") && !partie.getName().trim().equals(gameName)) {
                                continue;
                            }
                            List<String> partiesPlayers=new ArrayList<>();
                            partiesPlayers=partie.getAllPlayerList();
                            Boolean containesAll=true,containesAll2=true;

                            for (Player player2 : filteredPlayers) {
                                Boolean containes=false;

                                for(String partyPlayer:partiesPlayers) {
                                    partyPlayer=partyPlayer.trim();
                                    if(partyPlayer.equals(player2.getUserName().trim())){
                                        containes=true;
                                        break;
                                    }
                                }
                                if(!containes)
                                    containesAll=false;
                            }
                            for(String partyPlayer:partiesPlayers) {
                                Boolean containes=false;

                                for (Player player2 : filteredPlayers) {

                                    partyPlayer=partyPlayer.trim();
                                    if(partyPlayer.equals(player2.getUserName().trim())){
                                        containes=true;
                                        break;
                                    }
                                }
                                if(!containes)
                                    containesAll2=false;
                            }


                            if(containesAll && containesAll2){
                                List<String> winplayersInPartie = partie.getWinnerPlayerList();
                                for (String partie2 : winplayersInPartie) {
                                    partie2 = partie2.trim();
                                    if (partie2.equals(player.getUserName())) {
                                        player.setPartiesWinCount(player.getPartiesWinCount()+1);

                                    }
                                }
                                player.setPartiesCount(player.getPartiesCount()+1);
                                players.add(player);

                            }
                        }
                    }else{
                        numWinners=0;
                        for (Partie partie : partiesList)
                        {

                            if(!gameName.equals("SVE1") && !gameName.equals("SVE") && !partie.getName().trim().equals(gameName)) {
                                continue;
                            }
                            List<String> partiesPlayers=new ArrayList<>();
                            partiesPlayers=partie.getAllPlayerList();
                            Boolean containesAll=true;

                            for (Player player2 : filteredPlayers) {
                                Boolean containes=false;

                                for(String partyPlayer:partiesPlayers) {
                                    partyPlayer=partyPlayer.trim();
                                    if(partyPlayer.equals(player2.getUserName().trim())){
                                        containes=true;
                                        break;
                                    }
                                }
                                if(!containes)
                                    containesAll=false;
                            }
                            if(containesAll ){

                                numWinners+=partie.getWinnerPlayerList().size();
                                Log.d("size",""+numWinners);
                                List<String> winplayersInPartie = partie.getWinnerPlayerList();
                                for (String partie2 : winplayersInPartie) {
                                    partie2 = partie2.trim();
                                    if (partie2.equals(player.getUserName())) {
                                        player.setPartiesWinCount(player.getPartiesWinCount()+1);

                                    }
                                }
                                player.setPartiesCount(player.getPartiesCount()+1);
                                players.add(player);
                            }
                        }
                    }

                }
            } else {
                for (Player player : playersList) {
                    int partyCount = 0, winPartyCount = 0;
                    for (Partie partie : partiesList) {
                        if(!gameName.equals("SVE1") && !gameName.equals("SVE") && !partie.getName().trim().equals(gameName)) {
                            continue;
                        }
                        List<String> playersInPartie = partie.getAllPlayerList();

                        for (String partie2 : playersInPartie) {
                            partie2 = partie2.trim();
                            if (partie2.equals(player.getUserName())) {
//
                                partyCount++;
                            }
                        }
                        List<String> winplayersInPartie = partie.getWinnerPlayerList();
                        for (String partie2 : winplayersInPartie) {
                            partie2 = partie2.trim();
                            if (partie2.equals(player.getUserName())) {
                                winPartyCount++;
                            }
                        }

                    }

                    player.setPartiesWinCount(winPartyCount);
                    player.setPartiesCount(partyCount);
                    players.add(player);
                }

                if (playerAdapter == null) {
                    playerAdapter = new PlayerAdapter2(this.getActivity(), players,new PlayerAdapter2.OnItemClickListener() {
                        @Override
                        public void onItemClick(Player player) {
                            Log.d("PlayerActivity", "Item clicked: " + player.getUserName());
                        }

                        @Override
                        public void onItemLongClick(Player player) {

                            addedPlayers.add(player.getUserName());
                            FloatingActionButton btnCheck=view.findViewById(R.id.btnAddToFilteredPlayers);
                            if(addedPlayers.size() > 1)
                                btnCheck.setVisibility(View.VISIBLE);
                            btnCheck.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if (switchToggle != null) {
                                        searchButton();
                                        switchToggle.setVisibility(View.VISIBLE);
                                        txtSwitch1Stat.setVisibility(View.VISIBLE);
                                        txtSwitch2Stat.setVisibility(View.VISIBLE);
                                        switchForStats();
                                    }
                                    updateAddedPlayersTextView();
                                    btnCheck.setVisibility(View.GONE);
                                }
                            });
                        }});
                    recyclerViewPlayers.setAdapter(playerAdapter);
                } else {
                    playerAdapter.notifyDataSetChanged();
                }
            }


        }
    }


    private void getPlayersInBackground() {
        partieDB.playerDAO().getAllPlayers().observe(this.getActivity(), players -> {
            playersList.clear();
            playersNamesList.clear();
            for (Player player : players) {
                playersList.add(player);
                playersNamesList.add(player.getUserName().trim());
            }
        });
    }

    private void getPartiesInBackground() {
        partieDB.partieDAO().getAllParties().observe(this.getActivity(), parties -> {
            partiesList.clear();
            partiesList.addAll(parties);
        });
    }
    private List<String> getGameNamesFromSharedPreferences() {
        // Get SharedPreferences instance
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyPrefs", getContext().MODE_PRIVATE);

        // Retrieve JSON string from SharedPreferences using the unique key
        String gameNamesJson = sharedPreferences.getString("gameNames", null);

        // Convert JSON string back to a List<String>
        Gson gson = new Gson();
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> gameNames = gson.fromJson(gameNamesJson, type);

        return gameNames;
    }
}

