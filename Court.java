package model;

public abstract class Court {

    private int id;
    private String name;
    private double pricePerHour;

    public Court(int id, String name, double pricePerHour) {
        this.id = id;
        this.name = name;
        this.pricePerHour = pricePerHour;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public abstract double calculatePrice(int hours);


    public abstract int getBookingDurationMinutes();
}