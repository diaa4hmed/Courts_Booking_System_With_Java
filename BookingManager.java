package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;

public class BookingManager {

    private ArrayList<Booking> bookings;

    public BookingManager() {
        bookings = new ArrayList<>();
    }

    private boolean checkConflict(Booking newBooking) {

        for (Booking booking : bookings) {

            if (booking.getCourt().getId()
                    == newBooking.getCourt().getId()) {

                if (newBooking.getStartDateTime()
                        .isBefore(booking.getEndDateTime())
                        &&
                        newBooking.getEndDateTime()
                                .isAfter(booking.getStartDateTime())) {

                    return true;
                }
            }
        }

        return false;
    }

    public boolean addBooking(Booking booking) {

        if (booking == null) {
            return false;
        }

        if (idExists(booking.getId())) {
            return false;
        }

        if (booking.getCustomerName() == null ||
                booking.getCustomerName().trim().isEmpty()) {
            return false;
        }

        if (booking.getCourt() == null ||
                booking.getStartDateTime() == null ||
                booking.getEndDateTime() == null) {
            return false;
        }

        LocalDate date = booking.getStartDateTime().toLocalDate();

        LocalDateTime openingTime = date.atTime(8, 0);

        LocalDateTime closingTime = date.atTime(23, 0);

        if (booking.getStartDateTime().isBefore(openingTime)) {
            return false;
        }

        if (booking.getStartDateTime().isBefore(LocalDateTime.now())) {
            return false;
        }

        if (!booking.getEndDateTime().toLocalDate().equals(date)) {
            return false;
        }

        if (booking.getEndDateTime().isAfter(closingTime)) {
            return false;
        }

        int duration =
                booking.getCourt().getBookingDurationMinutes();

        if (booking.getStartDateTime()
                .plusMinutes(duration)
                .equals(booking.getEndDateTime())) {

            if (checkConflict(booking)) {
                return false;
            }

            bookings.add(booking);
            return true;
        }

        return false;
    }

    public boolean cancelBooking(int bookingId) {

        Iterator<Booking> it = bookings.iterator();

        while (it.hasNext()) {
            Booking b = it.next();

            if (b.getId() == bookingId) {
                it.remove();
                return true;
            }
        }

        return false;
    }

    public void showTodayBookings() {

        LocalDate today = LocalDate.now();

        for (Booking booking : bookings) {

            if (booking.getStartDateTime()
                    .toLocalDate().equals(today)) {

                System.out.println("Booking ID: " + booking.getId());

                System.out.println("Customer: "
                        + booking.getCustomerName());

                System.out.println("Court: "
                        + booking.getCourt().getName());

                System.out.println("Start: "
                        + booking.getStartDateTime());

                System.out.println("End: "
                        + booking.getEndDateTime());

                System.out.println("--------------------");
            }
        }
    }

    public void showAvailableTimes(Court court, LocalDate date) {

        int duration = court.getBookingDurationMinutes();

        LocalDateTime startTime = date.atTime(8, 0);

        LocalDateTime closingTime = date.atTime(23, 0);

        while (!startTime.plusMinutes(duration).isAfter(closingTime)) {

            LocalDateTime endTime = startTime.plusMinutes(duration);

            Booking testBooking = new Booking(
                    -1,
                    "Test",
                    court,
                    startTime,
                    endTime
            );

            if (!checkConflict(testBooking)) {

                System.out.println(startTime.toLocalTime()
                        + " - "
                        + endTime.toLocalTime());
            }

            startTime = endTime;
        }
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(ArrayList<Booking> list) {
        bookings = list;
    }

    public Booking findById(int id) {
        for (Booking b : bookings) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    public boolean idExists(int id) {
        return findById(id) != null;
    }

    public void sortByStartTime() {
        bookings.sort((a, b) ->
                a.getStartDateTime().compareTo(b.getStartDateTime()));
    }
}