package core;

import core.events.airport.passenger.PassengerArrivalEvent;
import core.statistics.DiscreteStatistics;
import core.statistics.TimeStatistics;
import data.Luggage;
import data.Passenger;
import generator.*;
import intervals.Interval;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AirportCore extends EventCore {

    protected static final double SLEEP_INTERVAL = 0.373;
    protected int infeedCapacity;
    protected int outfeedCapacity;
    protected int nextLuggageId = 0;

    //Štatistiky
    protected int totalCapacity;
    protected DiscreteStatistics totalTimeInSystem;
    protected TimeStatistics meanPassengerCountInUnloadingQue;
    protected TimeStatistics meanPassengerCountInLoadingQue;

    protected DiscreteStatistics globalTotalCapacity;
    protected DiscreteStatistics globalTotalTimeInSystem;
    protected DiscreteStatistics globalMeanPassengerCountInUnloadingQue;
    protected DiscreteStatistics globalMeanPassengerCountInLoadingQue;

    protected List<Boolean> trayAvailabilityList;
    protected List<Boolean> detectorAvailabilityList;

    //Generátor náhodného vybratia radu
    protected EmpiricalGenerator queueGenerator;
    //Generátor príchodov
    protected ExponentialGenerator arrivalGenerator;
    //Generátor na detektor kovov
    protected List<ContinuousGenerator> metalDetectorGenerators;
    //Generátor na rontgenovu kontrolu prepraviek
    protected List<ContinuousGenerator> trayGenerators;
    //Generátor na vykonanie osobnej prehliadky
    protected List<TriangularGenerator> personalInspectionGenerators;
    //Generátor cestujúcich
    protected PassengerGenerator passengerGenerator;

    //Front čakajúcich cestujúcich na odovzdanie prepraviek
    protected List<List<Passenger>> loadingPassengerQueueList;
    //Front čakajúcich cestujúcich na prebratie prepraviek
    protected List<List<Passenger>> unloadingPassengerQueueList;
    //Front čakajúcich cestujúcich na detektor kovov
    protected List<List<Passenger>> metalDetectorQueueList;
    //Front prepraviek na vstupnom páse
    protected List<List<Luggage>> infeedBeltTrayList;
    //Front prepraviek na výstupnom páse
    protected List<List<Luggage>> outfeedBeltTrayList;

    public AirportCore(Random rand, double maxTime) {
        super(maxTime, SLEEP_INTERVAL);
        this.setSleepTime(300);

        this.infeedCapacity = 4;
        this.outfeedCapacity = 5;

        this.detectorAvailabilityList = new ArrayList<>();
        this.trayAvailabilityList = new ArrayList<>();

        //STATISTICS
        this.totalCapacity = 0;
        this.totalTimeInSystem = new DiscreteStatistics();
        this.meanPassengerCountInUnloadingQue = new TimeStatistics(this);
        this.meanPassengerCountInLoadingQue = new TimeStatistics(this);

        //GLOGBAL STATISTICS
        this.globalTotalCapacity = new DiscreteStatistics();
        this.globalTotalTimeInSystem = new DiscreteStatistics();
        this.globalMeanPassengerCountInLoadingQue = new DiscreteStatistics();
        this.globalMeanPassengerCountInUnloadingQue = new DiscreteStatistics();

        //GENERATORS
        List<Interval> queueIntervals = new ArrayList<>();
        queueIntervals.add(new Interval(0, 1, 0.50)); // 0
        queueIntervals.add(new Interval(1, 2, 0.50)); // 1
        this.queueGenerator = new EmpiricalGenerator(rand, List.of(), queueIntervals);
        //TO DO: Zistit prúd
        this.arrivalGenerator = new ExponentialGenerator(rand, 15);
        this.passengerGenerator = new PassengerGenerator(rand);

        this.metalDetectorGenerators = new ArrayList<>();
        this.trayGenerators = new ArrayList<>();
        this.personalInspectionGenerators = new ArrayList<>();

        //QUES
        this.loadingPassengerQueueList = new ArrayList<>();
        this.unloadingPassengerQueueList = new ArrayList<>();
        this.metalDetectorQueueList = new ArrayList<>();
        this.infeedBeltTrayList = new ArrayList<>();
        this.outfeedBeltTrayList = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            this.detectorAvailabilityList.add(true);
            this.trayAvailabilityList.add(true);

            this.metalDetectorGenerators.add(new ContinuousGenerator(rand, 6, 27));
            this.trayGenerators.add(new ContinuousGenerator(rand, 9, 46));
            this.personalInspectionGenerators.add(new TriangularGenerator(rand, 10, 120, 35));

            this.loadingPassengerQueueList.add(new ArrayList<>());
            this.unloadingPassengerQueueList.add(new ArrayList<>());
            this.metalDetectorQueueList.add(new ArrayList<>());
            this.infeedBeltTrayList.add(new ArrayList<>());
            this.outfeedBeltTrayList.add(new ArrayList<>());
        }
    }

    //STATISTICS
    public DiscreteStatistics getTotalTimeInSystem() {
        return totalTimeInSystem;
    }

    public TimeStatistics getMeanPassengerCountInUnloadingQue() {
        return meanPassengerCountInUnloadingQue;
    }

    public TimeStatistics getMeanPassengerCountInLoadingQue() {
        return meanPassengerCountInLoadingQue;
    }

    public DiscreteStatistics getGlobalTotalCapacity() {
        return globalTotalCapacity;
    }

    public DiscreteStatistics getGlobalTotalTimeInSystem() {
        return globalTotalTimeInSystem;
    }

    public DiscreteStatistics getGlobalMeanPassengerCountInUnloadingQue() {
        return globalMeanPassengerCountInUnloadingQue;
    }

    public DiscreteStatistics getGlobalMeanPassengerCountInLoadingQue() {
        return globalMeanPassengerCountInLoadingQue;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void incTotalCapacity() {
        this.totalCapacity++;
    }

    // ATTRIBUTES

    public void setInfeedCapacity(int infeedCapacity) {
        this.infeedCapacity = infeedCapacity;
    }

    public int getInfeedCapacity() {
        return this.infeedCapacity;
    }

    public void setOutfeedCapacity(int outfeedCapacity) {
        this.outfeedCapacity = outfeedCapacity;
    }

    public int getOutfeedCapacity() {
        return this.outfeedCapacity;
    }

    public void setDetectorAvailability(int index, boolean value) {
        this.detectorAvailabilityList.set(index, value);
    }

    public boolean getDetectorAvailability(int index) {
        return this.detectorAvailabilityList.get(index);
    }

    public void setTrayAvailability(int index, boolean value) {
        this.trayAvailabilityList.set(index, value);
    }

    public boolean getTrayAvailability(int index) {
        return this.trayAvailabilityList.get(index);
    }

    // GENERATORS
    public EmpiricalGenerator getQueueGenerator() {
        return this.queueGenerator;
    }

    public ExponentialGenerator getArrivalGenerator() {
        return this.arrivalGenerator;
    }

    public PassengerGenerator getPassengerGenerator() {return this.passengerGenerator;}

    public ContinuousGenerator getMetalDetectorGenerator(int index) {
        if (index >= 0 && index < this.metalDetectorGenerators.size()) {
            return this.metalDetectorGenerators.get(index);
        }
        return null;
    }

    public ContinuousGenerator getTrayGenerator(int index) {
        if (index >= 0 && index < this.trayGenerators.size()) {
            return this.trayGenerators.get(index);
        }
        return null;
    }

    public TriangularGenerator getPersonalInspectionGenerator(int index) {
        if (index >= 0 && index < this.personalInspectionGenerators.size()) {
            return this.personalInspectionGenerators.get(index);
        }
        return null;
    }

    // QUEUES
    public List<Passenger> getLoadingQueue(int index) {
        return this.loadingPassengerQueueList.get(index);
    }

    public List<Passenger> getUnloadingQueue(int index) {
        return this.unloadingPassengerQueueList.get(index);
    }

    public List<Passenger> getMetalDetectorQueue(int index) {
        return this.metalDetectorQueueList.get(index);
    }

    public List<Luggage> getInfeedTrayList(int index) {
        return this.infeedBeltTrayList.get(index);
    }

    public List<Luggage> getOutfeedTrayList(int index) {
        return this.outfeedBeltTrayList.get(index);
    }

    @Override
    protected void beforeSimulation() {
        System.out.println("START SIMULACIE");

        //ZRESETOVAT GENERATORY / RADY
    }

    protected void afterSimulation() {

        System.out.println("------- STATISTICKY PREHLAD -------");

        double meanSeconds = this.globalTotalTimeInSystem.getMean();

        int totalS = (int) meanSeconds;

        int h = totalS / 3600;
        int m = (totalS % 3600) / 60;
        int s = totalS % 60;

        double capacity = this.globalTotalCapacity.getMean();
        double avgWaitingToUnload = this.globalMeanPassengerCountInUnloadingQue.getMean();
        double avgWaitingToLoad = this.globalMeanPassengerCountInLoadingQue.getMean();

        System.out.println(String.format("KAPACITA : %.2f", capacity));

        // Formát %d:%02d:%02d vypíše napr. 1:05:09
        System.out.println(String.format("1. Priemerná doba strávená cestujúcim na kontrole : %d:%02d:%02d", h, m, s));

        System.out.println(String.format("2. Priemerný počet čakajúcich na prevzatie batožiny : %.2f", avgWaitingToUnload));
        System.out.println(String.format("3. Priemerný počet čakajúcich na začiatok prehliadky : %.2f", avgWaitingToLoad));

        System.out.println("-----------------------------------");
    }

    @Override
    protected void beforeReplication() {
        this.setCurrentTime(0);
        this.nextLuggageId = 0;
        this.eventQue.clear();

        if (this.isWatching) {
            this.setWatchingMode(true);
        }

        this.totalCapacity = 0;
        this.totalTimeInSystem.reset();
        this.meanPassengerCountInLoadingQue.reset();
        this.meanPassengerCountInUnloadingQue.reset();

        for (int i = 0; i < 2; i++) {
            this.setDetectorAvailability(i, true);
            this.setTrayAvailability(i, true);

            this.loadingPassengerQueueList.get(i).clear();
            this.unloadingPassengerQueueList.get(i).clear();
            this.metalDetectorQueueList.get(i).clear();
            this.infeedBeltTrayList.get(i).clear();
            this.outfeedBeltTrayList.get(i).clear();
        }

        PassengerArrivalEvent arrivalEvent = new PassengerArrivalEvent(this);
        arrivalEvent.setTime(0);
        arrivalEvent.setPassenger(this.passengerGenerator.generatePassenger(0));

        this.planEvent(arrivalEvent);

        this.refreshGUI();
    }

    @Override
    protected void afterReplication() {
        if (this.isReplicationDone) {
            this.globalTotalCapacity.add(this.totalCapacity);
            this.globalTotalTimeInSystem.add(this.totalTimeInSystem.getMean());
            this.globalMeanPassengerCountInUnloadingQue.add(this.meanPassengerCountInUnloadingQue.getMean());
            this.globalMeanPassengerCountInLoadingQue.add(this.meanPassengerCountInLoadingQue.getMean());
        }

        this.refreshGUI();
    }
}
