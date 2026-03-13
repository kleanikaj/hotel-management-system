package hotel.ui;

import hotel.model.*;
import hotel.service.*;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


public class DashboardTab {

    private final RoomService roomService;
    private final BookingService bookingService;
    private final GuestService guestService;

    private Label totalRoomsVal;
    private Label occupiedVal;
    private Label availableVal;
    private Label upcomingVal;

    private TableView<Booking> table;
    private ObservableList<Booking> filteredData;

    private ComboBox<String> typeFilter;
    private ComboBox<String> statusFilter;
    private DatePicker fromPicker;
    private DatePicker toPicker;

    public DashboardTab(RoomService roomService,
                        BookingService bookingService,
                        GuestService guestService) {
        this.roomService    = roomService;
        this.bookingService = bookingService;
        this.guestService   = guestService;
    }

    public Node getContent() {
        totalRoomsVal = new Label("0");
        totalRoomsVal.getStyleClass().add("stat-value");
        Label totalRoomsLbl = new Label("Total Rooms");
        totalRoomsLbl.getStyleClass().add("stat-label");
        VBox totalCard = new VBox(5, totalRoomsVal, totalRoomsLbl);
        totalCard.getStyleClass().add("stat-card");
        totalCard.setAlignment(Pos.CENTER);

        occupiedVal = new Label("0");
        occupiedVal.getStyleClass().add("stat-value");
        Label occupiedLbl = new Label("Occupied (booked)");
        occupiedLbl.getStyleClass().add("stat-label");
        VBox occupiedCard = new VBox(5, occupiedVal, occupiedLbl);
        occupiedCard.getStyleClass().add("stat-card");
        occupiedCard.setAlignment(Pos.CENTER);

        availableVal = new Label("0");
        availableVal.getStyleClass().add("stat-value");
        Label availableLbl = new Label("Available Rooms");
        availableLbl.getStyleClass().add("stat-label");
        VBox availableCard = new VBox(5, availableVal, availableLbl);
        availableCard.getStyleClass().add("stat-card");
        availableCard.setAlignment(Pos.CENTER);

        upcomingVal = new Label("0");
        upcomingVal.getStyleClass().add("stat-value");
        Label upcomingLbl = new Label("Upcoming Check-ins (7 d)");
        upcomingLbl.getStyleClass().add("stat-label");
        VBox upcomingCard = new VBox(5, upcomingVal, upcomingLbl);
        upcomingCard.getStyleClass().add("stat-card");
        upcomingCard.setAlignment(Pos.CENTER);

        HBox statsRow = new HBox(20, totalCard, occupiedCard, availableCard, upcomingCard);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.setPadding(new Insets(10));

        Label filterTitle = new Label("Filter Bookings");
        filterTitle.getStyleClass().add("section-title");

        typeFilter = new ComboBox<>();
        typeFilter.setPromptText("Room Type");
        typeFilter.getItems().add("All");
        for (RoomType rt : RoomType.values()) {
            typeFilter.getItems().add(rt.getDisplayName());
        }
        typeFilter.setValue("All");

        statusFilter = new ComboBox<>();
        statusFilter.setPromptText("Status");
        statusFilter.getItems().add("All");
        for (BookingStatus bs : BookingStatus.values()) {
            statusFilter.getItems().add(bs.getDisplayName());
        }
        statusFilter.setValue("All");

        fromPicker = new DatePicker();
        fromPicker.setPromptText("From");
        toPicker = new DatePicker();
        toPicker.setPromptText("To");

        Button applyBtn = new Button("Apply Filters");
        applyBtn.getStyleClass().add("btn-primary");
        applyBtn.setOnAction(e -> applyFilters());

        Button resetBtn = new Button("Reset");
        resetBtn.getStyleClass().add("btn-secondary");
        resetBtn.setOnAction(e -> {
            typeFilter.setValue("All");
            statusFilter.setValue("All");
            fromPicker.setValue(null);
            toPicker.setValue(null);
            applyFilters();
        });

        HBox filterRow = new HBox(10,
            new Label("Type:"), typeFilter,
            new Label("Status:"), statusFilter,
            new Label("From:"), fromPicker,
            new Label("To:"), toPicker,
            applyBtn, resetBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        VBox filterBox = new VBox(8, filterTitle, filterRow);
        filterBox.getStyleClass().add("form-section");
        filterBox.setPadding(new Insets(15));

        table = new TableView<>();
        table.getStyleClass().add("data-table");
        filteredData = FXCollections.observableArrayList();
        table.setItems(filteredData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking");
        idCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBookingId()));

        TableColumn<Booking, String> gCol = new TableColumn<>("Guest");
        gCol.setCellValueFactory(d -> {
            Guest g = guestService.findById(d.getValue().getGuestId());
            return new SimpleStringProperty(
                g != null ? g.getFullName() : d.getValue().getGuestId());
        });

        TableColumn<Booking, String> rCol = new TableColumn<>("Room");
        rCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRoomNumber()));

        TableColumn<Booking, String> rtCol = new TableColumn<>("Type");
        rtCol.setCellValueFactory(d -> {
            Room r = roomService.findByNumber(d.getValue().getRoomNumber());
            return new SimpleStringProperty(
                r != null ? r.getRoomType().getDisplayName() : "");
        });

        TableColumn<Booking, String> ciCol = new TableColumn<>("Check-in");
        ciCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCheckIn().toString()));

        TableColumn<Booking, String> coCol = new TableColumn<>("Check-out");
        coCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCheckOut().toString()));

        TableColumn<Booking, String> sCol = new TableColumn<>("Status");
        sCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus().getDisplayName()));

        TableColumn<Booking, String> tCol = new TableColumn<>("Total");
        tCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format("£%.2f", d.getValue().calculateGrandTotal())));

        table.getColumns().addAll(idCol, gCol, rCol, rtCol, ciCol, coCol, sCol, tCol);


        VBox content = new VBox(15, statsRow, filterBox, table);
        content.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);

        // Initial data load
        refresh();
        return content;
    }


    private void applyFilters() {
        List<Booking> all = bookingService.getAllBookings();

        // Filter by room type
        String typeVal = typeFilter.getValue();
        if (typeVal != null && !"All".equals(typeVal)) {
            all = all.stream().filter(b -> {
                Room r = roomService.findByNumber(b.getRoomNumber());
                return r != null && r.getRoomType().getDisplayName().equals(typeVal);
            }).collect(Collectors.toList());
        }

        // Filter by status
        String statusVal = statusFilter.getValue();
        if (statusVal != null && !"All".equals(statusVal)) {
            all = all.stream()
                .filter(b -> b.getStatus().getDisplayName().equals(statusVal))
                .collect(Collectors.toList());
        }

        // Filter by date range
        LocalDate from = fromPicker.getValue();
        LocalDate to   = toPicker.getValue();
        if (from != null && to != null) {
            LocalDate f = from;
            LocalDate t = to;
            all = all.stream()
                .filter(b -> !b.getCheckIn().isAfter(t) && !b.getCheckOut().isBefore(f))
                .collect(Collectors.toList());
        }

        filteredData.setAll(all);
    }

    public void refresh() {
        roomService.reload();
        bookingService.reload();
        guestService.reload();

        // Stats
        long total = roomService.countTotal();
        long confirmed = bookingService.getConfirmedBookings().size();
        long available = roomService.countAvailable();
        long upcoming  = bookingService.countUpcomingCheckIns();

        totalRoomsVal.setText(String.valueOf(total));
        occupiedVal.setText(String.valueOf(confirmed));
        availableVal.setText(String.valueOf(available));
        upcomingVal.setText(String.valueOf(upcoming));

        applyFilters();
    }
}
