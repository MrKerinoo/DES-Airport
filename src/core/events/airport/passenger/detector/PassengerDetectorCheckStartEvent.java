package core.events.airport.passenger.detector;

import core.AirportCore;
import core.EventCore;
import core.events.airport.passenger.PassengerEvent;

public class PassengerDetectorCheckStartEvent extends PassengerEvent {

    public PassengerDetectorCheckStartEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();

        core.setPassengerInMetalDetector(this.passenger.getSelectedLane(), this.passenger);

        PassengerDetectorCheckEndEvent passengerCheckEndEvent = new PassengerDetectorCheckEndEvent(core);
        passengerCheckEndEvent.setPassenger(this.passenger);
        passengerCheckEndEvent.setTime(core.getCurrentTime() + core.getMetalDetectorGenerator(this.passenger.getSelectedLane()).randDouble());

        core.planEvent(passengerCheckEndEvent);
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Začiatok detekcie kovov : " + this.getPassenger().toString();
    }
}
