package com.auction.common.protocol;

import com.google.gson.JsonElement;
import com.google.gson.Gson;
import java.util.UUID;
//* {
// *   "requestId": "550e8400-e29b-41d4-a716-446655440000",
// *   "type":      "PLACE_BID", (MessageType)
// *   "payload":   { "auctionId": 3, "amount": 250.0 } (JSON, info,..)
// * }
public final class Message {
    private String requestId;
    private MessageType type;
    private JsonElement payload;
    //factory instead of constructor
    public static Message of(MessageType type, Object payloadObj, Gson gson) {
        Message m = new Message();
        m.requestId = UUID.randomUUID().toString();
        m.type = type;
        m.payload = gson.toJsonTree(payloadObj); //converts Java object -> JSON tree
        return m;
    }
    //server push broadcast (same as above)
    public static Message broadcast(MessageType type, Object payloadObj, Gson gson) {
        return of(type, payloadObj, gson);
    }
    //reply that echoes original requestId: server calls this so client can match the response to the pending future
    public static Message reply(String requestId, MessageType type, Object payloadObj, Gson gson) {
        Message m = new Message();
        m.requestId = requestId;
        m.type = type;
        m.payload = gson.toJsonTree(payloadObj);
        return m;
    }
    public String getRequestId() { return requestId; }
    public MessageType getType() { return type; }
    public JsonElement getPayload() { return payload; }
    //deserialize the payload into specific class
    public <T> T parsePayload(Gson gson, Class<T> clazz) {
        return gson.fromJson(payload, clazz);
    }
    @Override
    public String toString() {
        return "Message{requestId='" + requestId + "', type=" + type + '}';
    }
}
