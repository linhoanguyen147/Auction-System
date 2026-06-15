package com.auction.common.dto;

public class ItemDTO {
    private long id;
    private String name;
    private String description;
    private String category;
    private long sellerId;
    private String sellerName;
    private String imageUrl;
    private String extraData;
    private String createdAt;
    public ItemDTO() {}

    public ItemDTO(long id, String name, String description, String category, long sellerId, String sellerName, String imageUrl, String extraData, String createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.imageUrl = imageUrl;
        this.extraData = extraData;
        this.createdAt = createdAt;
    }
    public long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public long getSellerId() { return sellerId; }
    public String getSellerName() { return sellerName; }
    public String getImageUrl() { return imageUrl; }
    public String getExtraData() { return extraData; }
    public String getCreatedAt() { return createdAt; }
    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(String category) { this.category = category; }
    public void setSellerId(long sellerId) { this.sellerId = sellerId; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setExtraData(String extraData) { this.extraData = extraData; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
