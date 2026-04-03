package core.events.airport.passenger.detector;

import core.AirportCore;
import core.EventCore;
import core.events.airport.passenger.PassengerEvent;
import core.events.airport.passenger.personal.PassengerPersonalCheckStartEvent;

public class PassengerDetectorCheckEndEvent extends PassengerEvent {

    public PassengerDetectorCheckEndEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();

        // AK IDE NA OSOBNÚ PREHLIADKU
        if (this.passenger.getInspection()) {
            PassengerPersonalCheckStartEvent passengerPersonalCheckStartEvent = new PassengerPersonalCheckStartEvent(core);
            passengerPersonalCheckStartEvent.setPassenger(this.passenger);
            passengerPersonalCheckStartEvent.setTime(core.getCurrentTime());

            core.planEvent(passengerPersonalCheckStartEvent);
        // AK NEJDE NA OSOBNÚ PREHLIADKU
        } else {
            // NAPLANUJ ZAČIATOK DETEKCIE KOVOV
            this.planDetection();

            //NAPLANUJ PREBRATIE PREPRAVIEK
            this.planTakeOverLuggage();
        }
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Koniec detekcie kovov : " + this.getPassenger().toString();
    }
}
