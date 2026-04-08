package core.statistics;

import core.AirportCore;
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
        double currentTime = this.eventCore.getCurrentTime();
        double duration = currentTime - this.lastChangeTime;

        if (duration > 0 && currentTime > AirportCore.WARMUP_TIME) {
            double effectiveDuration = currentTime - Math.max(this.lastChangeTime, AirportCore.WARMUP_TIME);
            if (effectiveDuration > 0) {
                super.registerValue(this.lastValue, effectiveDuration);
            }
        }

        this.lastValue = value;
        this.lastChangeTime = currentTime;
    }

    @Override
    public double getMean() {
        double currentTime = eventCore.getCurrentTime();
        double measuredDuration = currentTime - AirportCore.WARMUP_TIME;

        if (measuredDuration <= 0) return 0;

        double lastSegmentDuration = currentTime - Math.max(this.lastChangeTime, AirportCore.WARMUP_TIME);
        double totalSum = this.sumValues + (this.lastValue * Math.max(0, lastSegmentDuration));
        return totalSum / measuredDuration;
    }

    @Override
    public double getStandardDeviation() {
        double currentTime = this.eventCore.getCurrentTime();
        double measuredDuration = currentTime - AirportCore.WARMUP_TIME;

        if (measuredDuration <= 0) return 0;

        double lastSegmentDuration = currentTime - Math.max(this.lastChangeTime, AirportCore.WARMUP_TIME);
        double totalSumPow = this.sumPowValues + (Math.pow(this.lastValue, 2) * Math.max(0, lastSegmentDuration));
        double mean = getMean();

        double variance = (totalSumPow / measuredDuration) - Math.pow(mean, 2);
        return Math.sqrt(Math.max(0, variance));
    }

    @Override
    public void reset() {
        super.reset();
        this.lastChangeTime = this.eventCore.getCurrentTime();
    }
}