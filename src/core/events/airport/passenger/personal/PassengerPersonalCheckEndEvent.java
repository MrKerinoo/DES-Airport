package core.events.airport.passenger.personal;

import core.AirportCore;
import core.EventCore;
import core.events.airport.passenger.PassengerEvent;

public class PassengerPersonalCheckEndEvent extends PassengerEvent {

    public PassengerPersonalCheckEndEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();
        // NAPLANUJ ZAČIATOK DETEKCIE KOVOV
        this.planDetection();

        //NAPLANUJ PREBRATIE PREPRAVIEK
        this.planTakeOverLuggage();

        core.setPassengerInPersonalInspection(this.passenger.getSelectedLane(), null);
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Koniec osobnej prehliadky : " + this.getPassenger().toString();
    }
}
