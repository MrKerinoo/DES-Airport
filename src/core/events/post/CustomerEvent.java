package core.events.post;

import core.Event;
import core.EventCore;
import data.Customer;

public abstract class CustomerEvent extends Event {

    protected Customer customer;

    public CustomerEvent(EventCore eventCore) {
        super(eventCore);
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    protected abstract void execute();
}
