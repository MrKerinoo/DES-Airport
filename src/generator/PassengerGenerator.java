package generator;

import data.Luggage;
import data.Passenger;
import intervals.Interval;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PassengerGenerator {
    private final EmpiricalGenerator luggageCountEmpirical;
    private final EmpiricalGenerator inspectionEmpirical;
    private int nextLuggageId = 0;

    public void setNextLuggageId(int id) {
        this.nextLuggageId = id;
    }

    public PassengerGenerator(Random rand) {
        List<Interval> luggageIntervals = new ArrayList<>();
        luggageIntervals.add(new Interval(0, 1, 0.15)); // 0
        luggageIntervals.add(new Interval(1, 2, 0.68)); // 1
        luggageIntervals.add(new Interval(2, 3, 0.17)); // 2

        this.luggageCountEmpirical = new EmpiricalGenerator(rand, new ArrayList<>(), luggageIntervals);

        List<Interval> inspectionIntervals = new ArrayList<>();

        inspectionIntervals.add(new Interval(0, 1, 0.81)); // FALSE
        inspectionIntervals.add(new Interval(1, 2, 0.19)); // TRUE

        this.inspectionEmpirical = new EmpiricalGenerator(rand, new ArrayList<>(), inspectionIntervals);
    }

    public Passenger generatePassenger(int passengerId, boolean warmup) {
        int luggageCount = this.luggageCountEmpirical.randInt();

        boolean inspection = this.inspectionEmpirical.randInt() == 1;

        Passenger passenger = new Passenger(passengerId, inspection, warmup);

        List<Luggage> luggageList = new ArrayList<>();
        for (int i = 0; i < luggageCount; i++) {
            luggageList.add(new Luggage(this.nextLuggageId++, passenger));
        }

        passenger.setLuggageList(luggageList);

        return passenger;
    }
}