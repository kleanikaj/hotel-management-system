package hotel.ui;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginScreen {

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "admin123";

    private final Stage stage;
    private final Runnable onLoginSuccess;
    private String loggedInUser;

    public LoginScreen(Stage stage, Runnable onLoginSuccess) {
        this.stage = stage;
        this.onLoginSuccess = onLoginSuccess;
    }

    public void show() {
        Label icon = new Label("🏨");
        icon.getStyleClass().add("login-icon");

        Label title = new Label("Hotel Booking System");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("Staff Login");
        subtitle.getStyleClass().add("login-subtitle");

        //Form fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.getStyleClass().add("login-field");
        usernameField.setMaxWidth(280);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.getStyleClass().add("login-field");
        passwordField.setMaxWidth(280);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("login-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("btn-login");
        loginBtn.setMaxWidth(280);
        loginBtn.setDefaultButton(true);

        //Login action
        loginBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                errorLabel.setText("Please enter username and password.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                return;
            }

            if (VALID_USERNAME.equals(user) && VALID_PASSWORD.equals(pass)) {
                loggedInUser = user;
                onLoginSuccess.run();
            } else {
                errorLabel.setText("Invalid username or password.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                passwordField.clear();
                passwordField.requestFocus();
            }
        });

        //Allows Enter key on password field
        passwordField.setOnAction(e -> loginBtn.fire());

        //Layout
        VBox card = new VBox(12,
            icon, title, subtitle,
            new Separator(),
            new Label("Username"),
            usernameField,
            new Label("Password"),
            passwordField,
            errorLabel,
            loginBtn
        );
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(340);
        card.setPadding(new Insets(40, 40, 40, 40));

        StackPane root = new StackPane(card);
        root.getStyleClass().add("login-background");
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 500, 520);

        // Load CSS
        loadStylesheet(scene, "/styles/theme.css");
        loadStylesheet(scene, "/styles/forms.css");

        stage.setTitle("Hotel Booking System — Login");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        usernameField.requestFocus();
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }

    private void loadStylesheet(Scene scene, String path) {
        try {
            String url = getClass().getResource(path).toExternalForm();
            scene.getStylesheets().add(url);
        } catch (Exception e) {
            System.err.println("⚠ Could not load stylesheet: " + path);
        }
    }
}
