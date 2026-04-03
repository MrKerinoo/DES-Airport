package core.events.airport.passenger;

import core.AirportCore;
import core.EventCore;
import data.Passenger;

import java.util.List;

// Príchod zákazníka
public class PassengerArrivalEvent extends PassengerEvent {

    public PassengerArrivalEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();

        this.passenger.setArrivalTime(core.getCurrentTime());

        //URČENIE LINKY
        int firstLoadingQueueSize = core.getLoadingQueue(0).size();
        int secondLoadingQueueSize = core.getLoadingQueue(1).size();
        if (firstLoadingQueueSize < secondLoadingQueueSize) {
            this.passenger.setSelectedLane(0);
        } else if (firstLoadingQueueSize > secondLoadingQueueSize) {
            this.passenger.setSelectedLane(1);
        } else {
            this.passenger.setSelectedLane(core.getQueueGenerator().randInt());
        }

        int selectedLane = this.passenger.getSelectedLane();
        List<Passenger> loadingQueue = core.getLoadingQueue(selectedLane);
        loadingQueue.add(this.passenger);
        core.getMeanPassengerCountInLoadingQue().add(
                core.getLoadingQueue(0).size() + core.getLoadingQueue(1).size()
        );

        int luggageCount = this.passenger.getLuggageCount();
        int infeedCapacity = core.getInfeedCapacity();

        // AK JE NA RADE
        if (loadingQueue.size() == 1) {
            // AK MÁ BATOŽINU
            if (luggageCount > 0) {
                // AK JE MIESTO NA VSTUPNOM PÁSE
                if (core.getInfeedTrayList(selectedLane).size() < infeedCapacity) {
                    PassengerHandoverEvent passengerHandoverEvent = new PassengerHandoverEvent(core);
                    passengerHandoverEvent.setTime(core.getCurrentTime());
                    passengerHandoverEvent.setPassenger(this.passenger);

                    core.planEvent(passengerHandoverEvent);
                }
            // AK NEMÁ BATOŽINU
            } else {
                PassengerHandoverEvent passengerHandoverEvent = new PassengerHandoverEvent(core);
                passengerHandoverEvent.setTime(core.getCurrentTime());
                passengerHandoverEvent.setPassenger(this.passenger);

                core.planEvent(passengerHandoverEvent);
            }
        }

        // PLÁNOVANIE PRÍCHODU
        PassengerArrivalEvent arrivalEvent = new PassengerArrivalEvent(core);
        arrivalEvent.setTime(core.getCurrentTime() + core.getArrivalGenerator().randDouble());
        arrivalEvent.setPassenger(core.getPassengerGenerator().generatePassenger(this.passenger.getId() + 1));

        core.planEvent(arrivalEvent);
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Príchod : " + this.getPassenger().toString();
    }
}
