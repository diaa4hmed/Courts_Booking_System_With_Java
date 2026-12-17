package model;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class FileStorage {

    public static ArrayList<Court> getCourts() {
        ArrayList<Court> courts = new ArrayList<>();
        courts.add(new FootballCourt(1, "Football Court", 300));
        courts.add(new PadelCourt(2, "Padel Court", 200));
        courts.add(new TennisCourt(3, "Tennis Court", 150, 20));
        return courts;
    }

    public static void save(ArrayList<Booking> bookings) {
        try (PrintWriter out = new PrintWriter(new FileWriter("bookings.txt"))) {
            for (Booking b : bookings) {
                out.println(b.getId() + ";"
                        + b.getCustomerName() + ";"
                        + b.getCourt().getId() + ";"
                        + b.getStartDateTime() + ";"
                        + b.getEndDateTime());
            }
        } catch (IOException e) {
            System.out.println("Error saving file");
        }
    }

    public static ArrayList<Booking> load() {
        ArrayList<Booking> list = new ArrayList<>();
        ArrayList<Court> courts = getCourts();
        File file = new File("bookings.txt");

        if (!file.exists()) {
            return list;
        }

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] p = line.split(";");
                int id = Integer.parseInt(p[0]);
                String name = p[1];
                int courtId = Integer.parseInt(p[2]);
                LocalDateTime start = LocalDateTime.parse(p[3]);
                LocalDateTime end = LocalDateTime.parse(p[4]);

                for (Court c : courts) {
                    if (c.getId() == courtId) {
                        list.add(new Booking(id, name, c, start, end));
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading file");
        }
        return list;
    }
}