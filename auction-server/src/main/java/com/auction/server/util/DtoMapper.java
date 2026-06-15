package com.auction.server.util;


import com.auction.common.dto.AuctionDTO;
import com.auction.common.dto.BidDTO;
import com.auction.common.dto.ItemDTO;
import com.auction.common.dto.UserDTO;


import com.auction.server.model.*;

import java.time.ZoneId;                        
import java.time.format.DateTimeFormatter;       





















public final class DtoMapper {

    private DtoMapper() {} 

    
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    

    






    public static UserDTO toDto(User u) {
        return new UserDTO(u.getId(), u.getUsername(), u.getEmail(),
                u.getRole().name(), 
                u.isActive());
    }

    

    






    public static ItemDTO toDto(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setCategory(item.getCategory().name()); 
        dto.setSellerId(item.getSellerId());
        dto.setSellerName(item.getSellerName());
        dto.setImageUrl(item.getImageUrl());
        dto.setExtraData(item.getExtraData());
        if (item.getCreatedAt() != null) dto.setCreatedAt(FMT.format(item.getCreatedAt()));
        return dto;
    }

    

    







    public static AuctionDTO toDto(Auction a) {
        AuctionDTO dto = new AuctionDTO();
        dto.setId(a.getId());
        dto.setItem(a.getItem() != null ? toDto(a.getItem()) : null); 
        dto.setStartingPrice(a.getStartingPrice());
        dto.setCurrentPrice(a.getCurrentPrice());
        dto.setStartTime(FMT.format(a.getStartTime()));
        dto.setEndTime(FMT.format(a.getEndTime()));
        dto.setStatus(a.getStatus().name()); 
        dto.setSellerId(a.getSellerId());
        dto.setSellerName(a.getSellerName());
        dto.setWinnerId(a.getLeadingBidderId());       
        dto.setWinnerName(a.getLeadingBidderName());   
        if (a.getCreatedAt() != null) dto.setCreatedAt(FMT.format(a.getCreatedAt()));
        return dto;
    }

    

    







    public static BidDTO toDto(BidTransaction bt) {
        BidDTO dto = new BidDTO();
        dto.setId(bt.getId());
        dto.setAuctionId(bt.getAuctionId());
        dto.setBidderId(bt.getBidderId());
        dto.setBidderName(bt.getBidderName());
        dto.setAmount(bt.getAmount());
        if (bt.getTimestamp() != null) {
            dto.setTimestamp(FMT.format(bt.getTimestamp())); 
            
            
            dto.setTimestampMillis(
                    bt.getTimestamp()
                      .atZone(ZoneId.systemDefault())
                      .toInstant()
                      .toEpochMilli());
        }
        dto.setAutoBid(bt.isAutoBid());
        return dto;
    }
}
