package tracker.controllers;

import common.models.Message;
import tracker.app.PeerConnectionThread;
import tracker.app.TrackerApp;

import java.sql.Connection;
import java.util.*;

public class TrackerConnectionController {
    public static Message handleCommand(Message message) {
        String fileName = message.getFromBody("name");

        List<PeerConnectionThread> matchingPeers = new ArrayList<>();
        Set<String> seenHashes = new HashSet<>();
        String referenceHash = null;
        boolean hashConflict = false;

        for (PeerConnectionThread connection : TrackerApp.getConnections()) {
            Map<String, String> files = connection.getFileAndHashes();
            if (files.containsKey(fileName)) {
                matchingPeers.add(connection);
                String hash = files.get(fileName);
                if (referenceHash == null) referenceHash = hash;
                else if (!referenceHash.equals(hash)) hashConflict = true;
                seenHashes.add(hash);
            }
        }

        if (matchingPeers.isEmpty()) {
            HashMap<String, Object> body = new HashMap<>();
            body.put("response", "error");
            body.put("error", "not_found");
            return new Message(body, Message.Type.response);
        }

        if (seenHashes.size() > 1 || hashConflict) {
            HashMap<String, Object> body = new HashMap<>();
            body.put("response", "error");
            body.put("error", "multiple_hash");
            return new Message(body, Message.Type.response);
        }

        PeerConnectionThread chosenConnection = matchingPeers.get(
                (int)(Math.random() * matchingPeers.size())
        );

        String peerIP = chosenConnection.getOtherSideIP();
        int peerPort = chosenConnection.getOtherSidePort();
        String md5 = chosenConnection.getFileAndHashes().get(fileName);

        HashMap<String, Object> body = new HashMap<>();
        body.put("response", "peer_found");
        body.put("md5", md5);
        body.put("peer_have", peerIP);
        body.put("peer_port", peerPort);

        return new Message(body, Message.Type.response);
    }


    public static Map<String, List<String>> getSends(PeerConnectionThread connection) {
        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "get_sends");
        Message message = new Message(body, Message.Type.command);
        Message response = connection.sendAndWaitForResponse(message, TrackerApp.TIMEOUT_MILLIS);

        return response.<HashMap<String, List<String>>>getFromBody("sent_files");


        // TODO: Get list of files sent by a peer
        // 1. Build command message
        // 2. Send message and wait for response
        // 3. Parse and return sent files map
//		throw new UnsupportedOperationException("getSends not implemented yet");
    }

    public static Map<String, List<String>> getReceives(PeerConnectionThread connection) {
        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "get_receives");
        Message message = new Message(body, Message.Type.command);
        Message response = connection.sendAndWaitForResponse(message, TrackerApp.TIMEOUT_MILLIS);

        return response.<HashMap<String, List<String>>>getFromBody("received_files");
        // TODO: Get list of files received by a peer
        // 1. Build command message
        // 2. Send message and wait for response
        // 3. Parse and return received files map
//		throw new UnsupportedOperationException("getReceives not implemented yet");
    }
}
