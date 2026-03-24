package data;

public class Customer {
    private int id;
    private double arrivalTime;

    public Customer (int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setArrivalTime(double time) {
        this.arrivalTime = time;
    }

    public double getArrivalTime() {
        return this.arrivalTime;
    }

}
