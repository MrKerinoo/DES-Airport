package core;

public class WipEvent extends Event {

    public WipEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() throws InterruptedException {
        AirportCore core = (AirportCore) this.eventCore;

        core.recordWip();

        double nextTime = core.getCurrentTime() + 3600;
        if (nextTime <= core.getMaxTime()) {
            WipEvent nextSurvey = new WipEvent(core);
            nextSurvey.setTime(nextTime);
            core.planEvent(nextSurvey);
        }
    }
}
