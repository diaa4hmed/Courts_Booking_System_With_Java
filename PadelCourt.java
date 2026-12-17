package model;

public class PadelCourt extends Court {

    public PadelCourt(int id, String name, double pricePerHour) {
        super(id, name, pricePerHour);
    }

    @Override
    public double calculatePrice(int hours) {

        double total = getPricePerHour() * hours;

        return total * 0.90;
    }

    @Override
    public int getBookingDurationMinutes() {
        return 90;
    }

}