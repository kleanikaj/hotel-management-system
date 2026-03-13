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

public class BookingsTab {

    private final BookingService bookingService;
    private final RoomService roomService;
    private final GuestService guestService;
    private final InvoiceService invoiceService;

    private TableView<Booking> table;
    private ObservableList<Booking> bookingData;

    private ComboBox<Guest> guestBox;
    private ComboBox<Room> roomBox;
    private DatePicker checkInPicker;
    private DatePicker checkOutPicker;
    private Label costPreview;

    public BookingsTab(BookingService bookingService,
                       RoomService roomService,
                       GuestService guestService,
                       InvoiceService invoiceService) {
        this.bookingService = bookingService;
        this.roomService    = roomService;
        this.guestService   = guestService;
        this.invoiceService = invoiceService;
    }

    public Node getContent() {
        table = new TableView<>();
        table.getStyleClass().add("data-table");
        bookingData = FXCollections.observableArrayList(bookingService.getAllBookings());
        table.setItems(bookingData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //coloumns booking id
        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBookingId()));

        //coloumns guest name
        TableColumn<Booking, String> gCol = new TableColumn<>("Guest");
        gCol.setCellValueFactory(d -> {
            Guest g = guestService.findById(d.getValue().getGuestId());
            return new SimpleStringProperty(
                g != null ? g.getFullName() : d.getValue().getGuestId());
        });

