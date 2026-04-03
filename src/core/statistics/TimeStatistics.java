package core.statistics;

import core.EventCore;

public class TimeStatistics extends Statistics {
    private EventCore eventCore;
    private double lastChangeTime = 0;
    private double lastValue = 0;

    public TimeStatistics(EventCore eventCore) {
        this.eventCore = eventCore;
    }

    @Override
    public void add(double value) {
        double duration = this.eventCore.getCurrentTime() - this.lastChangeTime;

        if (duration > 0) {
            super.registerValue(this.lastValue, duration);
        }

        this.lastValue = value;
        this.lastChangeTime = this.eventCore.getCurrentTime();
    }

    @Override
    public double getMean() {
        double currentTime = eventCore.getCurrentTime();

        if (currentTime == 0) return 0;

        double totalSum = this.sumValues + (this.lastValue * (currentTime - this.lastChangeTime));
        return totalSum / currentTime;
    }

    @Override
    public double getStandardDeviation() {
        double currentTime = this.eventCore.getCurrentTime();
        if (currentTime == 0) return 0;

        double duration = currentTime - this.lastChangeTime;
        double totalSumPow = this.sumPowValues + (Math.pow(this.lastValue, 2) * duration);
        double mean = getMean();

        double variance = (totalSumPow / currentTime) - Math.pow(mean, 2);
        return Math.sqrt(Math.max(0, variance));
    }

    @Override
    public void reset() {
        super.reset();
        this.lastChangeTime = 0;
        this.lastValue = 0;
    }
}