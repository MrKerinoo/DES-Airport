package core;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public abstract class EventCore extends MonteCarloCore {

    protected PriorityQueue<Event> eventQue;
    protected double currentTime;
    protected double maxTime;

    protected boolean isPaused;
    protected boolean isWatching;
    protected boolean isReplicationDone;
    protected int sleepTime;
    protected final double sleepInterval;

    protected List<CoreObserver> observerList;
    protected String eventLog;

    public EventCore(double maxTime, double sleepInterval) {
        this.maxTime = maxTime;
        this.sleepInterval = sleepInterval;
        this.eventQue = new PriorityQueue<>();
        this.observerList = new ArrayList<>();
    }

    public double getCurrentTime() {
        return this.currentTime;
    }

    public void setCurrentTime(double currentTime) {
        this.currentTime = currentTime;
    }

    public void setIsPaused (boolean isPaused) {
        this.isPaused = isPaused;
    }

    public boolean getIsPaused() {
        return this.isPaused;
    }

    public void setIsWatching(boolean isWatching) {
        this.isWatching = isWatching;
    }

    public boolean getIsWatching () {
        return this.isWatching;
    }

    public void setSleepTime(int sleepTime) {
        this.sleepTime = sleepTime;
    }

    public int getSleepTime () {
        return this.sleepTime;
    }

    public double getSleepInterval () {
        return this.sleepInterval;
    }

    public String getEventLog() {
        return this.eventLog;
    }

    protected abstract void beforeSimulation();
    protected abstract void afterSimulation();
    protected abstract void beforeReplication();
    protected abstract void afterReplication();

    @Override
    protected void doReplication() throws InterruptedException {
        double lastLogTime = 0;
        while (this.isRunning && !eventQue.isEmpty()) {
            while (this.isPaused && this.isRunning) {
                Thread.sleep(100);
            }

            Event event = eventQue.poll();
            double eventTime = event.getTime();

            if (eventTime > this.maxTime) {
                this.currentTime = this.maxTime;
                this.isReplicationDone = true;
                break;
            }

            this.currentTime = eventTime;

            event.execute();

            if (this.isWatching) {
                if (!(event instanceof SleepEvent)) {
                    this.eventLog = String.format("[%.2f] %s", this.currentTime, event);
                    System.out.println("ČAS: " + this.currentTime + " - " + event);
                }
                this.refreshGUI();
            }

            if (this.currentTime - lastLogTime >= 1_000_000) {
                System.out.println("Aktuálny simulačný čas: " + this.currentTime);
                lastLogTime = this.currentTime;
            }
        }
    }

    public void planEvent(Event event) {
        if (event.getTime() < this.currentTime) return;
        this.eventQue.add(event);
    }

    public void registerObserver(CoreObserver observer) {
        this.observerList.add(observer);
    }

    protected void refreshGUI() {
        for (CoreObserver observer : this.observerList) {
            observer.refresh(this);
        }
    }

    public void setWatchingMode(boolean watching) {
        this.setIsWatching(watching);

        if (watching) {
            SleepEvent sleepEvent = new SleepEvent(this);
            sleepEvent.setTime(this.currentTime);

            this.planEvent(sleepEvent);
        }
    }
}
