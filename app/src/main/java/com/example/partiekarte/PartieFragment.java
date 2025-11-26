package com.example.partiekarte;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;


public class PartieFragment extends Fragment implements PartieAdapter.OnItemClickListener {

    int count = 0;
    private RecyclerView recyclerViewParties;
    private PartieAdapter partieAdapter;
    private PartieViewModel partieViewModel;
    private static PartieDatabase partieDB;
    private ArrayAdapter<String> adapterForAddedUserNames;
    static View view;

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.bottom_navigation_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    // private PartieFragmentBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        view = inflater.inflate(R.layout.fragment_partie, container, false);
        setHasOptionsMenu(true);
        EditText editText = view.findViewById(R.id.setGameName2);
        editText.setVisibility(View.GONE);
        partieDB = PartieDatabase.getInstance(getContext());
        callFloatAddButton("start");
        adapterForAddedUserNames = new ArrayAdapter<>(this.getActivity(),
                android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        partieViewModel = new ViewModelProvider(this.getActivity()).get(PartieViewModel.class);
        partieViewModel.getAllParties().observe(this.getActivity(), parties -> {
            partieViewModel.logRetrievedParties();
            displayParties(parties);
        });
        getPlayersInBackground();
        setGameTypeButton();
        setSpinner();

        return view;

        //return binding.getRoot();

    }

    private void setSpinner() {
        getPartiesInBackground(new Consumer<List<Partie>>() {
            @Override
            public void accept(List<Partie> parties) {
                spinner(parties);

            }
        });
    }

    private void callFloatAddButton(String string) {


        FloatingActionButton addPartie = view.findViewById(R.id.btnOpenAddPartie);
        addPartie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (string.equals("start")) {
                    Intent intent = new Intent(getActivity(), AddPartieActivity.class);
                    startActivity(intent);
                } else {
                    saveGameName();
                }

            }
        });
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // binding = null;
    }

    public void spinner(List<Partie> parties) {
        EditText editText = view.findViewById(R.id.setGameName2);
        if (editText != null)
            editText.setVisibility(View.GONE);
        RelativeLayout rv = view.findViewById(R.id.spinnerGameTypePartieFragment);
        rv.setVisibility(View.VISIBLE);
        Spinner spinnerGameType = view.findViewById(R.id.spinnerGameType2PartieFragment);
        spinnerGameType.setVisibility(View.VISIBLE);
        List<String> gameNamesList = getGameNamesFromSharedPreferences();
        if (gameNamesList == null) {
            gameNamesList = new ArrayList<>();
        }
         gameNamesList.add(0,"SVE");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), R.layout.spinner_text, gameNamesList);
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown);
        spinnerGameType.setAdapter(adapter);

        spinnerGameType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedGame = parent.getItemAtPosition(position).toString();
                // Do something with the selected game
                Log.d("SelectedGameInStart", "Selected game: " + selectedGame);
                List<Partie> selparties = new ArrayList<Partie>();
                if (selectedGame.equals("SVE")) {
                    selparties.addAll(parties);
                } else {
                    for (Partie partie : parties) {
                        if (partie.getName().equals(selectedGame)) {
                            selparties.add(partie);
                        }
                    }
                }
                displayParties(selparties);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                displayParties(parties);

            }
        });
    }

    public class DeleteAllStringsAsyncTask extends AsyncTask<Void, Void, Void> {

        private final StringEntityDAO stringEntityDAO;

        public DeleteAllStringsAsyncTask(StringEntityDAO stringEntityDAO) {
            this.stringEntityDAO = stringEntityDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            stringEntityDAO.deleteAllStrings();
            return null;
        }
    }

    private void setGameTypeButton() {
        FloatingActionButton setGame = view.findViewById(R.id.setGameTypes);

        setGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                count++;
                if (count % 2 == 1) {

                    getAllStringsInBackground(new Consumer<List<String>>() {
                        @Override
                        public void accept(List<String> gameNames) {
                            for(String gameName : gameNames) {

                            }
                        }
                    }, new Consumer<List<StringEntity>>() {
                        @Override
                        public void accept(List<StringEntity> gameNamesEntities) {
                            displayGameNames(gameNamesEntities);
    //                            final List<String> gameNames = new ArrayList<>();
    //                            for(StringEntity gameName : gameNamesEntities) {
    //                                gameNames.add(gameName.getStringValue().trim());
    //                            }

                            getPartiesInBackground(new Consumer<List<Partie>>() {
                                @Override
                                public void accept(List<Partie> parties) {
//                                    for (Partie party : parties) {
//                                        if(!gameNames.contains(party.getName().trim())){
//                                            gameNames.add(party.getName().trim());
//                                            StringEntity entity = new StringEntity(party.getName().toUpperCase().trim());
//                                            entity.setIsHidden(0);
//                                            new Thread(new Runnable() {
//                                                @Override
//                                                public void run() {
//                                                    partieDB.stringEntityDAO().insertString(entity);
//                                                }
//                                            }).start();
//                                        }
//                                    }
                                }
                            });

                            callFloatAddButton("strings");
                            // Do something with the list of StringEntity objects if needed
                        }
                    });
                } else {
                    setSpinner();
                    callFloatAddButton("start");

                    spinner(getPartiesInBackground(new Consumer<List<Partie>>() {
                                @Override
                                public void accept(List<Partie> parties) {
                                }
                            })
                    );
                }
            }
        });
    }

    private void saveGameName() {
        EditText editText = view.findViewById(R.id.setGameName2);
        RelativeLayout rv = view.findViewById(R.id.spinnerGameTypePartieFragment);
        rv.setVisibility(View.INVISIBLE);

        String gameName = editText.getText().toString();
        if (!gameName.equals("")) {
            StringEntity stringEntity = new StringEntity(gameName.toUpperCase());
            stringEntity.setIsHidden(0);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    partieDB.stringEntityDAO().insertString(stringEntity);
                }
            }).start();
            editText.setText("");
        }
    }

    private void displayGameNames(List<StringEntity> gameNames) {
        EditText editText = view.findViewById(R.id.setGameName2);

        if (editText != null)
            editText.setVisibility(View.VISIBLE);
        RelativeLayout rv = view.findViewById(R.id.spinnerGameTypePartieFragment);
        rv.setVisibility(View.INVISIBLE);
        StringAdapter stringAdapter = new StringAdapter(getContext(), gameNames, new StringAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(StringEntity string) {

            }

            @Override
            public void onItemLongClick(StringEntity string) {
                if(string.getIsHidden().toString().trim().equals("0"))
                    string.setIsHidden(1);
                else
                    string.setIsHidden(0);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        partieDB.stringEntityDAO().updateString(string);
                        Log.d("oen",""+string.getIsHidden().toString());
                    }
                }).start();

                btnDelete("gameName", null,string);
            }
        });

        recyclerViewParties.setAdapter(stringAdapter);

            Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.rotate_in);
            recyclerViewParties.setAnimation(animation);


