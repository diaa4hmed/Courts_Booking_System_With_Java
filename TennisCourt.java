package model;

public class TennisCourt extends Court {

    private double racketPrice;

    public TennisCourt(int id, String name,
                       double pricePerHour,
                       double racketPrice) {

        super(id, name, pricePerHour);

        this.racketPrice = racketPrice;
    }

    @Override
    public double calculatePrice(int hours) {

        double courtPrice = getPricePerHour() * hours;

        double racketTotal = racketPrice * hours;

        return courtPrice + racketTotal;
    }

    @Override
    public int getBookingDurationMinutes() {
        return 60;
    }

}