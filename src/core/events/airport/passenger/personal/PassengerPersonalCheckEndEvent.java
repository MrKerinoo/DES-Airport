package core.events.airport.passenger.personal;

import core.EventCore;
import core.events.airport.passenger.PassengerEvent;

public class PassengerPersonalCheckEndEvent extends PassengerEvent {

    public PassengerPersonalCheckEndEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        // NAPLANUJ ZAČIATOK DETEKCIE KOVOV
        this.planDetection();

        //NAPLANUJ PREBRATIE PREPRAVIEK
        this.planTakeOverLuggage();
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Koniec osobnej prehliadky : " + this.getPassenger().toString();
    }
}
