package model;

public class FootballCourt extends Court {

    public FootballCourt(int id, String name, double pricePerHour) {
        super(id, name, pricePerHour);
    }

    @Override
    public double calculatePrice(int hours) {
        return getPricePerHour() * hours;
    }
    @Override
    public int getBookingDurationMinutes() {
        return 120;
    }

}