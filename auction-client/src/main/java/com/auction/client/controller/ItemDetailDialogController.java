package com.auction.client.controller;

import com.auction.client.network.ServerConnection;
import com.auction.client.session.ClientSession;
import com.auction.client.util.SceneManager;
import com.auction.common.dto.AuctionDTO;
import com.auction.common.dto.ItemDTO;
import com.auction.common.protocol.Message;
import com.auction.common.protocol.MessageType;
import com.auction.common.request.Requests.*;
import com.auction.common.request.Responses.ErrorResponse;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;







public class ItemDetailDialogController {

    
    @FXML private Label titleLabel;
    @FXML private Label categoryBadge;

    
    @FXML private ImageView itemImage;
    @FXML private Label     noImageLabel;
    @FXML private Label     descLabel;
    @FXML private Label     extraLabel;
    @FXML private Label     extraSection;

    
    @FXML private Label totalAuctionsLabel;
    @FXML private Label highestBidLabel;
    @FXML private Label activeAuctionLabel;

    
    @FXML private TableView<AuctionDTO>           auctionHistoryTable;
    @FXML private TableColumn<AuctionDTO, String> colAucId;
    @FXML private TableColumn<AuctionDTO, String> colAucStatus;
    @FXML private TableColumn<AuctionDTO, String> colAucPrice;
    @FXML private TableColumn<AuctionDTO, String> colAucEnds;

    
    @FXML private Button updateImageButton;
    @FXML private Label  updateImageStatus;

    
    private Stage stage;

    
    private ItemDTO currentItem;

    
    
    

    







    public static void show(Window owner, ItemDTO item, List<AuctionDTO> auctions) {
        try {
            
            java.net.URL fxmlUrl = SceneManager.class
                    .getResource("/com/auction/client/fxml/item_detail_dialog.fxml");

            Objects.requireNonNull(fxmlUrl,
                    "Cannot locate item_detail_dialog.fxml — place it in " +
                            "src/main/resources/com/auction/client/fxml/");

            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            javafx.scene.Parent root = loader.load();
            ItemDetailDialogController ctrl = loader.getController();

            Stage dlg = new Stage(StageStyle.DECORATED);
            dlg.initModality(Modality.WINDOW_MODAL);
            dlg.initOwner(owner);
            dlg.setTitle("Item Details — " + item.getName());
            dlg.setScene(new Scene(root));
            dlg.setResizable(false);

            ctrl.stage = dlg;
            ctrl.populate(item, auctions);

            dlg.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            Alert err = new Alert(Alert.AlertType.ERROR,
                    "Could not open item detail dialog:\n" + e.getMessage());
            err.showAndWait();
        }
    }

    
    
    

    



