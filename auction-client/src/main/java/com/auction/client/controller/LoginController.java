package com.auction.client.controller;

import com.auction.client.network.ServerConnection; 
import com.auction.client.session.ClientSession;    
import com.auction.client.util.AlertUtil;           
import com.auction.client.util.SceneManager;        

import com.auction.common.dto.UserDTO;              
import com.auction.common.protocol.Message;         
import com.auction.common.protocol.MessageType;     
import com.auction.common.request.Requests.*;   
import com.auction.common.request.Responses.ErrorResponse; 



import javafx.application.Platform;


import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;


























public final class LoginController {

    @FXML private TextField     usernameField; 
    @FXML private PasswordField passwordField; 
    @FXML private Button        loginButton;   
    @FXML private Label         statusLabel;   

    @FXML
    private void initialize() {
        statusLabel.setVisible(false);
        statusLabel.managedProperty().bind(statusLabel.visibleProperty());
    }

    
    @FXML
    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        
        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Please enter username and password.");
            return;
        }

        loginButton.setDisable(true);  
        hideStatus();

        ServerConnection conn = ClientSession.getInstance().getConnection();
        
        Message msg = Message.of(MessageType.LOGIN,
                new LoginRequest(username, password), conn.getGson());

        
        conn.send(msg).whenCompleteAsync((response, ex) -> Platform.runLater(() -> {
            loginButton.setDisable(false); 

            if (ex != null) { 
                showStatus("Connection error: " + ex.getMessage());
                return;
            }
            if (response.getType() == MessageType.ERROR) {
                
                String err = response.parsePayload(conn.getGson(), ErrorResponse.class).message;
                showStatus("Account is banned".equals(err)
                        ? err
                        : "incorrect username or password");
                return;
            }
            
            UserDTO user = response.parsePayload(conn.getGson(), UserDTO.class);
            ClientSession.getInstance().setCurrentUser(user);
            SceneManager.evictAll(); 
            navigateByRole(user.getRole());
        }));
    }

    
    @FXML
    private void onGoRegister() {
        SceneManager.switchTo(SceneManager.View.REGISTER);
    }

    
    private void navigateByRole(String role) {
        switch (role) {
            case "SELLER" -> SceneManager.switchTo(SceneManager.View.SELLER_DASHBOARD);
            case "ADMIN"  -> SceneManager.switchTo(SceneManager.View.ADMIN_PANEL);
            default       -> SceneManager.switchTo(SceneManager.View.AUCTION_LIST);
        }
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setVisible(true);
    }

    private void hideStatus() {
        statusLabel.setText("");
        statusLabel.setVisible(false);
    }
}
