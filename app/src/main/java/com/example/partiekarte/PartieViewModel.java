package com.example.partiekarte;
import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class PartieViewModel extends AndroidViewModel {

    private PartieRepository partieRepository;
    private LiveData<List<Partie>> allParties;

    public PartieViewModel(Application application) {
        super(application);
        partieRepository = new PartieRepository(application);
        allParties = partieRepository.getAllParties();
    }
    public void logRetrievedParties() {
        allParties.observeForever(parties -> {
            if (parties != null && parties.size() > 0) {
                for (Partie partie : parties) {
                    Log.d("PartieViewModel", "Retrieved Party: " + partie.getName() + ", Date: " + partie.getDateTime());
                    // Log other party details if needed
                }
            } else {
                Log.d("PartieViewModel", "No parties retrieved");
            }
        });
    }
    public LiveData<List<Partie>> getAllParties() {
        return allParties;
    }
    public void deleteAllParties() {
        partieRepository.deleteAllParties();
    }
    public void loadParties() {
        partieRepository.loadPartiesFromDataSource();
    }
}