//        LayoutAnimationController layoutAnimationController = new LayoutAnimationController(animation);
//        layoutAnimationController.setDelay(0.15f); // Set delay if needed
//        layoutAnimationController.setOrder(LayoutAnimationController.ORDER_REVERSE); // Set animation order if needed
//        recyclerViewParties.setLayoutAnimation(layoutAnimationController);

    }



    public void deleteString(StringEntity string) {
        new DeleteStringEntityAsyncTask().execute(string);
    }

    private static class DeleteStringEntityAsyncTask extends AsyncTask<StringEntity, Void, Void> {
        private StringEntityDAO stringEntityDao;

        // Constructor to initialize StringEntityDAO
        public DeleteStringEntityAsyncTask() {
            PartieDatabase partieDatabase = PartieDatabase.getInstance(view.getContext());
            if (partieDatabase != null) {
                this.stringEntityDao = partieDatabase.stringEntityDAO();
            }
        }

        @Override
        protected Void doInBackground(StringEntity... stringEntities) {
            // Check if stringEntityDao is not null before invoking deleteString
            if (stringEntityDao != null && stringEntities.length > 0) {
                stringEntityDao.deleteString(stringEntities[0]);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Update UI or perform any post-execution tasks if needed
        }
    }

    @Override
    public void onItemClick(Partie partie) {

    }

    @Override
    public void onItemDoubleClick(Partie partie) {
        FloatingActionButton btnDelPartie = view.findViewById(R.id.deletePartie);

        btnDelPartie.setVisibility(View.GONE);

        Intent intent = new Intent(this.getActivity(), AddPartieActivity.class);
        intent.putStringArrayListExtra("allPlayersList", (ArrayList<String>) partie.getAllPlayerList());
        startActivity(intent);

    }

    @Override
    public void onItemLongClick(Partie partie) {
        View fragmentView = getView(); // Get the reference to the fragment's view
        if (fragmentView == null) {
            return; // Return if the fragment's view is not available
        }
        btnDelete("partie", partie,null);

    }

    private void btnDelete(String tipListe, Partie partie,StringEntity entity) {
        FloatingActionButton btnDelPartie = view.findViewById(R.id.deletePartie);
        if (btnDelPartie.getVisibility() == View.VISIBLE) {
            btnDelPartie.setVisibility(View.GONE);
            return;
        }
        btnDelPartie.setVisibility(View.VISIBLE);

        if (tipListe.equals("partie")) {
            Log.d("penierws", "dea");

            btnDelPartie.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    DeletePartieAsyncTask deleteTask = new DeletePartieAsyncTask();
                    deleteTask.execute(partie);
                    btnDelPartie.setVisibility(View.GONE);
                }
            });
        } else {
            btnDelPartie.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    deleteString(entity);
                    btnDelPartie.setVisibility(View.GONE);
                }
            });
        }

    }

    static class DeletePartieAsyncTask extends AsyncTask<Partie, Void, Void> {
        @Override
        protected Void doInBackground(Partie... parties) {
            // Perform the database operation to delete the Partie
            partieDB.partieDAO().deletePartie(parties[0]);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // Optionally, you can update the UI or show a message after the deletion is completed
        }
    }
