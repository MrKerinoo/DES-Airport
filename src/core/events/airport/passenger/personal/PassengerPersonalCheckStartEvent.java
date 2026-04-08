package core.events.airport.passenger.personal;

import core.AirportCore;
import core.EventCore;
import core.events.airport.passenger.PassengerEvent;

public class PassengerPersonalCheckStartEvent extends PassengerEvent {

    public PassengerPersonalCheckStartEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();

        core.setPassengerInPersonalInspection(this.passenger.getSelectedLane(), this.passenger);

        PassengerPersonalCheckEndEvent passengerPersonalCheckEndEvent = new PassengerPersonalCheckEndEvent(core);
        passengerPersonalCheckEndEvent.setPassenger(this.passenger);
        passengerPersonalCheckEndEvent.setTime(core.getCurrentTime() + core.getPersonalInspectionGenerator(this.passenger.getSelectedLane()).randDouble());

        core.planEvent(passengerPersonalCheckEndEvent);
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Začiatok osobnej prehliadky : " + this.getPassenger().toString();
    }
}
