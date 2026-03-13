package hotel.ui;

import hotel.model.*;
import hotel.service.RoomService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class RoomsTab {

    private final RoomService roomService;
    private TableView<Room> table;
    private ObservableList<Room> roomData;

    public RoomsTab(RoomService roomService) {
        this.roomService = roomService;
    }

    public Node getContent() {
        //table
        table = new TableView<>();
        table.getStyleClass().add("data-table");
        roomData = FXCollections.observableArrayList(roomService.getAllRooms());
        table.setItems(roomData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //coloumns Room number
        TableColumn<Room, String> numCol = new TableColumn<>("Room No.");
        numCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRoomNumber()));
        numCol.setPrefWidth(90);

        //coloumns Room type
        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRoomType().getDisplayName()));
        typeCol.setPrefWidth(100);

        //coloumns price per night
        TableColumn<Room, String> priceCol = new TableColumn<>("Price / Night");
        priceCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format("£%.2f", d.getValue().getPricePerNight())));
        priceCol.setPrefWidth(110);

        //coloumns in service
        TableColumn<Room, String> availCol = new TableColumn<>("In Service");
        availCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().isAvailable() ? "Yes" : "No"));
        availCol.setPrefWidth(90);

        //coloumns description
        TableColumn<Room, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRoomDescription()));
        descCol.setPrefWidth(320);

        table.getColumns().addAll(numCol, typeCol, priceCol, availCol, descCol);

        //form
        Label formTitle = new Label("Add New Room");
        formTitle.getStyleClass().add("section-title");

        TextField roomNumField = new TextField();
        roomNumField.setPromptText("e.g. 104");
        roomNumField.setPrefWidth(100);

        //room type button
        ComboBox<RoomType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(RoomType.values());
        typeBox.setPromptText("Room Type");

        //add room button
        Button addBtn = new Button("Add Room");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                String num = roomNumField.getText().trim();
                RoomType type = typeBox.getValue();
                if (num.isEmpty())
                    throw new IllegalArgumentException("Room number is required.");
                if (type == null)
                    throw new IllegalArgumentException("Please select a room type.");

                Room room;
                switch (type) {
                    case DELUXE: room = new DeluxeRoom(num); break;
                    case SUITE:  room = new SuiteRoom(num);  break;
                    default:     room = new StandardRoom(num); break;
                }
                roomService.addRoom(room);
                refresh();
                roomNumField.clear();
                typeBox.setValue(null);
                DialogHelper.showInfo("Success",
                    "Room " + num + " (" + type.getDisplayName() + ") added.");
            } catch (Exception ex) {
                DialogHelper.showError("Add Room Failed", ex.getMessage());
            }
        });

        //toggle availability button
        Button toggleBtn = new Button("Toggle In-Service");
        toggleBtn.getStyleClass().add("btn-secondary");
        toggleBtn.setOnAction(e -> {
            Room selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                DialogHelper.showError("No Selection",
                    "Please select a room from the table.");
                return;
            }
            roomService.toggleAvailability(selected.getRoomNumber());
            refresh();
        });

        HBox formRow = new HBox(10,
            new Label("Room No:"), roomNumField,
            new Label("Type:"), typeBox,
            addBtn, toggleBtn);
        formRow.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(10, formTitle, formRow);
        form.getStyleClass().add("form-section");
        form.setPadding(new Insets(15));

        // main layout
        VBox content = new VBox(15, table, form);
        content.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);
        return content;
    }

    public void refresh() {
        roomService.reload();
        roomData.setAll(roomService.getAllRooms());
    }
}
