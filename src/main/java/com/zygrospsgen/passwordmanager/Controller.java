package com.zygrospsgen.passwordmanager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseDragEvent;
import javafx.stage.Stage;


public class Controller {

//    @FXML public TableColumn siteColSearch;
//    @FXML public TableColumn usernameColSearch;
//    @FXML public TableColumn passwordColSearch;
//    @FXML public TableColumn createdAtColSearch;
//    @FXML public TableColumn siteCol;
//    @FXML  public TableColumn usernameCol;
//    @FXML public TableColumn passwordCol;
//    @FXML public TableColumn createdAtCol;
////    @FXML private TextField passwordUsername;
//    @FXML private TextField PasswordSiteName;
    @FXML public Button SaveButton;
    @FXML  public Button ReturnButton;
    // ==== Password Generator Fields ====
    @FXML private TextField lengthField, uppercaseField, digitsField, specialsField, allowedSpecialsField, passwordUsername, PasswordSiteName;
    @FXML private TextArea outputArea;


    // ==== Saved Passwords Table ====
    @FXML private TableView<PasswordEntry> passwordTable;
    @FXML private TableColumn<PasswordEntry, Integer> colPassId;
    @FXML private TableColumn<PasswordEntry, Integer> colUserId;
    @FXML private TableColumn<PasswordEntry, String> colSiteName;
    @FXML private TableColumn<PasswordEntry, String> colSiteUsername;
    @FXML private TableColumn<PasswordEntry, String> colPassword;
    @FXML private TableColumn<PasswordEntry, String> colCreatedAt;

    // ==== Search Table ====
    @FXML private TextField searchField;
    @FXML private TableView<PasswordEntry> searchResultsTable;
    @FXML private TableColumn<PasswordEntry, String> colSearchSiteName;
    @FXML private TableColumn<PasswordEntry, String> colSearchUsername;
    @FXML private TableColumn<PasswordEntry, String> colSearchPassword;
    private static String Passkeep;

    // ==== DAO ====
    private final PasswordDAO passwordDAO = new PasswordDAO();

    public Controller(TextField lengthField, TextField uppercaseField, TextField digitsField, TextField specialsField, TextField allowedSpecialsField,
                      TextArea outputArea, TableColumn<PasswordEntry, Integer> colPassId, TableColumn<PasswordEntry, Integer> colUserId, TableColumn<PasswordEntry,
            String> colSiteName, TableColumn<PasswordEntry, String> colSiteUsername, TableColumn<PasswordEntry, String> colPassword, TableColumn<PasswordEntry,
            String> colCreatedAt, TableColumn<PasswordEntry, String> colSearchSiteName, TableColumn<PasswordEntry, String> colSearchUsername, TableColumn<PasswordEntry,
            String> colSearchPassword) {
        this.lengthField = lengthField;
        this.uppercaseField = uppercaseField;
        this.digitsField = digitsField;
        this.specialsField = specialsField;
        this.allowedSpecialsField = allowedSpecialsField;
        this.outputArea = outputArea;
        this.colPassId = colPassId;
        this.colUserId = colUserId;
        this.colSiteName = colSiteName;
        this.colSiteUsername = colSiteUsername;
        this.colPassword = colPassword;
        this.colCreatedAt = colCreatedAt;
        this.colSearchSiteName = colSearchSiteName;
        this.colSearchUsername = colSearchUsername;
        this.colSearchPassword = colSearchPassword;
        this.passwordUsername = getPasswordUsername();
        this.PasswordSiteName = getPasswordSiteName();
    }

    public static String getPasskeep() {
        return Passkeep;
    }

    public static void setPasskeep(String passkeep) {
        Passkeep = passkeep;
    }

    // Called automatically when FXML loads
    @FXML
    public void initialize() {
        // Setup Saved Passwords table
        if (passwordTable != null) {
            colPassId.setCellValueFactory(new PropertyValueFactory<>("passId"));
            colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
            colSiteName.setCellValueFactory(new PropertyValueFactory<>("siteName"));
            colSiteUsername.setCellValueFactory(new PropertyValueFactory<>("siteUsername"));
            colPassword.setCellValueFactory(new PropertyValueFactory<>("password"));
            colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

            ObservableList<PasswordEntry> passwords =
                    FXCollections.observableArrayList(PasswordDAO.getAllPasswords(1));
            passwordTable.setItems(passwords);
        }

        // Setup Search table
        if (searchResultsTable != null) {
            colSearchSiteName.setCellValueFactory(new PropertyValueFactory<>("siteName"));
            colSearchUsername.setCellValueFactory(new PropertyValueFactory<>("siteUsername"));
            colSearchPassword.setCellValueFactory(new PropertyValueFactory<>("password"));
        }
    }


