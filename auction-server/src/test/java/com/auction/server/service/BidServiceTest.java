package com.auction.server.service;



import com.auction.server.dao.impl.*;


import com.auction.server.db.DatabaseManager;


import com.auction.server.exception.BidException;


import com.auction.server.model.*;


import org.junit.jupiter.api.*;            
import static org.junit.jupiter.api.Assertions.*;


import java.io.IOException;
import java.nio.file.Files; 
import java.nio.file.Path;  


import java.time.LocalDateTime;







































@TestMethodOrder(MethodOrderer.OrderAnnotation.class) 
class BidServiceTest {

    
    static Path tempDb;

    
    static SQLiteUserDAO    userDAO;
    static SQLiteItemDAO    itemDAO;
    static SQLiteAuctionDAO auctionDAO;
    static SQLiteBidDAO     bidDAO;
    static SQLiteAutoBidDAO autoBidDAO;

    
    
    static AuctionService auctionService;
    static BidService     bidService;

    
    static Bidder  bidder1;  
    static Bidder  bidder2;  
    static Auction auction;  

    @BeforeAll
    static void setup() throws IOException {
        
        tempDb = Files.createTempFile("auction_test_", ".db");

        
        System.setProperty("auction.db.url", "jdbc:sqlite:" + tempDb.toAbsolutePath());

        
        DatabaseManager.resetForTesting();

        
        DatabaseManager.getInstance();

        
        userDAO    = new SQLiteUserDAO();
        itemDAO    = new SQLiteItemDAO();
        auctionDAO = new SQLiteAuctionDAO();
        bidDAO     = new SQLiteBidDAO();
        autoBidDAO = new SQLiteAutoBidDAO();

        
        auctionService = new AuctionService(auctionDAO);
        bidService     = new BidService(auctionDAO, bidDAO, autoBidDAO, auctionService);

        
        bidder1 = new Bidder();
        bidder1.setUsername("alice_test");
        bidder1.setPasswordHash("hash");
        bidder1.setEmail("alice_test@test.local");
        userDAO.save(bidder1); 

        bidder2 = new Bidder();
        bidder2.setUsername("bob_test");
        bidder2.setPasswordHash("hash");
        bidder2.setEmail("bob_test@test.local");
        userDAO.save(bidder2);

        
        Seller seller = new Seller();
        seller.setUsername("seller_test");
        seller.setPasswordHash("hash");
        seller.setEmail("seller_test@test.local");
        userDAO.save(seller);

        
        Electronics item = new Electronics();
        item.setName("Test Laptop");
        item.setDescription("A laptop for testing");
        item.setSellerId(seller.getId());
        item.setSellerName(seller.getUsername());
        itemDAO.save(item);

        
        auction = new Auction();
        auction.setItem(item);
        auction.setStartingPrice(100.0);
        auction.setCurrentPrice(100.0);
        auction.setStartTime(LocalDateTime.now().minusMinutes(1));  
        auction.setEndTime(LocalDateTime.now().plusHours(2));        
        auction.setStatus(AuctionStatus.RUNNING);
        auction.setSellerId(seller.getId());
        auction.setSellerName(seller.getUsername());
        auctionDAO.save(auction); 
    }

    @AfterAll
    static void teardown() throws Exception {
        
        DatabaseManager.resetForTesting();
        System.clearProperty("auction.db.url");

        
        
        System.gc();

        
        for (int i = 0; i < 10; i++) {
            try {
                Files.deleteIfExists(tempDb);
                
                Files.deleteIfExists(Path.of(tempDb.toString() + "-wal"));
                Files.deleteIfExists(Path.of(tempDb.toString() + "-shm"));
                break; 
            } catch (IOException ignored) {
                Thread.sleep(100); 
            }
        }
    }

    

    








    @Test @Order(1)
    void placeBid_valid_succeedsAndUpdatesPrice() {
        BidTransaction bid = bidService.placeBid(auction.getId(), 150.0, bidder1);

        
        assertEquals(150.0, bid.getAmount(), 0.001, "Bid amount must be 150.0");
        assertEquals(bidder1.getId(), bid.getBidderId(), "Bid must be attributed to bidder1");

        
        Auction updated = auctionService.getAuction(auction.getId());
        assertEquals(150.0, updated.getCurrentPrice(), 0.001, "DB current price must be 150.0");
        assertEquals(bidder1.getId(), updated.getLeadingBidderId(),
                "Leading bidder must be bidder1");
    }

    





    @Test @Order(2)
    void placeBid_tooLow_throwsBidException() {
        
        assertThrows(BidException.class,
                () -> bidService.placeBid(auction.getId(), 50.0, bidder2),
                "Bid below current price must throw BidException");
    }

    






    @Test @Order(3)
    void placeBid_alreadyLeading_throwsBidException() {
        
        assertThrows(BidException.class,
                () -> bidService.placeBid(auction.getId(), 200.0, bidder1),
                "Leading bidder must not be allowed to bid again");
    }

    





    @Test @Order(4)
    void placeBid_secondBidder_succeedsAndBecomesLeader() {
        BidTransaction bid = bidService.placeBid(auction.getId(), 200.0, bidder2);

        assertEquals(200.0, bid.getAmount(), 0.001);

        
        Auction updated = auctionService.getAuction(auction.getId());
        assertEquals(bidder2.getId(), updated.getLeadingBidderId(),
                "bidder2 must now be the leading bidder");
    }

    








    @Test @Order(5)
    void setAutoBid_firesImmediately_whenCurrentPriceBelowMax() {
        bidService.setAutoBid(auction.getId(), 300.0, 10.0, bidder1);

        Auction updated = auctionService.getAuction(auction.getId());
        
        assertTrue(updated.getCurrentPrice() > 200.0,
                "Auto-bid must raise the price above 200.0");
        
        assertEquals(bidder1.getId(), updated.getLeadingBidderId(),
                "bidder1 must be the leader after auto-bid fires");
    }

    







    @Test @Order(6)
    void getBidHistory_returnsAllBids_inAscendingOrder() {
        var history = bidService.getBidHistory(auction.getId());

        assertFalse(history.isEmpty(),
                "Bid history must not be empty after several bids");

        
        for (int i = 1; i < history.size(); i++) {
            assertFalse(
                history.get(i).getTimestamp().isBefore(history.get(i - 1).getTimestamp()),
                "Bid history must be in ascending chronological order (index " + i + ")");
        }
    }
}
