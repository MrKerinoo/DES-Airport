package core.event;

import core.Event;
import core.EventCore;
import core.PostCore;
import data.Customer;

public class CustomerArrivalEvent extends CustomerEvent {

    public CustomerArrivalEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        PostCore core = (PostCore) this.eventCore;

        if (core.getIsAvailable()) {
            core.setAvailable(false);

            CustomerServiceStartEvent startEvent = new CustomerServiceStartEvent(core);
            startEvent.setTime(core.getCurrentTime());
            startEvent.setCustomer(this.customer);
            core.addMeanCustomerWaitingTimeInQue(0);

            core.planEvent(startEvent);
        } else {
            core.addCustomerIntoQue(this.customer);
            core.addMeanCustomerCountInQue(core.getCustomerQueSize());
        }

        CustomerArrivalEvent nextArrival = new CustomerArrivalEvent(core);
        nextArrival.setTime(core.getCurrentTime() + core.getNextArrivalTime());
        nextArrival.setCustomer(new Customer(this.customer.getId() + 1));

        core.planEvent(nextArrival);
    }

    public String toString() {
        return this.eventCore.getCurrentTime() + " - Príchod Zákazníka #" + this.customer.getId();
    }
}
