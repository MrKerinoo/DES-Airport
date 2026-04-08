package core;

import core.events.airport.passenger.PassengerArrivalEvent;
import core.statistics.DiscreteStatistics;
import core.statistics.TimeStatistics;
import data.Luggage;
import data.Passenger;
import generator.*;
import intervals.Interval;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static utils.TimeUtils.formatTime;

public class AirportCore extends EventCore {

    protected static final double SLEEP_INTERVAL = 0.323;
    public static final double WARMUP_TIME = 216_000;
    protected int infeedCapacity;
    protected int outfeedCapacity;
    protected Random rand;
    protected double capacity;
    protected int currentWipCount;

    //Warmup atributes
    protected List<List<Integer>> wipData = new ArrayList<>();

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

    //Cestujúci v detektore kovov
    protected List<Passenger> passengersInMetalDetector;
    //Cestujúci na osobnej prehliadke
    protected List<Passenger> passengersInPersonalInspection;
    //Prepravka na rontgenovej kontrole
    protected List<Luggage> luggagesInTrayDetector;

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

    public AirportCore(double maxTime) {
        super(maxTime + WARMUP_TIME, SLEEP_INTERVAL);
        this.setSleepTime(300);
        this.rand = new Random();

        this.capacity = 5760;
        this.infeedCapacity = 4;
        this.outfeedCapacity = 5;

        this.isWarmupFind = false;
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
        return this.totalCapacity;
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

    public double getCapacity() {
        return this.capacity;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    public void incCurrentWipCount() {
        this.currentWipCount++;
    }

    public void decCurrentWipCount() {
        this.currentWipCount--;
    }

    public Passenger getPassengerInPersonalInspection(int index) {
        return this.passengersInPersonalInspection.get(index);
    }

    public Passenger getPassengerInMetalDetector(int index) {
        return this.passengersInMetalDetector.get(index);
    }

    public Luggage getLuggageInTrayDetector(int index) {
        return this.luggagesInTrayDetector.get(index);
    }

    public void setPassengerInMetalDetector(int index, Passenger passengerInMetalDetector) {
        this.passengersInMetalDetector.set(index, passengerInMetalDetector);
    }

    public void setPassengerInPersonalInspection(int index, Passenger passengerInPersonalInspection) {
        this.passengersInPersonalInspection.set(index, passengerInPersonalInspection);
    }

    public void setLuggageInTrayDetector(int index, Luggage luggageInTrayDetector) {
        this.luggagesInTrayDetector.set(index, luggageInTrayDetector);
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
        //WARMUP STATISTICS
        if (this.isWarmupFind) {
            this.wipData.clear();
            int intervals = (int) (this.maxTime / 3600) + 1;
            for (int i = 0; i < intervals; i++) {
                this.wipData.add(new ArrayList<>());
            }
        }

        //LOCAL STATISTICS
        this.totalCapacity = 0;
        this.totalTimeInSystem = new DiscreteStatistics();
        this.meanPassengerCountInUnloadingQue = new TimeStatistics(this);
        this.meanPassengerCountInLoadingQue = new TimeStatistics(this);

        //GLOBAL STATISTICS
        this.globalTotalCapacity = new DiscreteStatistics();
        this.globalTotalTimeInSystem = new DiscreteStatistics();
        this.globalMeanPassengerCountInLoadingQue = new DiscreteStatistics();
        this.globalMeanPassengerCountInUnloadingQue = new DiscreteStatistics();

        //GENERATORS
        List<Interval> queueIntervals = new ArrayList<>();
        queueIntervals.add(new Interval(0, 1, 0.50)); // 0
        queueIntervals.add(new Interval(1, 2, 0.50)); // 1
        this.queueGenerator = new EmpiricalGenerator(this.rand, List.of(), queueIntervals);
        this.arrivalGenerator = new ExponentialGenerator(this.rand, (86_400 / capacity));
        this.passengerGenerator = new PassengerGenerator(this.rand);

        this.metalDetectorGenerators = new ArrayList<>();
        this.trayGenerators = new ArrayList<>();
        this.personalInspectionGenerators = new ArrayList<>();

        this.detectorAvailabilityList = new ArrayList<>();
        this.trayAvailabilityList = new ArrayList<>();

        this.passengersInMetalDetector = new ArrayList<>();
        this.passengersInPersonalInspection = new ArrayList<>();
        this.luggagesInTrayDetector = new ArrayList<>();

        //QUES
        this.loadingPassengerQueueList = new ArrayList<>();
        this.unloadingPassengerQueueList = new ArrayList<>();
        this.metalDetectorQueueList = new ArrayList<>();
        this.infeedBeltTrayList = new ArrayList<>();
        this.outfeedBeltTrayList = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            this.detectorAvailabilityList.add(true);
            this.trayAvailabilityList.add(true);

            this.passengersInMetalDetector.add(i, null);
            this.passengersInPersonalInspection.add(i, null);
            this.luggagesInTrayDetector.add(i, null);

            this.metalDetectorGenerators.add(new ContinuousGenerator(this.rand, 6, 27));
            this.trayGenerators.add(new ContinuousGenerator(this.rand, 9, 46));
            this.personalInspectionGenerators.add(new TriangularGenerator(this.rand, 10, 120, 35));

            this.loadingPassengerQueueList.add(new ArrayList<>());
            this.unloadingPassengerQueueList.add(new ArrayList<>());
            this.metalDetectorQueueList.add(new ArrayList<>());
            this.infeedBeltTrayList.add(new ArrayList<>());
            this.outfeedBeltTrayList.add(new ArrayList<>());
        }

        System.out.println("------- START SIMULACIE -------");
    }

    protected void afterSimulation() {
        System.out.println("------- STATISTICKY PREHLAD -------");

        double meanSeconds = this.globalTotalTimeInSystem.getMean();

        String formattedTime = formatTime(meanSeconds);

        double capacity = this.globalTotalCapacity.getMean();
        double avgWaitingToUnload = this.globalMeanPassengerCountInUnloadingQue.getMean();
        double avgWaitingToLoad = this.globalMeanPassengerCountInLoadingQue.getMean();

        System.out.printf("KAPACITA : %.2f%n", capacity);

        System.out.println("1. Priemerná doba strávená cestujúcim na kontrole : " + formattedTime);

        System.out.printf("2. Priemerný počet čakajúcich na prevzatie batožiny : %.2f%n", avgWaitingToUnload);
        System.out.printf("3. Priemerný počet čakajúcich na začiatok prehliadky : %.2f%n", avgWaitingToLoad);

        System.out.println("-----------------------------------");

        this.refreshGUI();

        //WARMUP DATA
        if (this.isWarmupFind) {
            this.exportWipToCSV();
            this.wipData.clear();
        }

        System.out.println("------- KONIEC SIMULACIE -------");
    }

    @Override
    protected void beforeReplication() {
        this.setCurrentTime(0);
        this.passengerGenerator.setNextLuggageId(0);
        this.eventQue.clear();
        this.currentWipCount = 0;

        this.resetStatistics();

        this.resetQueues();

        if (this.isWatching) {
            this.setWatchingMode(true);
        } else {
            this.isWatching = true;
            this.refreshGUI();
            this.isWatching = false;
        }

        PassengerArrivalEvent arrivalEvent = new PassengerArrivalEvent(this);
        arrivalEvent.setTime(0);
        arrivalEvent.setPassenger(this.passengerGenerator.generatePassenger(0, this.isWarmupFind));

        if (this.isWarmupFind) {
            WipEvent wipEvent = new WipEvent(this);
            wipEvent.setTime(0);
            this.planEvent(wipEvent);
        } else {
            WarmupEvent warmupEvent = new WarmupEvent(this);
            warmupEvent.setTime(WARMUP_TIME);
            this.planEvent(warmupEvent);
        }

        this.planEvent(arrivalEvent);

        if (this.currentTime > WARMUP_TIME) {
            this.refreshGUI();
        }
    }

    @Override
    protected void afterReplication() {
        if (this.isReplicationDone) {
            System.out.println("ZARATANA REPLIKACIA: " + this.currentReplication);
            this.globalTotalCapacity.add(this.totalCapacity);
            this.globalTotalTimeInSystem.add(this.totalTimeInSystem.getMean());
            this.globalMeanPassengerCountInUnloadingQue.add(this.meanPassengerCountInUnloadingQue.getMean());
            this.globalMeanPassengerCountInLoadingQue.add(this.meanPassengerCountInLoadingQue.getMean());

            System.out.println("------- STATISTICKY PREHLAD -------");

            double meanSeconds = this.globalTotalTimeInSystem.getMean();

            String formattedTime = formatTime(meanSeconds);

            double capacity = this.globalTotalCapacity.getMean();
            double avgWaitingToUnload = this.globalMeanPassengerCountInUnloadingQue.getMean();
            double avgWaitingToLoad = this.globalMeanPassengerCountInLoadingQue.getMean();

            System.out.printf("KAPACITA : %.2f%n", capacity);

            System.out.println("1. Priemerná doba strávená cestujúcim na kontrole : " + formattedTime);

            System.out.printf("2. Priemerný počet čakajúcich na prevzatie batožiny : %.2f%n", avgWaitingToUnload);
            System.out.printf("3. Priemerný počet čakajúcich na začiatok prehliadky : %.2f%n", avgWaitingToLoad);

            System.out.println("-----------------------------------");
        }

        this.refreshGUI();
    }

    protected void resetStatistics() {
        this.totalCapacity = 0;
        this.totalTimeInSystem.reset();
        this.meanPassengerCountInLoadingQue.reset();
        this.meanPassengerCountInUnloadingQue.reset();
    }

    protected void resetQueues() {
        for (int i = 0; i < 2; i++) {
            this.setDetectorAvailability(i, true);
            this.setTrayAvailability(i, true);

            this.loadingPassengerQueueList.get(i).clear();
            this.unloadingPassengerQueueList.get(i).clear();
            this.metalDetectorQueueList.get(i).clear();
            this.infeedBeltTrayList.get(i).clear();
            this.outfeedBeltTrayList.get(i).clear();

            this.passengersInMetalDetector.set(i, null);
            this.passengersInPersonalInspection.set(i, null);
            this.luggagesInTrayDetector.set(i, null);
        }
    }

    protected void recordWip() {
        int index = (int) (this.currentTime / 3600);

        if (index >= 0 && index < this.wipData.size()) {
            this.wipData.get(index).add(this.currentWipCount);
        }
    }

    private void exportWipToCSV() {
        File folder = new File("data/eyeballing");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        this.writeWipCsvFile("data/eyeballing/warmup.csv");
    }

    /**
     * Kód vytvorený s pomocou AI, zdokumentované v kapitole 1.5
     */
    private void writeWipCsvFile(String path) {
        try (java.io.FileWriter writer = new java.io.FileWriter(path)) {
            if (this.wipData.isEmpty() || this.wipData.get(0).isEmpty()) {
                return;
            }

            StringBuilder header = new StringBuilder("Minuta");
            int numReplications = this.wipData.get(0).size();
            for (int r = 1; r <= numReplications; r++) {
                header.append(";Repl_").append(r);
            }
            header.append(";Priemer");
            writer.write(header + "\n");

            for (int i = 0; i < this.wipData.size(); i++) {
                StringBuilder line = new StringBuilder();
                line.append(i);

                List<Integer> valuesInMinute = this.wipData.get(i);
                double sum = 0;

                for (Integer wipValue : valuesInMinute) {
                    line.append(";").append(wipValue);
                    sum += wipValue;
                }

                double average = valuesInMinute.isEmpty() ? 0 : sum / valuesInMinute.size();
                line.append(";").append(String.format("%.2f", average).replace('.', ','));

                writer.write(line + "\n");
            }

            System.out.println("ZÁVER: Export WIP dát s priemerom dokončený do: " + path);

        } catch (java.io.IOException e) {
            System.err.println("Chyba pri zápise CSV: " + e.getMessage());
        }
    }
}