    // ==== Scene Navigation ====
    // ==== Scene Navigation ====
    @FXML
    private void goToPasswordGenerator() {
        SceneManager.switchScene("/com/zygrospsgen/passwordmanager/views/generator-view.fxml");
    }

    @FXML
    private void goToSavedPasswords() {

        SceneManager.switchScene("/com/zygrospsgen/passwordmanager/views/passwords-view.fxml");
    }

    @FXML
    private void goToSearch() {
        SceneManager.switchScene("/com/zygrospsgen/passwordmanager/views/search-view.fxml");
    }

    @FXML
    private void goToSavePasswordPopUp() {
        SceneManager.switchScene("/com/zygrospsgen/passwordmanager/views/SavePopUp-view.fxml");
    }
    // ==== Password Generation ====
    @FXML
    private void generatePassword() {
        try {
            int minLength = Integer.parseInt(lengthField.getText());
            int minUppercase = Integer.parseInt(uppercaseField.getText());
            int minDigits = Integer.parseInt(digitsField.getText());
            int minSpecials = Integer.parseInt(specialsField.getText());
            String allowedSpecials = allowedSpecialsField.getText();

            String password = passwordGenerator.generatePassword(
                    minLength, minUppercase, minDigits, minSpecials, allowedSpecials
            );

            outputArea.setText(password);
            setPasskeep(outputArea.getText());

        } catch (NumberFormatException e) {
            outputArea.setText("Invalid input! Numbers only.");
        }
    }

    @FXML
    private void savePassword() {
        // For demo – you’ll later prompt for siteName, siteUsername, etc.
        PasswordEntry entry = new PasswordEntry(
                0, // auto-increment passId
                1, // hardcoded userId for now
                passwordUsername.getText()
                ,
                PasswordSiteName.getText(),
                getPasskeep(),
                java.time.LocalDateTime.now().toString()
        );

        PasswordDAO.addPassword(entry);
         showInfo("Password saved!");

        // Refresh table
        if (passwordTable != null) {
            passwordTable.setItems(FXCollections.observableArrayList(passwordDAO.getAllPasswords(1)));
        }
    }

    @FXML
    private void clearFields() {
        lengthField.clear();
        uppercaseField.clear();
        digitsField.clear();
        specialsField.clear();
        allowedSpecialsField.clear();
        outputArea.clear();
    }

    // ==== Search ====
    @FXML
    private void searchPasswords() {
        String keyword = searchField.getText();
        if (keyword != null && !keyword.isEmpty()) {
            searchResultsTable.setItems(
                    FXCollections.observableArrayList(passwordDAO.searchPasswords(1, keyword))
            );
        } else {
            showInfo("Please enter a keyword.");
        }
    }

    // ==== Exit Confirmation ====
    @FXML
    private void confirmExit(ActionEvent event) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Exit Confirmation");
        alert.setHeaderText("Do you really want to exit?");
        alert.setContentText("Click OK to exit, Cancel to stay.");
        if (alert.showAndWait().get() == ButtonType.OK) {
            Stage stage = (Stage) ((Node)event.getSource()).getScene().getWindow();
            stage.close();
        }
    }


//    private void refreshTable() {
//        List<PasswordEntry> entries = PasswordDAO.getAllPasswords(1);
//        ObservableList<PasswordEntry> data = FXCollections.observableArrayList(entries);
//        searchResultsTable.setItems(data);
//    }


    private void showInfo(String msg) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public Controller() {
        // You can leave it empty or initialize things here
    }

    public TextField getPasswordUsername() {
        return passwordUsername;
    }

    public TextField getPasswordSiteName() {
        return PasswordSiteName;
    }

    public void infoDisReturnButton(MouseDragEvent mouseDragEvent) {
        showInfo("Return to main page??");
    }
}
