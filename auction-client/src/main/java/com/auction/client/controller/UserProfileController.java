package com.auction.client.controller;






















import com.auction.client.session.ClientSession;
import com.auction.client.util.SceneManager;
import com.auction.common.dto.UserDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public final class UserProfileController implements SceneManager.Refreshable {

    

    @FXML private Label     lblFullName;
    @FXML private Label     lblRole;
    @FXML private Label     lblEmail;
    @FXML private Label     lblMemberSince;

    @FXML private TextField fieldUsername;
    @FXML private TextField fieldEmail;
    @FXML private TextField fieldRole;

    
    @FXML private HBox      profileIconBox;

    

    







    public static SceneManager.View backView = SceneManager.View.AUCTION_LIST;

    

    @Override
    public void refresh() {
        UserDTO user = ClientSession.getInstance().getCurrentUser();
        if (user == null) return;

        String displayName = user.getUsername();
        lblFullName.setText(displayName);
        lblRole.setText(user.getRole());
        lblEmail.setText(user.getEmail());

        
        
        lblMemberSince.setText("ROLE: " + user.getRole());

        fieldUsername.setText(user.getUsername());
        fieldEmail.setText(user.getEmail());
        fieldRole.setText(user.getRole());
    }

    

    @FXML
    private void onBackClicked() {
        SceneManager.switchTo(backView);
    }

    @FXML
    private void onLogout() {
        ClientSession session = ClientSession.getInstance();
        session.getConnection().send(
                com.auction.common.protocol.Message.of(
                        com.auction.common.protocol.MessageType.LOGOUT,
                        com.auction.common.request.EmptyPayload.INSTANCE,
                        session.getConnection().getGson()));
        session.logout();
        SceneManager.evictAll();
        SceneManager.switchTo(SceneManager.View.LOGIN);
    }
}
