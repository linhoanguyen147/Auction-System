package com.auction.server.service;






























import com.auction.server.exception.AuthException;
import com.auction.server.model.User;
import com.auction.server.model.UserRole;
import com.auction.server.model.Bidder;
import com.auction.server.dao.UserDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    
    UserDAO mockUserDAO;

    
    UserService service;

    







    @BeforeEach
    void setup() {
        mockUserDAO = Mockito.mock(UserDAO.class);
        service = new UserService(mockUserDAO);

        
        when(mockUserDAO.findByUsername(anyString())).thenReturn(Optional.empty());

        
        when(mockUserDAO.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0); 
            u.setId(1L);
            return u;
        });
    }

    

    



    @Test
    void register_validBidder_succeeds() {
        User u = service.register("alice", "pass1", "alice@x.com", "BIDDER");
        assertEquals("alice", u.getUsername());
        assertEquals(UserRole.BIDDER, u.getRole());
        verify(mockUserDAO).save(any()); 
    }

    



    @Test
    void register_blankUsername_throws() {
        assertThrows(AuthException.class,
                () -> service.register("  ", "pass1", "a@x.com", "BIDDER"));
    }

    



    @Test
    void register_shortPassword_throws() {
        assertThrows(AuthException.class,
                () -> service.register("alice", "ab", "a@x.com", "BIDDER"));
    }

    



    @Test
    void register_adminRole_throws() {
        assertThrows(AuthException.class,
                () -> service.register("hacker", "pass1", "h@x.com", "ADMIN"));
    }

    



    @Test
    void register_duplicateUsername_throws() {
        
        Bidder existing = new Bidder();
        existing.setUsername("alice");
        when(mockUserDAO.findByUsername("alice")).thenReturn(Optional.of(existing));

        assertThrows(AuthException.class,
                () -> service.register("alice", "pass1", "new@x.com", "BIDDER"));

        
        verify(mockUserDAO, never()).save(any());
    }

    

    





    @Test
    void login_wrongPassword_throws() {
        Bidder stored = new Bidder();
        stored.setUsername("alice");
        stored.setPasswordHash("wrong_hash_value"); 
        stored.setActive(true);
        when(mockUserDAO.findByUsername("alice")).thenReturn(Optional.of(stored));

        assertThrows(AuthException.class, () -> service.login("alice", "correctpass"));
    }

    




    @Test
    void login_bannedUser_throws() {
        Bidder stored = new Bidder();
        stored.setUsername("banned");
        stored.setPasswordHash("hash");
        stored.setActive(false); 
        when(mockUserDAO.findByUsername("banned")).thenReturn(Optional.of(stored));

        AuthException ex = assertThrows(AuthException.class,
                () -> service.login("banned", "pass"));
        assertEquals("Account is banned", ex.getMessage());
    }

    




    @Test
    void login_unknownUser_throws() {
        
        AuthException ex = assertThrows(AuthException.class,
                () -> service.login("ghost", "pass"));
        assertEquals("Invalid credentials", ex.getMessage());
    }
}
