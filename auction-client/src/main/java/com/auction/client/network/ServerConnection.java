package com.auction.client.network;


import com.auction.common.protocol.Message;      
import com.auction.common.protocol.MessageType;  
import com.auction.common.request.Responses.AuctionExtendedNotice; 
import com.auction.common.request.Responses.BidResponse;           
import com.auction.common.dto.AuctionDTO;        


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;


import javafx.application.Platform; 

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.*;   
import java.net.Socket; 


import java.util.concurrent.*;  
import java.util.function.Consumer; 
































public final class ServerConnection {

    private static final Logger log = LoggerFactory.getLogger(ServerConnection.class);

    




    public interface BroadcastListener {
        
        void onBidBroadcast(BidResponse bidResponse);

        
        void onAuctionEnded(AuctionDTO auction);

        
        void onAuctionExtended(AuctionExtendedNotice notice);
    }

    
    private final Gson gson = new GsonBuilder().serializeNulls().create();

    private Socket socket;      
    private PrintWriter out;    

    
    
    private final ConcurrentHashMap<String, CompletableFuture<Message>> pending =
            new ConcurrentHashMap<>();

    
    
    private volatile BroadcastListener broadcastListener;

    
    
    private final ExecutorService readerThread =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "server-reader");
                t.setDaemon(true);
                return t;
            });

    

    







    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out    = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
        
        readerThread.submit(this::readLoop);
        log.info("Connected to {}:{}", host, port);
    }

    
    public void disconnect() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    
    public boolean isConnected() {
        return socket != null && !socket.isClosed();
    }

    




    public void setBroadcastListener(BroadcastListener listener) {
        this.broadcastListener = listener;
    }

    

    











    public CompletableFuture<Message> send(Message msg) {
        CompletableFuture<Message> future = new CompletableFuture<>();
        pending.put(msg.getRequestId(), future); 
        String json = gson.toJson(msg);
        synchronized (this) { out.println(json); } 
        return future;
    }

    






    public Message sendSync(Message msg, long timeoutMs) throws Exception {
        return send(msg).get(timeoutMs, TimeUnit.MILLISECONDS);
    }

    
    public Gson getGson() { return gson; }

    

    








    private void readLoop() {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) { 
                Message msg = gson.fromJson(line, Message.class);
                route(msg);
            }
        } catch (IOException e) {
            log.warn("Server connection lost: {}", e.getMessage());
            
            
            pending.values().forEach(f ->
                    f.completeExceptionally(new IOException("Connection lost")));
            pending.clear();
        }
    }

    





    private void route(Message msg) {
        CompletableFuture<Message> future = pending.remove(msg.getRequestId());
        if (future != null) {
            future.complete(msg); 
        } else {
            dispatchBroadcast(msg); 
        }
    }

    






    private void dispatchBroadcast(Message msg) {
        BroadcastListener listener = this.broadcastListener; 
        if (listener == null) return; 

        Platform.runLater(() -> { 
            try {
                switch (msg.getType()) {
                    case BID_BROADCAST ->
                            listener.onBidBroadcast(msg.parsePayload(gson, BidResponse.class));
                    case AUCTION_END_BROADCAST ->
                            listener.onAuctionEnded(msg.parsePayload(gson, AuctionDTO.class));
                    case AUCTION_EXTENDED ->
                            listener.onAuctionExtended(
                                    msg.parsePayload(gson, AuctionExtendedNotice.class));
                    default ->
                            log.debug("Unhandled broadcast type: {}", msg.getType());
                }
            } catch (Exception e) {
                log.warn("Failed to dispatch broadcast {}: {}", msg.getType(), e.getMessage());
            }
        });
    }
}
