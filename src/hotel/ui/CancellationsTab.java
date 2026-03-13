package hotel.ui;

import hotel.model.*;
import hotel.service.*;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CancellationsTab {

    private final BookingService bookingService;
    private final GuestService guestService;

    private ComboBox<Booking> bookingBox;
    private TextField reasonField;
    private Label refundPreview;
    private TableView<Cancellation> table;
    private ObservableList<Cancellation> cancelData;

    public CancellationsTab(BookingService bookingService,
                            GuestService guestService) {
        this.bookingService = bookingService;
        this.guestService   = guestService;
    }

    public Node getContent() {
        Label formTitle = new Label("Cancel a Booking");
        formTitle.getStyleClass().add("section-title");

        //booking dropdown
        bookingBox = new ComboBox<>();
        bookingBox.setPromptText("Select a confirmed booking");
        bookingBox.setPrefWidth(400);
        bookingBox.setCellFactory(lv -> new ListCell<Booking>() {
            @Override
            protected void updateItem(Booking b, boolean empty) {
                super.updateItem(b, empty);
                if (empty || b == null) {
                    setText(null);
                } else {
                    Guest g = guestService.findById(b.getGuestId());
                    String gName = g != null ? g.getFullName() : b.getGuestId();
                    setText(b.getBookingId() + " | " + gName
                          + " | Room " + b.getRoomNumber()
                          + " | " + b.getCheckIn() + " → " + b.getCheckOut());
                }
            }
        });
        bookingBox.setButtonCell(new ListCell<Booking>() {
            @Override
            protected void updateItem(Booking b, boolean empty) {
                super.updateItem(b, empty);
                if (empty || b == null) {
                    setText(null);
                } else {
                    setText(b.getBookingId() + " | Room " + b.getRoomNumber());
                }
            }
        });
        populateBookingBox();

        bookingBox.valueProperty().addListener((obs, o, n) -> updateRefundPreview());

        //reason for cancellation
        reasonField = new TextField();
        reasonField.setPromptText("Reason for cancellation");
        reasonField.setPrefWidth(300);

        //refund preview
        refundPreview = new Label("Refund preview: —");
        refundPreview.getStyleClass().add("form-label");

        Label policyLabel = new Label("Policy: "
            + bookingService.getRefundPolicy().getPolicyDescription());
        policyLabel.setWrapText(true);
        policyLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        Button cancelBtn = new Button("Cancel Booking");
        cancelBtn.getStyleClass().add("btn-danger");
        cancelBtn.setOnAction(e -> doCancellation());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Booking:"), 0, 0); grid.add(bookingBox,  1, 0);
        grid.add(new Label("Reason:"),  0, 1); grid.add(reasonField, 1, 1);
        grid.add(refundPreview,         0, 2, 2, 1);
        grid.add(policyLabel,           0, 3, 2, 1);

        VBox form = new VBox(10, formTitle, grid, cancelBtn);
        form.getStyleClass().add("form-section");
        form.setPadding(new Insets(15));

        Label histTitle = new Label("Cancellation History");
        histTitle.getStyleClass().add("section-title");

        table = new TableView<>();
        table.getStyleClass().add("data-table");
        cancelData = FXCollections.observableArrayList(
            bookingService.getAllCancellations());
        table.setItems(cancelData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Cancellation, String> cidCol = new TableColumn<>("Cancel ID");
        cidCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCancellationId()));

        TableColumn<Cancellation, String> bidCol = new TableColumn<>("Booking");
        bidCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBookingId()));

        TableColumn<Cancellation, String> dateCol = new TableColumn<>("Cancelled At");
        dateCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getCancelledAt().toLocalDate().toString()
              + " " + d.getValue().getCancelledAt().toLocalTime()
                        .truncatedTo(java.time.temporal.ChronoUnit.MINUTES)));

        TableColumn<Cancellation, String> pctCol = new TableColumn<>("Refund %");
        pctCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format("%.0f%%", d.getValue().getRefundPercentage())));

        TableColumn<Cancellation, String> amtCol = new TableColumn<>("Refund £");
        amtCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format("£%.2f", d.getValue().getRefundAmount())));

        TableColumn<Cancellation, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getReason()));

        table.getColumns().addAll(cidCol, bidCol, dateCol, pctCol, amtCol, reasonCol);

        VBox content = new VBox(15, form, histTitle, table);
        content.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);
        return content;
    }


    private void populateBookingBox() {
        List<Booking> confirmed = bookingService.getConfirmedBookings();
        bookingBox.getItems().setAll(confirmed);
    }

    private void updateRefundPreview() {
        Booking b = bookingBox.getValue();
        if (b == null) {
            refundPreview.setText("Refund preview: —");
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        double pct = bookingService.getRefundPolicy()
                .calculateRefundPercentage(b.getCheckIn(), now);
        double amount = b.calculateGrandTotal() * pct;
        long hours = ChronoUnit.HOURS.between(now, b.getCheckIn().atStartOfDay());

        refundPreview.setText(String.format(
            "Refund preview: %.0f%% of £%.2f = £%.2f  (%d hours until check-in)",
            pct * 100, b.calculateGrandTotal(), amount, Math.max(hours, 0)));
    }

    private void doCancellation() {
        try {
            Booking selected = bookingBox.getValue();
            if (selected == null) {
                DialogHelper.showError("No Selection",
                    "Please select a confirmed booking from the dropdown.");
                return;
            }
            String reason = reasonField.getText().trim();
            if (reason.isEmpty()) reason = "No reason given";

            String bookingId = selected.getBookingId();

            if (!DialogHelper.showConfirmation("Confirm Cancellation",
                    "Cancel booking " + bookingId + "?\n"
                  + refundPreview.getText())) {
                return;
            }

            Cancellation c = bookingService.cancelBooking(bookingId, reason);

            bookingService.reload();
            cancelData.setAll(bookingService.getAllCancellations());
            populateBookingBox();
            reasonField.clear();
            refundPreview.setText("Refund preview: —");

            DialogHelper.showInfo("Booking Cancelled",
                String.format("Booking %s cancelled.\nRefund: %.0f%% → £%.2f",
                    c.getBookingId(), c.getRefundPercentage(), c.getRefundAmount()));
        } catch (Exception ex) {
            DialogHelper.showError("Cancellation Failed", ex.getMessage());
        }
    }

    public void refresh() {
        bookingService.reload();
        cancelData.setAll(bookingService.getAllCancellations());
        populateBookingBox();
        refundPreview.setText("Refund preview: —");
        reasonField.clear();
    }
}
