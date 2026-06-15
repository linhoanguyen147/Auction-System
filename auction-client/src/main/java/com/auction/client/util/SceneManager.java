package com.auction.client.util;


import javafx.fxml.FXMLLoader;


import javafx.scene.Parent;


import javafx.scene.Scene;


import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;  
import java.util.Map;      































public final class SceneManager {

    



    public interface Refreshable {
        void refresh();
    }

    




    public enum View {
        LOGIN           ("/com/auction/client/fxml/login.fxml"),
        REGISTER        ("/com/auction/client/fxml/register.fxml"),
        AUCTION_LIST    ("/com/auction/client/fxml/auction_list.fxml"),
        AUCTION_DETAIL  ("/com/auction/client/fxml/auction_detail.fxml"),
        SELLER_DASHBOARD("/com/auction/client/fxml/seller_dashboard.fxml"),
        ITEM_DETAIL     ("/com/auction/client/fxml/item_detail_dialog.fxml"),
        ADMIN_PANEL     ("/com/auction/client/fxml/admin_panel.fxml"),
        USER_PROFILE    ("/com/auction/client/fxml/user_profile.fxml");

        public final String fxmlPath; 
        View(String path) { this.fxmlPath = path; }
    }

    private static Stage primaryStage; 

    
    private static final Map<View, Parent> cachedRoots       = new HashMap<>();

    
    private static final Map<View, Object> cachedControllers = new HashMap<>();

    private SceneManager() {} 

    



    public static void init(Stage stage) { primaryStage = stage; }

    
    public static Stage getStage() { return primaryStage; }

    













    public static void switchTo(View view) {
        try {
            Parent root       = cachedRoots.get(view);
            Object controller = cachedControllers.get(view);

            if (root == null) {
                
                FXMLLoader loader = new FXMLLoader(
                        SceneManager.class.getResource(view.fxmlPath));
                root = loader.load();
                controller = loader.getController();
                cachedRoots.put(view, root);
                cachedControllers.put(view, controller);
            }

            
            if (controller instanceof Refreshable r) r.refresh();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                
                scene = new Scene(root);
                scene.getStylesheets().add(
                        SceneManager.class.getResource(
                                "/com/auction/client/css/style.css").toExternalForm());
                primaryStage.setScene(scene);
            } else {
                
                scene.setRoot(root);
            }
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load view: " + view, e);
        }
    }

    









    public static void showAuctionDetail(long auctionId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneManager.class.getResource(View.AUCTION_DETAIL.fxmlPath));
            Parent root = loader.load();
            com.auction.client.controller.AuctionDetailController ctrl = loader.getController();
            ctrl.loadAuction(auctionId); 

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                scene.getStylesheets().add(
                        SceneManager.class.getResource(
                                "/com/auction/client/css/style.css").toExternalForm());
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.show();
        } catch (Exception e) {
            AlertUtil.error("Navigation Error",
                    "Failed to open the auction detail screen.\n\n" + e.getMessage());
        }
    }

    




    public static void evict(View view) {
        cachedRoots.remove(view);
        cachedControllers.remove(view);
    }

    
    public static void evictAll() {
        cachedRoots.clear();
        cachedControllers.clear();
    }
}
