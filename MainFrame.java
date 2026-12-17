package model;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class MainFrame extends Application {

    private final BookingManager manager = new BookingManager();
    private final ArrayList<Court> courts = FileStorage.getCourts();
    private final ObservableList<Booking> tableData = FXCollections.observableArrayList();

    private final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DateTimeFormatter tFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private TableView<Booking> table;
    private Label statusLabel;

    private TextField idField;
    private TextField nameField;
    private ComboBox<String> courtBox;
    private DatePicker datePicker;
    private ComboBox<LocalTime> startTimeBox;
    private Label endTimeLabel;
    private Label priceLabel;

    private TextField searchIdField;

    private ComboBox<String> availCourtBox;
    private DatePicker availDatePicker;
    private ListView<String> availListView;

    @Override
    public void start(Stage stage) {
        manager.setBookings(FileStorage.load());

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f2f2f2; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-font-size: 12px;");

        root.setTop(createTopBar());
        root.setLeft(createLeftPanel());
        root.setCenter(createCenterPanel());

        statusLabel = new Label("Loaded " + manager.getBookings().size() + " booking(s) from bookings.txt.");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setPadding(new Insets(6, 12, 6, 12));
        statusLabel.setStyle("-fx-background-color: #e6e6e6; -fx-border-color: #cccccc; -fx-border-width: 1 0 0 0; -fx-text-fill: #222222;");
        root.setBottom(statusLabel);

        refreshTable(manager.getBookings());
        updateBookingPreview();

        Scene scene = new Scene(root, 1020, 620);
        stage.setTitle("Sports Court Booking System");
        stage.setScene(scene);
        stage.setMinWidth(880);
        stage.setMinHeight(540);
        stage.show();
    }

    private HBox createTopBar() {
        Label title = new Label("Sports Court Booking System");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111111;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button loadBtn = createSimpleButton("Load File");
        Button saveBtn = createSimpleButton("Save File");

        loadBtn.setOnAction(e -> {
            manager.setBookings(FileStorage.load());
            refreshTable(manager.getBookings());
            setStatus("Loaded " + manager.getBookings().size() + " booking(s) from bookings.txt.");
        });

        saveBtn.setOnAction(e -> {
            FileStorage.save(manager.getBookings());
            setStatus("Saved " + manager.getBookings().size() + " booking(s) to bookings.txt.");
        });

        HBox bar = new HBox(10, title, spacer, loadBtn, saveBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 14, 10, 14));
        bar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-width: 0 0 1 0;");
        return bar;
    }

    private VBox createLeftPanel() {
        Label addTitle = createSectionLabel("Add New Booking");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        idField = new TextField();
        idField.setPromptText("e.g. 1");
        styleInput(idField);

        nameField = new TextField();
        nameField.setPromptText("Customer name");
        styleInput(nameField);

        courtBox = new ComboBox<>(FXCollections.observableArrayList(getCourtLabels()));
        courtBox.getSelectionModel().selectFirst();
        courtBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(courtBox);

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        styleInput(datePicker);

        startTimeBox = new ComboBox<>();
        for (int hour = 8; hour <= 22; hour++) {
            startTimeBox.getItems().add(LocalTime.of(hour, 0));
            startTimeBox.getItems().add(LocalTime.of(hour, 30));
        }
        startTimeBox.getSelectionModel().select(LocalTime.of(10, 0));
        startTimeBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(startTimeBox);

        endTimeLabel = new Label("-");
        endTimeLabel.setStyle("-fx-text-fill: #222222;");

        priceLabel = new Label("-");
        priceLabel.setStyle("-fx-text-fill: #222222;");

        form.add(new Label("Booking ID:"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Customer:"), 0, 1);
        form.add(nameField, 1, 1);
        form.add(new Label("Court:"), 0, 2);
        form.add(courtBox, 1, 2);
        form.add(new Label("Date:"), 0, 3);
        form.add(datePicker, 1, 3);
        form.add(new Label("Start Time:"), 0, 4);
        form.add(startTimeBox, 1, 4);
        form.add(new Label("End Time:"), 0, 5);
        form.add(endTimeLabel, 1, 5);
        form.add(new Label("Price:"), 0, 6);
        form.add(priceLabel, 1, 6);

        ColumnConstraints col0 = new ColumnConstraints(85);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(col0, col1);

        courtBox.setOnAction(e -> updateBookingPreview());
        datePicker.setOnAction(e -> updateBookingPreview());
        startTimeBox.setOnAction(e -> updateBookingPreview());

        Button addBtn = createPrimaryButton("Add Booking");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddBooking());

        VBox addBox = new VBox(10, addTitle, form, addBtn);
        addBox.setPadding(new Insets(12));
        addBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-width: 1;");

        Label availTitle = createSectionLabel("Check Available Times");

        availCourtBox = new ComboBox<>(FXCollections.observableArrayList(getCourtLabels()));
        availCourtBox.getSelectionModel().selectFirst();
        availCourtBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(availCourtBox);

        availDatePicker = new DatePicker(LocalDate.now());
        availDatePicker.setMaxWidth(Double.MAX_VALUE);
        styleInput(availDatePicker);

        Button checkAvailBtn = createSimpleButton("Show Available Times");
        checkAvailBtn.setMaxWidth(Double.MAX_VALUE);
        checkAvailBtn.setOnAction(e -> handleShowAvailableTimes());

        availListView = new ListView<>();
        availListView.setPrefHeight(130);
        availListView.setStyle("-fx-border-color: #cccccc; -fx-background-color: #ffffff;");

        VBox availBox = new VBox(8, availTitle, availCourtBox, availDatePicker, checkAvailBtn, availListView);
        availBox.setPadding(new Insets(12));
        availBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-width: 1;");
        VBox.setVgrow(availListView, Priority.ALWAYS);

        VBox left = new VBox(12, addBox, availBox);
        left.setPadding(new Insets(12, 0, 12, 12));
        left.setPrefWidth(310);
        VBox.setVgrow(availBox, Priority.ALWAYS);
        return left;
    }

    private VBox createCenterPanel() {
        Label tableTitle = createSectionLabel("Bookings");

        searchIdField = new TextField();
        searchIdField.setPromptText("Booking ID");
        searchIdField.setPrefWidth(100);
        styleInput(searchIdField);

        Button findBtn = createSimpleButton("Find by ID");
        findBtn.setOnAction(e -> handleFindById());

        Button cancelBtn = createSimpleButton("Cancel Selected / ID");
        cancelBtn.setOnAction(e -> handleCancelBooking());

        Button sortBtn = createSimpleButton("Sort by Start Time");
        sortBtn.setOnAction(e -> {
            manager.sortByStartTime();
            refreshTable(manager.getBookings());
            setStatus("Bookings sorted by start time.");
        });

        Button todayBtn = createSimpleButton("Today's Bookings");
        todayBtn.setOnAction(e -> handleShowToday());

        Button showAllBtn = createSimpleButton("Show All");
        showAllBtn.setOnAction(e -> {
            refreshTable(manager.getBookings());
            setStatus("Showing all " + manager.getBookings().size() + " booking(s).");
        });

        HBox actionBar = new HBox(6, searchIdField, findBtn, cancelBtn, sortBtn, todayBtn, showAllBtn);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>(tableData);
        table.setStyle("-fx-border-color: #cccccc; -fx-background-color: #ffffff;");

        TableColumn<Booking, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        idCol.setPrefWidth(60);

        TableColumn<Booking, String> nameCol = new TableColumn<>("Customer");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCustomerName()));
        nameCol.setPrefWidth(150);

        TableColumn<Booking, String> courtCol = new TableColumn<>("Court");
        courtCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCourt().getName()));
        courtCol.setPrefWidth(140);

        TableColumn<Booking, String> startCol = new TableColumn<>("Start");
        startCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStartDateTime().format(dtFormatter)));
        startCol.setPrefWidth(135);

        TableColumn<Booking, String> endCol = new TableColumn<>("End");
        endCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEndDateTime().format(dtFormatter)));
        endCol.setPrefWidth(135);

        TableColumn<Booking, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> {
            Court c = data.getValue().getCourt();
            return new SimpleStringProperty(String.format("%.2f", calculateBookingPrice(c)));
        });
        priceCol.setPrefWidth(80);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(courtCol);
        table.getColumns().add(startCol);
        table.getColumns().add(endCol);
        table.getColumns().add(priceCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox centerBox = new VBox(10, tableTitle, actionBar, table);
        centerBox.setPadding(new Insets(12));
        centerBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-width: 1;");

        VBox wrapper = new VBox(centerBox);
        wrapper.setPadding(new Insets(12));
        VBox.setVgrow(centerBox, Priority.ALWAYS);
        return wrapper;
    }

    private ArrayList<String> getCourtLabels() {
        ArrayList<String> labels = new ArrayList<>();
        for (Court c : courts) {
            labels.add(c.getId() + " - " + c.getName() + " (" + c.getBookingDurationMinutes() + " min)");
        }
        return labels;
    }

    private Court getSelectedCourt(ComboBox<String> box) {
        int idx = box.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && idx < courts.size()) {
            return courts.get(idx);
        }
        return null;
    }

    private void handleAddBooking() {
        int id;
        try {
            id = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException ex) {
            setStatus("Error: Booking ID must be a valid integer.");
            return;
        }

        String customer = nameField.getText().trim();
        Court court = getSelectedCourt(courtBox);
        LocalDate date = datePicker.getValue();
        LocalTime startTime = startTimeBox.getValue();

        if (court == null || date == null || startTime == null) {
            setStatus("Error: Please select court, date, and start time.");
            return;
        }

        LocalDateTime start = LocalDateTime.of(date, startTime);
        if (start.isBefore(LocalDateTime.now())) {
            setStatus("Cannot book a time in the past.");
            return;
        }

        LocalDateTime end = start.plusMinutes(court.getBookingDurationMinutes());

        Booking booking = new Booking(id, customer, court, start, end);
        boolean added = manager.addBooking(booking);

        if (added) {
            refreshTable(manager.getBookings());
            idField.clear();
            nameField.clear();
            setStatus("Booking #" + id + " added.");
        } else {
            setStatus("Failed to add booking: check duplicate ID, empty name, hours (08:00-23:00), or court conflict.");
        }
    }

    private void handleFindById() {
        int id;
        try {
            id = Integer.parseInt(searchIdField.getText().trim());
        } catch (NumberFormatException ex) {
            setStatus("Error: Enter a valid integer ID to search.");
            return;
        }

        Booking found = manager.findById(id);
        if (found != null) {
            ArrayList<Booking> result = new ArrayList<>();
            result.add(found);
            refreshTable(result);
            table.getSelectionModel().select(found);
            setStatus("Found booking #" + id + " (" + found.getCustomerName() + ").");
        } else {
            refreshTable(new ArrayList<>());
            setStatus("No booking found with ID " + id + ".");
        }
    }

    private void handleCancelBooking() {
        Integer idToCancel = null;
        String text = searchIdField.getText().trim();

        if (!text.isEmpty()) {
            try {
                idToCancel = Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                setStatus("Error: Enter a valid integer ID to cancel.");
                return;
            }
        } else {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                idToCancel = selected.getId();
            }
        }

        if (idToCancel == null) {
            setStatus("Select a booking in the table or enter a Booking ID to cancel.");
            return;
        }

        boolean removed = manager.cancelBooking(idToCancel);
        if (removed) {
            refreshTable(manager.getBookings());
            searchIdField.clear();
            setStatus("Booking #" + idToCancel + " canceled.");
        } else {
            setStatus("Could not cancel: Booking #" + idToCancel + " not found.");
        }
    }

    private void handleShowToday() {
        LocalDate today = LocalDate.now();
        ArrayList<Booking> todayList = new ArrayList<>();
        for (Booking b : manager.getBookings()) {
            if (b.getStartDateTime().toLocalDate().equals(today)) {
                todayList.add(b);
            }
        }
        refreshTable(todayList);
        setStatus("Showing " + todayList.size() + " booking(s) for today (" + today + ").");
    }

    private void handleShowAvailableTimes() {
        Court court = getSelectedCourt(availCourtBox);
        LocalDate date = availDatePicker.getValue();
        availListView.getItems().clear();

        if (court == null || date == null) {
            setStatus("Select a court and date to check available times.");
            return;
        }

        int duration = court.getBookingDurationMinutes();
        LocalDateTime startTime = date.atTime(8, 0);
        LocalDateTime closingTime = date.atTime(23, 0);

        while (!startTime.plusMinutes(duration).isAfter(closingTime)) {
            LocalDateTime endTime = startTime.plusMinutes(duration);
            if (!hasConflict(court, startTime, endTime)) {
                availListView.getItems().add(startTime.toLocalTime().format(tFormatter) + " - " + endTime.toLocalTime().format(tFormatter));
            }
            startTime = endTime;
        }

        setStatus("Found " + availListView.getItems().size() + " available slot(s) for " + court.getName() + " on " + date + ".");
    }

    private boolean hasConflict(Court court, LocalDateTime start, LocalDateTime end) {
        for (Booking b : manager.getBookings()) {
            if (b.getCourt().getId() == court.getId()) {
                if (start.isBefore(b.getEndDateTime()) && end.isAfter(b.getStartDateTime())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void updateBookingPreview() {
        Court court = getSelectedCourt(courtBox);
        LocalDate date = datePicker.getValue();
        LocalTime startTime = startTimeBox.getValue();

        if (court == null || date == null || startTime == null) {
            endTimeLabel.setText("-");
            priceLabel.setText("-");
            return;
        }

        LocalDateTime start = LocalDateTime.of(date, startTime);
        LocalDateTime end = start.plusMinutes(court.getBookingDurationMinutes());
        endTimeLabel.setText(end.format(dtFormatter) + " (" + court.getBookingDurationMinutes() + " min)");
        priceLabel.setText(String.format("%.2f", calculateBookingPrice(court)));
    }

    private double calculateBookingPrice(Court court) {
        int hours = (int) Math.ceil(court.getBookingDurationMinutes() / 60.0);
        return court.calculatePrice(hours);
    }

    private void refreshTable(ArrayList<Booking> list) {
        tableData.setAll(list);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #222222;");
        return label;
    }

    private Button createSimpleButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #e6e6e6; -fx-text-fill: #111111; -fx-border-color: #b3b3b3; -fx-border-width: 1; -fx-padding: 5 10 5 10; -fx-background-radius: 0; -fx-border-radius: 0;");
        return btn;
    }

    private Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #333333; -fx-text-fill: #ffffff; -fx-border-color: #111111; -fx-border-width: 1; -fx-padding: 6 12 6 12; -fx-background-radius: 0; -fx-border-radius: 0;");
        return btn;
    }

    private void styleInput(Control control) {
        control.setStyle("-fx-background-color: #ffffff; -fx-border-color: #b3b3b3; -fx-border-width: 1; -fx-background-radius: 0; -fx-border-radius: 0;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}