    private void populate(ItemDTO item, List<AuctionDTO> allAuctions) {

        
        List<AuctionDTO> itemAuctions = allAuctions.stream()
                .filter(a -> a.getItem() != null && a.getItem().getId() == item.getId())
                .toList();

        currentItem = item;

        long liveCount = itemAuctions.stream()
                .filter(a -> "OPEN".equals(a.getStatus()) || "RUNNING".equals(a.getStatus()))
                .count();

        
        boolean isSeller = ClientSession.getInstance().isSeller();
        boolean canUpdateImage = isSeller && liveCount == 0;
        updateImageButton.setVisible(canUpdateImage);
        updateImageButton.setManaged(canUpdateImage);
        updateImageStatus.setVisible(isSeller);
        updateImageStatus.setManaged(isSeller);
        updateImageStatus.setText(canUpdateImage ? "" : "Image locked while auction is active.");

        
        titleLabel.setText(item.getName());
        categoryBadge.setText(item.getCategory() != null ? item.getCategory() : "");

        
        loadImage(item.getImageUrl(), item.getCategory());

        
        String desc = item.getDescription();
        descLabel.setText((desc != null && !desc.isBlank()) ? desc : "No description provided.");

        
        String extra = item.getExtraData();
        if (extra != null && !extra.isBlank()) {
            extraLabel.setText(extra);
        } else {
            extraSection.setVisible(false);
            extraSection.setManaged(false);
            extraLabel.setVisible(false);
            extraLabel.setManaged(false);
        }

        
        totalAuctionsLabel.setText(String.valueOf(itemAuctions.size()));

        OptionalDouble highest = itemAuctions.stream()
                .mapToDouble(AuctionDTO::getCurrentPrice)
                .max();
        highestBidLabel.setText(highest.isPresent()
                ? String.format("$%.0f", highest.getAsDouble())
                : "—");

        activeAuctionLabel.setText(liveCount > 0 ? String.valueOf(liveCount) : "—");

        
        colAucId.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        colAucStatus.setCellValueFactory(c ->
                new SimpleStringProperty(statusEmoji(c.getValue().getStatus())));

        colAucPrice.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("$%.2f", c.getValue().getCurrentPrice())));

        colAucEnds.setCellValueFactory(c ->
                new SimpleStringProperty(fmtDate(c.getValue().getEndTime())));

        ObservableList<AuctionDTO> rows = FXCollections.observableArrayList(itemAuctions);
        auctionHistoryTable.setItems(rows);
    }

    







    private void loadImage(String source, String category) {
        if (source == null || source.isBlank()) {
            applyImagePlaceholder(category);
            return;
        }
        String s = source.trim();
        try {
            if (s.startsWith("data:")) {
                
                int comma = s.indexOf(',');
                if (comma < 0) { applyImagePlaceholder(category); return; }
                byte[] bytes = java.util.Base64.getDecoder().decode(s.substring(comma + 1));
                Image img = new Image(new java.io.ByteArrayInputStream(bytes));
                if (!img.isError()) applyImage(img); else applyImagePlaceholder(category);
            } else if (s.startsWith("http://") || s.startsWith("https://")) {
                Image img = new Image(s, true);
                img.errorProperty().addListener((o, old, err) -> {
                    if (err) javafx.application.Platform.runLater(() -> applyImagePlaceholder(category));
                });
                img.progressProperty().addListener((o, old, prog) -> {
                    if (prog.doubleValue() >= 1.0 && !img.isError())
                        javafx.application.Platform.runLater(() -> applyImage(img));
                });
                if (img.getProgress() >= 1.0) {
                    if (!img.isError()) applyImage(img); else applyImagePlaceholder(category);
                }
            } else if (s.startsWith("file:/") || s.startsWith("jar:")) {
                Image img = new Image(s);
                if (!img.isError()) applyImage(img); else applyImagePlaceholder(category);
            } else {
                
                String uri = java.nio.file.Path.of(s).toAbsolutePath().toUri().toString();
                Image img = new Image(uri);
                if (!img.isError()) applyImage(img); else applyImagePlaceholder(category);
            }
        } catch (Exception e) {
            applyImagePlaceholder(category);
        }
    }

    private void applyImage(Image img) {
        itemImage.setImage(img);
        itemImage.setVisible(true);
        itemImage.setManaged(true);
        noImageLabel.setVisible(false);
        noImageLabel.setManaged(false);
    }

    private void applyImagePlaceholder(String category) {
        String cat = (category != null) ? category.toLowerCase() : "electronics";
        String path = "/com/auction/client/images/placeholder_" + cat + ".png";
        java.io.InputStream stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            Image placeholder = new Image(stream);
            itemImage.setImage(placeholder);
            itemImage.setVisible(true);
            itemImage.setManaged(true);
        }
        noImageLabel.setVisible(false);
        noImageLabel.setManaged(false);
    }

    
    private static String statusEmoji(String status) {
        if (status == null) return "—";
        return switch (status.toUpperCase()) {
            case "OPEN"      -> "🟢 OPEN";
            case "RUNNING"   -> "🔵 RUNNING";
            case "CLOSED"    -> "⚫ CLOSED";
            case "CANCELLED" -> "🔴 CANCELLED";
            default          -> status;
        };
    }

    
    private static String fmtDate(String iso) {
        if (iso == null || iso.isBlank()) return "—";
        
        return iso.replace("T", " ").substring(0, Math.min(16, iso.length()));
    }

    
    
    

    



    @FXML
    private void onUpdateImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select New Item Image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp"));

        File file = chooser.showOpenDialog(updateImageButton.getScene().getWindow());
        if (file == null) return; 

        updateImageButton.setDisable(true);
        updateImageStatus.setText("Uploading…");

        new Thread(() -> {
            try {
                byte[] bytes    = Files.readAllBytes(file.toPath());
                String mimeType = detectMimeType(file.getName());
                String base64   = Base64.getEncoder().encodeToString(bytes);
                String dataUri  = "data:" + mimeType + ";base64," + base64;

                ServerConnection conn = ClientSession.getInstance().getConnection();
                Message msg = Message.of(
                        MessageType.UPLOAD_ITEM_IMAGE,
                        new UploadItemImageRequest(currentItem.getId(), mimeType, base64),
                        conn.getGson());

                conn.send(msg).whenCompleteAsync((resp, ex) -> Platform.runLater(() -> {
                    updateImageButton.setDisable(false);
                    if (ex != null) {
                        updateImageStatus.setText("Upload failed: " + ex.getMessage());
                        return;
                    }
                    if (resp.getType() == MessageType.ERROR) {
                        updateImageStatus.setText(
                                resp.parsePayload(conn.getGson(), ErrorResponse.class).message);
                        return;
                    }
                    updateImageStatus.setText("Image updated!");
                    
                    loadImage(dataUri, currentItem.getCategory());
                }));

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    updateImageButton.setDisable(false);
                    updateImageStatus.setText("Error reading file: " + ex.getMessage());
                });
            }
        }, "item-image-upload-thread").start();
    }

    
    private static String detectMimeType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png"))  return "image/png";
        if (lower.endsWith(".gif"))  return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg"; 
    }

    @FXML
    private void onClose() {
        stage.close();
    }
}