        //coloumns room number
        TableColumn<Booking, String> rCol = new TableColumn<>("Room");
        rCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRoomNumber()));

        //coloumns room type
        TableColumn<Booking, String> typeCol = new TableColumn<>("Room Type");
        typeCol.setCellValueFactory(d -> {
            Room r = roomService.findByNumber(d.getValue().getRoomNumber());
            return new SimpleStringProperty(
                r != null ? r.getRoomType().getDisplayName() : "");
        });

        //coloumns checkin date
        TableColumn<Booking, String> ciCol = new TableColumn<>("Check-in");
        ciCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCheckIn().toString()));

        //coloumns checkout date
        TableColumn<Booking, String> coCol = new TableColumn<>("Check-out");
        coCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCheckOut().toString()));

        //coloumns status 
        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus().getDisplayName()));

        //coloumns grand total
        TableColumn<Booking, String> totalCol = new TableColumn<>("Grand Total");
        totalCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format("£%.2f", d.getValue().calculateGrandTotal())));

        table.getColumns().addAll(idCol, gCol, rCol, typeCol, ciCol, coCol, statusCol, totalCol);

        Label formTitle = new Label("Create New Booking");
        formTitle.getStyleClass().add("section-title");

        guestBox = new ComboBox<>();
        guestBox.setPromptText("Select Guest");
        guestBox.setCellFactory(lv -> new ListCell<Guest>() {
            @Override
            protected void updateItem(Guest g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? null : g.getId() + " — " + g.getFullName());
            }
        });
        guestBox.setButtonCell(new ListCell<Guest>() {
            @Override
            protected void updateItem(Guest g, boolean empty) {
                super.updateItem(g, empty);
                setText(empty || g == null ? null : g.getId() + " — " + g.getFullName());
            }
        });
        guestBox.getItems().setAll(guestService.getAllGuests());

        checkInPicker  = new DatePicker();
        checkOutPicker = new DatePicker();
        checkInPicker.setPromptText("Check-in");
        checkOutPicker.setPromptText("Check-out");

        roomBox = new ComboBox<>();
        roomBox.setPromptText("Select Room (pick dates first)");
        roomBox.setCellFactory(lv -> new ListCell<Room>() {
            @Override
            protected void updateItem(Room r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null : r.toString());
            }
        });
        roomBox.setButtonCell(new ListCell<Room>() {
            @Override
            protected void updateItem(Room r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null : r.toString());
            }
        });

        checkInPicker.valueProperty().addListener((obs, o, n) -> updateAvailableRooms());
        checkOutPicker.valueProperty().addListener((obs, o, n) -> updateAvailableRooms());
        roomBox.valueProperty().addListener((obs, o, n) -> updateCostPreview());

        //cost preview label
        costPreview = new Label("Cost preview: —");
        costPreview.getStyleClass().add("form-label");

        //create booking button
        Button bookBtn = new Button("Create Booking");
        bookBtn.getStyleClass().add("btn-primary");
        bookBtn.setOnAction(e -> createBooking());

        //generate invoice button
        Button invoiceBtn = new Button("Generate Invoice");
        invoiceBtn.getStyleClass().add("btn-success");
        invoiceBtn.setOnAction(e -> generateInvoice());

        //layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Guest:"),     0, 0); grid.add(guestBox,       1, 0, 3, 1);
        grid.add(new Label("Check-in:"),  0, 1); grid.add(checkInPicker,  1, 1);
        grid.add(new Label("Check-out:"), 2, 1); grid.add(checkOutPicker, 3, 1);
        grid.add(new Label("Room:"),      0, 2); grid.add(roomBox,        1, 2, 3, 1);
        grid.add(costPreview,             0, 3, 4, 1);

        HBox buttons = new HBox(10, bookBtn, invoiceBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(10, formTitle, grid, buttons);
        form.getStyleClass().add("form-section");
        form.setPadding(new Insets(15));

        //main layout
        VBox content = new VBox(15, table, form);
        content.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);
        return content;
    }

    private void updateAvailableRooms() {
        LocalDate ci = checkInPicker.getValue();
        LocalDate co = checkOutPicker.getValue();
        roomBox.getItems().clear();
        if (ci != null && co != null && co.isAfter(ci)) {
            List<Room> available = bookingService.getAvailableRoomsForDates(ci, co);
            roomBox.getItems().setAll(available);
        }
        updateCostPreview();
    }

    private void updateCostPreview() {
        LocalDate ci = checkInPicker.getValue();
        LocalDate co = checkOutPicker.getValue();
        Room room = roomBox.getValue();
        if (ci != null && co != null && co.isAfter(ci) && room != null) {
            long nights = java.time.temporal.ChronoUnit.DAYS.between(ci, co);
            double subtotal = nights * room.getPricePerNight();
            double vat = subtotal * Booking.VAT_RATE;
            double total = subtotal + vat;
            costPreview.setText(String.format(
                "Cost preview: %d night(s) × £%.2f = £%.2f + VAT £%.2f = £%.2f",
                nights, room.getPricePerNight(), subtotal, vat, total));
        } else {
            costPreview.setText("Cost preview: —");
        }
    }

    private void createBooking() {
        try {
            Guest guest = guestBox.getValue();
            Room room = roomBox.getValue();
            LocalDate ci = checkInPicker.getValue();
            LocalDate co = checkOutPicker.getValue();

            if (guest == null)
                throw new IllegalArgumentException("Please select a guest.");
            if (room == null)
                throw new IllegalArgumentException("Please select a room.");
            if (ci == null || co == null)
                throw new IllegalArgumentException("Please select check-in and check-out dates.");

            Booking booking = bookingService.createBooking(
                guest.getId(), room.getRoomNumber(), ci, co);


            guest.setCheckInDate(ci);
            guest.setCheckOutDate(co);
            guestService.updateGuest(guest);

            refresh();
            DialogHelper.showInfo("Booking Created",
                booking.getBillSummary());
        } catch (Exception ex) {
            DialogHelper.showError("Booking Failed", ex.getMessage());
        }
    }

    private void generateInvoice() {
        try {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                DialogHelper.showError("No Selection",
                    "Please click on a booking row in the table first.");
                return;
            }
            if (selected.getStatus() != BookingStatus.CONFIRMED) {
                DialogHelper.showError("Invalid Status",
                    "Invoices can only be generated for CONFIRMED bookings.\n"
                  + "This booking is: " + selected.getStatus().getDisplayName());
                return;
            }

            Guest guest = guestService.findById(selected.getGuestId());
            String guestName = guest != null ? guest.getFullName() : selected.getGuestId();
            Room room = roomService.findByNumber(selected.getRoomNumber());
            String roomType = room != null ? room.getRoomType().getDisplayName() : "";
            invoiceService.reload();

            Invoice existing = invoiceService.findByBookingId(selected.getBookingId());
            if (existing != null) {
                DialogHelper.showInvoiceDialog(existing.getBillSummary());
                return;
            }

            Invoice invoice = invoiceService.generateInvoice(selected, guestName, roomType);
            DialogHelper.showInvoiceDialog(invoice.getBillSummary());
        } catch (Exception ex) {
            DialogHelper.showError("Invoice Error", ex.getMessage());
        }
    }

    public void refresh() {
        bookingService.reload();
        guestService.reload();
        roomService.reload();
        invoiceService.reload();
        bookingData.setAll(bookingService.getAllBookings());
        guestBox.getItems().setAll(guestService.getAllGuests());
        updateAvailableRooms();
    }
}
