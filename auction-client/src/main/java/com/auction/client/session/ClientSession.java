package com.auction.client.session;

import com.auction.client.network.ServerConnection; 
import com.auction.common.dto.UserDTO;              





















public final class ClientSession {

    private static volatile ClientSession instance;

    private ServerConnection connection; 
    private UserDTO currentUser;         

    private ClientSession() {}

    
    public static ClientSession getInstance() {
        if (instance == null) {
            synchronized (ClientSession.class) {
                if (instance == null) instance = new ClientSession();
            }
        }
        return instance;
    }

    

    
    public ServerConnection getConnection() { return connection; }
    public void setConnection(ServerConnection connection) { this.connection = connection; }

    

    
    public UserDTO getCurrentUser() { return currentUser; }
    public void setCurrentUser(UserDTO user) { this.currentUser = user; }

    
    public boolean isLoggedIn() { return currentUser != null; }

    





    public boolean isBidder() { return isLoggedIn() && "BIDDER".equals(currentUser.getRole()); }
    public boolean isSeller() { return isLoggedIn() && "SELLER".equals(currentUser.getRole()); }
    public boolean isAdmin()  { return isLoggedIn() && "ADMIN".equals(currentUser.getRole()); }

    



    public void logout() { currentUser = null; }
}