//    private void groupByMonth(List<Partie> parties){
//        Map<String, List<ClipData.Item>> itemsByMonth = new TreeMap<>();
//        for (ClipData.Item item : parties) {
//            String monthKey = getMonthKey(item.getDate());
//            if (!itemsByMonth.containsKey(monthKey)) {
//                itemsByMonth.put(monthKey, new ArrayList<>());
//            }
//            itemsByMonth.get(monthKey).add(item);
//        }
//    }

    private void displayParties(List<Partie> parties) {
        recyclerViewParties = view.findViewById(R.id.recycler_view_parties);
        recyclerViewParties.setLayoutManager(new LinearLayoutManager(this.getActivity()));
        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.rotate_in);
        sortByDate(parties);
        partieAdapter = new PartieAdapter(parties);
        recyclerViewParties.setAnimation(animation);

        recyclerViewParties.setAdapter(partieAdapter);

        partieAdapter.setOnItemClickListener(this);

        LayoutAnimationController layoutAnimationController = new LayoutAnimationController(animation);
        layoutAnimationController.setDelay(0.15f); // Set delay if needed
        layoutAnimationController.setOrder(LayoutAnimationController.ORDER_REVERSE); // Set animation order if needed
        // Apply the layout animation to the container view
        // Change to your root layout id
        recyclerViewParties.setLayoutAnimation(layoutAnimationController);


    }

    public static void sortByDate(List<Partie> parties) {
        Collections.sort(parties, new Comparator<Partie>() {
            @Override
            public int compare(Partie partie1, Partie partie2) {
                Date date1 = partie1.getDateTime();
                Date date2 = partie2.getDateTime();
                return date2.compareTo(date1);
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
        return partiesForExport;
    }

    public void getPlayersInBackground() {
        partieDB.playerDAO().getAllPlayers().observe(this.getActivity(), new Observer<List<Player>>() {
            @Override
            public void onChanged(List<Player> players) {
                adapterForAddedUserNames.clear();
                for (Player player : players) {
                    adapterForAddedUserNames.add(player.getUserName().toString());
                }

            }
        });
    }


    public void getAllStringsInBackground(final Consumer<List<String>> callback, final Consumer<List<StringEntity>> callback2) {

        partieDB.stringEntityDAO().getAllStrings().observeForever(new Observer<List<StringEntity>>() {
            @Override
            public void onChanged(List<StringEntity> strings) {
                final List<String> gameNames = new ArrayList<>();
                final List<StringEntity> gameNamesEntities = new ArrayList<>();
                gameNamesEntities.addAll(strings);
                for (StringEntity string : gameNamesEntities) {
                    if(!string.getStringValue().isEmpty()){
                        gameNames.add(string.getStringValue().toUpperCase().trim());

                    }
                }
                partieDB.partieDAO().getAllParties().observeForever(new Observer<List<Partie>>() {
                    @Override
                    public void onChanged(List<Partie> parties) {
                        callback2.accept(gameNamesEntities);
                        gameNames.clear();
                        for (StringEntity string : gameNamesEntities) {
                            if(string.getIsHidden().toString().equals("0"))
                            gameNames.add(string.getStringValue().toUpperCase().trim());
                            Log.d("ewqe",""+string.getIsHidden().toString());
                        }
                        callback.accept(gameNames);
                        storeGameNamesInSharedPreferences(gameNames);
                    }
                });
            }
        });
    }

    private void storeGameNamesInSharedPreferences(List<String> gameNames) {
        // Convert gameNames list to JSON string
        Gson gson = new Gson();
        String gameNamesJson = gson.toJson(gameNames);

        // Get SharedPreferences instance
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyPrefs", getContext().MODE_PRIVATE);

        // Store JSON string in SharedPreferences with a unique key
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("gameNames", gameNamesJson);
        editor.apply();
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