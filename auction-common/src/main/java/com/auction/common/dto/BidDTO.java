package com.auction.common.dto;

public class BidDTO {
    private long id;
    private long auctionId;
    private long bidderId;
    private String bidderName;
    private double amount;
    private String timestamp;
    private long timestampMillis;
    private boolean autoBid;
    public BidDTO() {};
    public BidDTO(long id, long auctionId, long bidderId, String bidderName, double amount, String timestamp, long timestampMillis, boolean autoBid) {
        this.id = id;
        this.auctionId = auctionId;
        this.bidderId = bidderId;
        this.bidderName = bidderName;
        this.amount = amount;
        this.timestamp = timestamp;
        this.timestampMillis = timestampMillis;
        this.autoBid = autoBid;
    }
    public long getId() { return id; }
    public long getAuctionId() { return auctionId; }
    public long getBidderId() { return bidderId; }
    public String getBidderName() { return bidderName; }
    public double getAmount() { return amount; }
    public String getTimestamp() { return timestamp; }
    public long getTimestampMillis() { return timestampMillis; }
    public boolean isAutoBid() { return autoBid; }
    public void setId(long id) { this.id = id; }
    public void setAuctionId(long auctionId) { this.auctionId = auctionId; }
    public void setBidderId(long bidderId) { this.bidderId = bidderId; }
    public void setBidderName(String bidderName) { this.bidderName = bidderName; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setTimestampMillis(long timestampMillis) { this.timestampMillis = timestampMillis; }
    public void setAutoBid(boolean autoBid) { this.autoBid = autoBid; }
}
