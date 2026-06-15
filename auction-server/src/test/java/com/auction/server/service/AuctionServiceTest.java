package com.auction.server.service;




































import com.auction.server.dao.AuctionDAO;
import com.auction.server.exception.AuctionException;
import com.auction.server.model.*;

import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuctionServiceTest {

    AuctionDAO      mockAuctionDAO;  
    AuctionService  auctionService;

    
    Seller  seller;  
    Bidder  bidder;  
    Art     item;    

    
    
    Auction lastSaved;

    @BeforeEach
    void setup() {
        mockAuctionDAO = Mockito.mock(AuctionDAO.class);

        
        when(mockAuctionDAO.save(any(Auction.class))).thenAnswer(inv -> {
            Auction a = inv.getArgument(0);
            a.setId(1L);
            lastSaved = a;    
            return a;
        });

        
        when(mockAuctionDAO.findById(1L)).thenAnswer(inv -> {
            return lastSaved == null
                    ? java.util.Optional.empty()
                    : java.util.Optional.of(lastSaved);
        });

        
        
        when(mockAuctionDAO.findByStatus(any())).thenReturn(List.of());

        
        doNothing().when(mockAuctionDAO).updateStatus(anyLong(), any());
        doNothing().when(mockAuctionDAO).updateEndTime(anyLong(), any());
        doNothing().when(mockAuctionDAO).updateWinner(anyLong(), anyLong(), any());
        doNothing().when(mockAuctionDAO).updateCurrentPrice(anyLong(), anyDouble(), anyLong());

        
        auctionService = new AuctionService(mockAuctionDAO);

        
        seller = new Seller();
        seller.setId(10L);
        seller.setUsername("test_seller");

        bidder = new Bidder();
        bidder.setId(20L);
        bidder.setUsername("test_bidder");

        item = new Art();
        item.setId(5L);
        item.setName("Test Artwork");
        item.setSellerId(seller.getId());
        item.setSellerName(seller.getUsername());
    }

    

    



    @Test @Order(1)
    void createAuction_nonSeller_throws() {
        assertThrows(AuctionException.class, () ->
            auctionService.createAuction(item, 100.0,
                LocalDateTime.now(), LocalDateTime.now().plusHours(1), bidder));
    }

    


    @Test @Order(2)
    void createAuction_negativePrice_throws() {
        assertThrows(AuctionException.class, () ->
            auctionService.createAuction(item, -10.0,
                LocalDateTime.now(), LocalDateTime.now().plusHours(1), seller));
    }

    



    @Test @Order(3)
    void createAuction_endBeforeStart_throws() {
        assertThrows(AuctionException.class, () ->
            auctionService.createAuction(item, 100.0,
                LocalDateTime.now().plusHours(2),  
                LocalDateTime.now().plusHours(1),  
                seller));
    }

    



    @Test @Order(4)
    void createAuction_futureStart_statusIsOpen() {
        Auction a = auctionService.createAuction(item, 50.0,
            LocalDateTime.now().plusMinutes(10), 
            LocalDateTime.now().plusHours(2),
            seller);
        assertEquals(AuctionStatus.OPEN, a.getStatus(),
                "Auction with future startTime should start as OPEN");
        assertEquals(1L, a.getId(), "DAO should have assigned id=1");
    }

    



    @Test @Order(5)
    void createAuction_pastStart_statusIsRunning() {
        Auction a = auctionService.createAuction(item, 50.0,
            LocalDateTime.now().minusMinutes(5), 
            LocalDateTime.now().plusHours(1),
            seller);
        assertEquals(AuctionStatus.RUNNING, a.getStatus(),
                "Auction with past startTime should start as RUNNING");
    }

    

    






    @Test @Order(6)
    void applyAntiSnipe_withinWindow_extendsEndTime() {
        
        Auction a = auctionService.createAuction(item, 10.0,
            LocalDateTime.now().minusMinutes(5),
            LocalDateTime.now().plusSeconds(20),
            seller);

        LocalDateTime originalEnd = a.getEndTime();
        auctionService.applyAntiSnipe(a);  

        assertTrue(a.getEndTime().isAfter(originalEnd),
                "End time should have been extended by anti-sniping");

        
        verify(mockAuctionDAO).updateEndTime(eq(1L), any(LocalDateTime.class));
    }

    



    @Test @Order(7)
    void applyAntiSnipe_outsideWindow_noChange() {
        
        Auction a = auctionService.createAuction(item, 10.0,
            LocalDateTime.now().minusMinutes(5),
            LocalDateTime.now().plusMinutes(10),
            seller);

        LocalDateTime originalEnd = a.getEndTime();
        auctionService.applyAntiSnipe(a);  

        assertEquals(originalEnd, a.getEndTime(),
                "End time should NOT change when bid is outside the anti-snipe window");

        
        verify(mockAuctionDAO, never()).updateEndTime(anyLong(), any());
    }

    

    



    @Test @Order(8)
    void cancelAuction_byOwner_succeeds() {
        Auction a = auctionService.createAuction(item, 10.0,
            LocalDateTime.now().minusMinutes(1),
            LocalDateTime.now().plusHours(1),
            seller);

        assertDoesNotThrow(() -> auctionService.cancelAuction(a.getId(), seller));
        verify(mockAuctionDAO).updateStatus(eq(a.getId()), eq(AuctionStatus.CANCELED));
    }

    



    @Test @Order(9)
    void cancelAuction_byNonOwner_throws() {
        Auction a = auctionService.createAuction(item, 10.0,
            LocalDateTime.now().minusMinutes(1),
            LocalDateTime.now().plusHours(1),
            seller);

        
        assertThrows(AuctionException.class,
            () -> auctionService.cancelAuction(a.getId(), bidder));

        
        verify(mockAuctionDAO, never()).updateStatus(anyLong(), eq(AuctionStatus.CANCELED));
    }
}
