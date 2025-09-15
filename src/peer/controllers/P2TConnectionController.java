package peer.controllers;

import common.models.Message;
import common.utils.FileUtils;
import peer.app.P2TConnectionThread;
import peer.app.PeerApp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class P2TConnectionController {
    public static Message handleCommand(Message message) {
        String command = message.getFromBody("command");
        if (command == null) {
            return null;
        }
        return switch (command) {
            case "status" -> status();
            case "get_files_list" -> getFilesList();
            case "get_sends" -> getSends();
            case "get_receives" -> getReceives();
            default -> throw new UnsupportedOperationException("handleCommand not implemented yet");
        };

    }

    private static Message getReceives() {
        Map<String, List<String>> files = PeerApp.getReceivedFiles();

        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "get_receives");
        body.put("response", "ok");
        body.put("received_files", files);

        return new Message(body, Message.Type.response);
        // TODO: Return information about received files
//        throw new UnsupportedOperationException("getReceives not implemented yet");
    }


    private static Message getSends() {
        Map<String, List<String>> files = PeerApp.getSentFiles();

        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "get_sends");
        body.put("response", "ok");
        body.put("sent_files", files);

        return new Message(body, Message.Type.response);

        // TODO: Return information about sent files
//        throw new UnsupportedOperationException("getSends not implemented yet");
    }

    public static Message getFilesList() {
        Map<String, String> files = FileUtils.listFilesInFolder(PeerApp.getSharedFolderPath());
        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "get_files_list");
        body.put("response", "ok");
        body.put("files", files);
        return new Message(body, Message.Type.response);
        // TODO: Return list of files in shared folder
//        throw new UnsupportedOperationException("getFilesList not implemented yet");
    }

    public static Message status() {

        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "status");
        body.put("response", "ok");
        body.put("peer", PeerApp.getPeerIP());
        body.put("listen_port", PeerApp.getPeerPort());

        return new Message(body, Message.Type.response);
    }


    public static Message sendFileRequest(P2TConnectionThread tracker, String fileName) {
        HashMap<String, Object> body = new HashMap<>();
        body.put("command", "file_request");
        body.put("name", fileName);
        return tracker.sendAndWaitForResponse(new Message(body, Message.Type.file_request), PeerApp.TIMEOUT_MILLIS);

        // TODO: Send file request to tracker and handle response
        // 1. Build request message
        // 2. Send message and wait for response
        // 3. raise exception if error or return response
//        throw new UnsupportedOperationException("sendFileRequest not implemented yet");
    }
}
