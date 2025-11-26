package com.example.partiekarte;

import android.app.Application;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class PartieRepository {

    private PartieDAO partieDAO;
    private Executor executor;
    public PartieRepository(Application application) {
        PartieDatabase db = PartieDatabase.getInstance(application);
        partieDAO = db.partieDAO();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Partie>> getAllParties() {
        Log.d("PartieRepository", "Parties retrieved from DAO: " +  partieDAO.getAllParties().getValue());

        return  partieDAO.getAllParties();
    }
    public void deleteAllParties() {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                partieDAO.deleteAllParties();
            }
        });
    }
    public void loadPartiesFromDataSource() {
        // This method would typically initiate the loading of parties from your data source
        // For example, you might make a network request or load data from a local database
    }

    // You can define more methods here for other data operations
}
