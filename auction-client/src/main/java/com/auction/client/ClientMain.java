package com.auction.client;

import com.auction.client.network.ServerConnection; 
import com.auction.client.session.ClientSession;    
import com.auction.client.util.AlertUtil;           
import com.auction.client.util.SceneManager;        


import javafx.application.Application; 
import javafx.application.Platform;   
import javafx.stage.Stage;            


























public final class ClientMain extends Application {

    
    private static final String SERVER_HOST =
            System.getProperty("server.host", "localhost");
    private static final int SERVER_PORT =
            Integer.parseInt(System.getProperty("server.port", "9090"));

    



    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Auction System");
        primaryStage.setMinWidth(900);   
        primaryStage.setMinHeight(620);
        primaryStage.setMaximized(true);

        
        SceneManager.init(primaryStage);

        
        try {
            ServerConnection conn = new ServerConnection();
            conn.connect(SERVER_HOST, SERVER_PORT);
            ClientSession.getInstance().setConnection(conn);
        } catch (Exception e) {
            
            AlertUtil.error("Connection Failed",
                    "Cannot connect to server at " + SERVER_HOST + ":" + SERVER_PORT
                    + "\n\n" + e.getMessage());
            Platform.exit(); 
            return;
        }

        
        SceneManager.switchTo(SceneManager.View.LOGIN);

        
        primaryStage.setOnCloseRequest(e -> {
            ClientSession.getInstance().getConnection().disconnect();
            Platform.exit();
        });
    }

    



    public static void main(String[] args) {
        launch(args); 
    }
}
