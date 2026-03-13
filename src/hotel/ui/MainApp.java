package hotel.ui;

import hotel.persistence.CsvDataStore;
import hotel.persistence.DataStore;
import hotel.service.*;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;

    // Services shared across tabs
    private RoomService roomService;
    private GuestService guestService;
    private BookingService bookingService;
    private InvoiceService invoiceService;

    // Tab controllers (for refreshing on tab switch)
    private RoomsTab roomsTab;
    private GuestsTab guestsTab;
    private BookingsTab bookingsTab;
    private CancellationsTab cancellationsTab;
    private DashboardTab dashboardTab;

    // Login screen
    private LoginScreen loginScreen;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Shows login screen first
        loginScreen = new LoginScreen(primaryStage, this::showMainApp);
        loginScreen.show();
    }

    //Called after successful login — builds and shows the main UI 
    private void showMainApp() {
        //Persistence & Services
        DataStore dataStore = new CsvDataStore("data");
        roomService    = new RoomService(dataStore);
        guestService   = new GuestService(dataStore);
        bookingService = new BookingService(dataStore, roomService);
        invoiceService = new InvoiceService(dataStore);

        //Tab Controllers
        dashboardTab     = new DashboardTab(roomService, bookingService, guestService);
        roomsTab         = new RoomsTab(roomService);
        guestsTab        = new GuestsTab(guestService);
        bookingsTab      = new BookingsTab(bookingService, roomService,
                                            guestService, invoiceService);
        cancellationsTab = new CancellationsTab(bookingService, guestService);

        //Tabs
        Tab tDash   = new Tab("Dashboard",               dashboardTab.getContent());
        Tab tRooms  = new Tab("Rooms",                   roomsTab.getContent());
        Tab tGuests = new Tab("Guests",                  guestsTab.getContent());
        Tab tBook   = new Tab("Bookings",                bookingsTab.getContent());
        Tab tCancel = new Tab("Cancellations & Refunds", cancellationsTab.getContent());

        TabPane tabPane = new TabPane(tDash, tRooms, tGuests, tBook, tCancel);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Refresh data when switching tabs
        tabPane.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldTab, newTab) -> {
                if (newTab == tDash)   dashboardTab.refresh();
                if (newTab == tRooms)  roomsTab.refresh();
                if (newTab == tGuests) guestsTab.refresh();
                if (newTab == tBook)   bookingsTab.refresh();
                if (newTab == tCancel) cancellationsTab.refresh();
            });

        //Header bar with logout
        Label appTitle = new Label("\uD83C\uDFE8  Hotel Booking Management System");
        appTitle.getStyleClass().add("header-title");

        String user = loginScreen.getLoggedInUser();
        Label userLabel = new Label("Logged in as: " + (user != null ? user : "admin"));
        userLabel.getStyleClass().add("header-user");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("btn-logout");
        logoutBtn.setOnAction(e -> {
            if (DialogHelper.showConfirmation("Logout",
                    "Are you sure you want to logout?")) {
                loginScreen = new LoginScreen(primaryStage, this::showMainApp);
                loginScreen.show();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(15, appTitle, spacer, userLabel, logoutBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(10, 20, 10, 20));

        //Main layout
        VBox mainLayout = new VBox(header, tabPane);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Scene scene = new Scene(mainLayout, 1150, 750);

        // Load external CSS
        loadStylesheet(scene, "/styles/theme.css");
        loadStylesheet(scene, "/styles/tables.css");
        loadStylesheet(scene, "/styles/forms.css");

        primaryStage.setTitle("Hotel Booking Management System");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    //Safely load a stylesheet — warns on console if not found
    private void loadStylesheet(Scene scene, String path) {
        try {
            String url = getClass().getResource(path).toExternalForm();
            scene.getStylesheets().add(url);
        } catch (Exception e) {
            System.err.println("⚠ Could not load stylesheet " + path
                + " — check that it is on the classpath.");
        }
    }

    // Entry-point used when running from within MainApp directly
    public static void main(String[] args) {
        launch(args);
    }
}
