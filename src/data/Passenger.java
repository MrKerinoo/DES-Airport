package data;

import java.util.ArrayList;
import java.util.List;

public class Passenger {
    private int id;
    private boolean inspection;
    private List<Luggage> luggageList;
    private int luggageHandoverCount;
    private int luggageTakeoverCount;
    private double arrivalTime;
    protected int selectedLane;
    protected boolean warmup;

    public Passenger (int id, boolean inspection, boolean warmup) {
        this.id = id;
        this.inspection = inspection;
        this.luggageList = new ArrayList<>();
        this.luggageHandoverCount = 0;
        this.luggageTakeoverCount = 0;
        this.warmup = warmup;
    }

    public int getId() {
        return this.id;
    }

    public void setArrivalTime(double time) {
        this.arrivalTime = time;
    }

    public boolean getInspection() {
        return this.inspection;
    }

    public double getArrivalTime() {
        return this.arrivalTime;
    }

    public List<Luggage> getLuggageList() {
        return this.luggageList;
    }

    public void setLuggageList(List<Luggage> luggageList) {
        this.luggageList = luggageList;
    }

    public int getLuggageCount() {
        return this.luggageList.size();
    }

    public int getSelectedLane() {
        return this.selectedLane;
    }

    public void setSelectedLane(int selectedLane) {
        this.selectedLane = selectedLane;
    }

    public void setLuggageHandoverCount(int count) {
        this.luggageHandoverCount = count;
    }

    public int getLuggageHandoverCount() {
        return this.luggageHandoverCount;
    }

    public void setLuggageTakeoverCount(int count) { this.luggageTakeoverCount = count;}

    public int getLuggageTakeoverCount() { return this.luggageTakeoverCount;}

    public boolean getWarmup() {
        return this.warmup;
    }

    public void setWarmup(boolean warmup) {
        this.warmup = warmup;
    }

    @Override
    public String toString() {
        StringBuilder luggageIds = new StringBuilder("[");

        for (int i = 0; i < this.luggageList.size(); i++) {
            luggageIds.append(this.luggageList.get(i).getId());

            if (i < this.luggageList.size() - 1) {
                luggageIds.append(", ");
            }
        }
        luggageIds.append("]");

        return "#" + this.id + " Cestujúci | Batožina: " + luggageIds;
    }
}
