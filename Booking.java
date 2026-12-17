package model;

import java.time.LocalDateTime;

public class Booking {

    private int id;
    private String customerName;
    private Court court;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    public Booking(int id, String customerName,
                   Court court,
                   LocalDateTime startDateTime,
                   LocalDateTime endDateTime) {

        this.id = id;
        this.customerName = customerName;
        this.court = court;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Court getCourt() {
        return court;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }
}