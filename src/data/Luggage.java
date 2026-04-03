package data;

public class Luggage {
    private int id;
    private Passenger passenger;

    public Luggage (int id, Passenger passenger) {
        this.id = id;
        this.passenger = passenger;
    }

    public int getId() {
        return this.id;
    }

    public Passenger getPassenger() {
        return this.passenger;
    }

    public String toString() {
        return "#" + this.id + " Batožina | Cestujúci: " + this.getPassenger().getId();
    }
}
