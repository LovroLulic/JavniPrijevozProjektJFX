package org.javniprijevoz.jpjfx.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Utility klasa za prikaz dijaloga
 */
public class DialogUtils {

    private DialogUtils() {
        // Privatni konstruktor
    }

    public static void showErrorDialog(String title, String message) {
        showDialog(Alert.AlertType.ERROR, title, null, message, null);
    }

    public static void showInfoDialog(String title, String message) {
        showDialog(Alert.AlertType.INFORMATION, title, null, message, null);
    }

    public static void showWarningDialog(String title, String message) {
        showDialog(Alert.AlertType.WARNING, title, null, message, null);
    }

    public static boolean showConfirmationDialog(String title, String message) {
        return showConfirmationDialog(title, message, null);
    }

    public static boolean showConfirmationDialog(String title, String message, Window owner) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        if (owner != null) {
            alert.initOwner(owner);
            alert.initModality(Modality.WINDOW_MODAL);
        } else {
            alert.initModality(Modality.APPLICATION_MODAL);
        }

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void showDialog(Alert.AlertType type, String title,
                                   String header, String content, Window owner) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        if (owner != null) {
            alert.initOwner(owner);
            alert.initModality(Modality.WINDOW_MODAL);
        } else {
            alert.initModality(Modality.APPLICATION_MODAL);
        }

        alert.showAndWait();
    }

    public static void showExceptionDialog(String title, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Došlo je do greške");
        alert.setContentText(exception.getMessage());

        TextArea textArea = new TextArea(getStackTrace(exception));
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);

        alert.getDialogPane().setExpandableContent(textArea);
        alert.getDialogPane().setExpanded(false);

        alert.showAndWait();
    }

    private static String getStackTrace(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element).append("\n");
        }
        return sb.toString();
    }
}