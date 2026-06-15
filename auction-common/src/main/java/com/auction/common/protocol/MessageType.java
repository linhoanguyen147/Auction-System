package com.auction.common.protocol;

public enum MessageType {
    //authenciation
    //sent by client to create or verify
    LOGIN, //cl -> sv: username + pass
    LOGIN_RESPONSE, //sv -> cl: return UserDTO on success
    REGISTER, //cl -> sv: username, pass, email, role,..
    REGISTER_RESPONSE, //sv -> cl: return created UserDTO
    LOGOUT, //cl -> sv: teardown session, server clears watchers

    //auction browsing (read-only queries)
    GET_AUCTIONS, //cl -> sv: fetch all auctions (no payload needed)
    AUCTIONS_RESPONSE, //sv -> cl: list of AuctionDTOS
    GET_AUCTION_DETAILS, //cl -> sv: fetch one auction by id
    AUCTION_DETAILS_RESPONSE, //single AuctionDTO
    GET_BID_HISTORY,//cl sv fetch all bids for an auction
    BID_HISTORY_RESPONSE, //list of BidDTOS

    //bidding actions
    PLACE_BID, //cl sv manual bid w/ amount
    BID_RESPONSE, //sv cl: confirms the bid and echoes updated auction
    SET_AUTO_BID, //cl -> sv: register maxBid + increment for auto-bidding
    AUTO_BID_RESPONSE,

    //item and auction management (seller/admin only)
    CREATE_ITEM,
    ITEM_CREATED,
    DELETE_ITEM,
    ITEM_DELETED,
    CREATE_AUCTION,
    AUCTION_CREATED, //RETURN THE PERSISTED AUCTIONDTO
    CANCEL_AUCTION,
    AUCTION_CANCELLED,
    MARK_AUCTION_PAID,
    AUCTION_PAID,
    GET_SELLER_AUCTIONS, //fetch auctions owned by logged-in seller
    SELLER_AUCTION_RESPONSE,
    GET_SELLER_ITEMS,
    SELLER_ITEMS_RESPONSE,
    UPLOAD_AUCTION_IMAGE,         // client → server: seller uploads image for their auction's item
    UPLOAD_AUCTION_IMAGE_RESPONSE, // server → client: returns the saved image URL
    UPLOAD_ITEM_IMAGE,            // client → server: seller uploads image directly by item id
    UPLOAD_ITEM_IMAGE_RESPONSE,   // server → client: returns the saved image data URI
    //admin operations
    GET_USERS, //fetch all registered users (admin only)
    USERS_RESPONSE,
    BAN_USER,
    USER_BANNED,
    UNBAN_USER,
    USER_UNBANNED,
    //real time subscription
    WATCH_AUCTION, //cl sv: starting receiving push events for this auction from sv broadcasts
    UNWATCH_AUCTION, //cl sv: stop
    //server-push broadcasts (sv -> cl)
    //sent by server's AuctionEventBus
    BID_BROADCAST,         // new valid bid placed; carries BidResponse payload
    AUCTION_END_BROADCAST, // auction reached FINISHED state; carries AuctionDTO
    AUCTION_EXTENDED,      // anti-sniping extended the end time; carries AuctionExtendedNotice
    ERROR //sv cl
}
