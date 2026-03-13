package hotel.ui;

import hotel.model.Guest;
import hotel.service.GuestService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;

public class GuestsTab {

    private final GuestService guestService;
    private TableView<Guest> table;
    private ObservableList<Guest> guestData;

    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;
    private DatePicker checkInPicker;
    private DatePicker checkOutPicker;

    public GuestsTab(GuestService guestService) {
        this.guestService = guestService;
    }

    public Node getContent() {
        // Table
        table = new TableView<>();
        table.getStyleClass().add("data-table");
        guestData = FXCollections.observableArrayList(guestService.getAllGuests());
        table.setItems(guestData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Guest, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getId()));
        idCol.setPrefWidth(70);

        TableColumn<Guest, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getFullName()));
        nameCol.setPrefWidth(160);

        TableColumn<Guest, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPhone()));
        phoneCol.setPrefWidth(140);

        TableColumn<Guest, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getEmail()));
        emailCol.setPrefWidth(180);

        TableColumn<Guest, String> ciCol = new TableColumn<>("Check-in");
        ciCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getCheckInDate() != null
                    ? d.getValue().getCheckInDate().toString() : ""));
        ciCol.setPrefWidth(110);

        TableColumn<Guest, String> coCol = new TableColumn<>("Check-out");
        coCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getCheckOutDate() != null
                    ? d.getValue().getCheckOutDate().toString() : ""));
        coCol.setPrefWidth(110);

        table.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, ciCol, coCol);

        // Form 
        Label formTitle = new Label("Register / Edit Guest");
        formTitle.getStyleClass().add("section-title");

        nameField  = new TextField(); nameField.setPromptText("Full Name");
        phoneField = new TextField(); phoneField.setPromptText("+44-7700-123456");
        emailField = new TextField(); emailField.setPromptText("guest@email.com");
        checkInPicker  = new DatePicker();
        checkOutPicker = new DatePicker();
        checkInPicker.setPromptText("Check-in");
        checkOutPicker.setPromptText("Check-out");

        Button registerBtn = new Button("Register Guest");
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setOnAction(e -> registerGuest());

        Button editBtn = new Button("Save Edit");
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setOnAction(e -> editGuest());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> deleteGuest());

        Button loadBtn = new Button("Load Selected");
        loadBtn.getStyleClass().add("btn-secondary");
        loadBtn.setOnAction(e -> loadSelected());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Name:"),      0, 0); grid.add(nameField,      1, 0);
        grid.add(new Label("Phone:"),     0, 1); grid.add(phoneField,     1, 1);
        grid.add(new Label("Email:"),     0, 2); grid.add(emailField,     1, 2);
        grid.add(new Label("Check-in:"),  2, 0); grid.add(checkInPicker,  3, 0);
        grid.add(new Label("Check-out:"), 2, 1); grid.add(checkOutPicker, 3, 1);

        HBox buttons = new HBox(10, registerBtn, loadBtn, editBtn, deleteBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(10, formTitle, grid, buttons);
        form.getStyleClass().add("form-section");
        form.setPadding(new Insets(15));

        //Layout 
        VBox content = new VBox(15, table, form);
        content.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);
        return content;
    }

    //Actions

    private void registerGuest() {
        try {
            String name  = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            LocalDate ci = checkInPicker.getValue();
            LocalDate co = checkOutPicker.getValue();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException("Name, phone, and email are required.");
            }
            if (ci == null || co == null) {
                throw new IllegalArgumentException("Check-in and check-out dates are required.");
            }

            String id = guestService.generateId();
            Guest guest = new Guest(id, name, phone, email, ci, co);
            guestService.addGuest(guest);
            refresh();
            clearForm();
            DialogHelper.showInfo("Success",
                "Guest registered: " + id + " — " + name);
        } catch (Exception ex) {
            DialogHelper.showError("Registration Failed", ex.getMessage());
        }
    }

    private void loadSelected() {
        Guest g = table.getSelectionModel().getSelectedItem();
        if (g == null) {
            DialogHelper.showError("No Selection", "Select a guest from the table.");
            return;
        }
        nameField.setText(g.getFullName());
        phoneField.setText(g.getPhone());
        emailField.setText(g.getEmail());
        checkInPicker.setValue(g.getCheckInDate());
        checkOutPicker.setValue(g.getCheckOutDate());
    }

    private void editGuest() {
        try {
            Guest selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                throw new IllegalArgumentException("Select a guest first, then click 'Load Selected'.");
            }
            Guest updated = new Guest(
                selected.getId(),
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                checkInPicker.getValue(),
                checkOutPicker.getValue());
            guestService.updateGuest(updated);
            refresh();
            clearForm();
            DialogHelper.showInfo("Success", "Guest " + updated.getId() + " updated.");
        } catch (Exception ex) {
            DialogHelper.showError("Edit Failed", ex.getMessage());
        }
    }

    private void deleteGuest() {
        Guest g = table.getSelectionModel().getSelectedItem();
        if (g == null) {
            DialogHelper.showError("No Selection", "Please click on a guest row in the table first.");
            return;
        }
        String name = g.getFullName();
        String id   = g.getId();
        if (DialogHelper.showConfirmation("Confirm Delete",
                "Delete guest " + name + " (" + id + ")?\nThis cannot be undone.")) {
            try {
                guestService.deleteGuest(id);
                refresh();
                clearForm();
                DialogHelper.showInfo("Deleted", "Guest " + name + " has been removed.");
            } catch (Exception ex) {
                DialogHelper.showError("Delete Failed", ex.getMessage());
            }
        }
    }

    private void clearForm() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        checkInPicker.setValue(null);
        checkOutPicker.setValue(null);
    }

    public void refresh() {
        guestService.reload();
        guestData.setAll(guestService.getAllGuests());
    }
}
