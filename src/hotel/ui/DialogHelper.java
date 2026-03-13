package hotel.ui;

import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.Region;

import java.util.Optional;

public class DialogHelper {

    private DialogHelper() { /* utility class */ }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Error");
        alert.setContentText(message);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    /**
     * Show a Yes / No confirmation dialog.
     * Uses explicit YES and NO buttons for maximum cross-platform reliability
     * (the default OK / Cancel approach can silently fail on some JavaFX builds).
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION, message,
                ButtonType.YES, ButtonType.NO);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    /**
     * Show a large text dialog (used for invoice display).
     * Uses expandable content so the invoice text is always fully visible.
     */
    public static void showInvoiceDialog(String invoiceText) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Invoice Generated");
        alert.setHeaderText("Invoice Details");
        alert.setContentText("Invoice generated successfully. See details below.");

        TextArea textArea = new TextArea(invoiceText);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 13px;");
        textArea.setPrefWidth(520);
        textArea.setPrefHeight(400);

        alert.getDialogPane().setExpandableContent(textArea);
        alert.getDialogPane().setExpanded(true);          // start open
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.getDialogPane().setMinWidth(560);
        alert.setResizable(true);
        alert.showAndWait();
    }
}
