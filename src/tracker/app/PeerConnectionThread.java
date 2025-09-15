package tracker.app;

import common.models.ConnectionThread;
import common.models.Message;
import tracker.controllers.TrackerConnectionController;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

import static tracker.app.TrackerApp.TIMEOUT_MILLIS;
import static tracker.app.TrackerApp.setListenerThread;

public class PeerConnectionThread extends ConnectionThread {
    private HashMap<String, String> fileAndHashes;

    public PeerConnectionThread(Socket socket) throws IOException {
        super(socket);
    }

    @Override
    public boolean initialHandshake() {
        try {
            refreshStatus();
            refreshFileList();
            TrackerApp.addPeerConnection(this);
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void refreshStatus() {
        HashMap<String, Object> bodyStatus = new HashMap<>();
        bodyStatus.put("command", "status");
        Message statusRequest = new Message(bodyStatus, Message.Type.command);
        Message response = sendAndWaitForResponse(statusRequest, TIMEOUT_MILLIS);
        if (response == null) {
            this.setOtherSideIP(null);
            this.setOtherSidePort(0);
        } else {
            setOtherSideIP(response.getFromBody("peer"));
            Object portObj = response.getFromBody("listen_port");
            int port;
            if (portObj instanceof Number) {
                port = ((Number) portObj).intValue();
            } else if (portObj instanceof String) {
                port = Integer.parseInt((String) portObj);
            } else {
                port = 0;
            }
            setOtherSidePort(port);

        }
    }

    public void refreshFileList() {
        HashMap<String, Object> bodyFileRequest = new HashMap<>();
        bodyFileRequest.put("command", "get_files_list");
        Message fileListRequest = new Message(bodyFileRequest, Message.Type.command);
        Message fileRequestResponse = sendAndWaitForResponse(fileListRequest, TIMEOUT_MILLIS);
        Map<String, String> map = fileRequestResponse.getFromBody("files");
        fileAndHashes = new HashMap<>(map);

    }

    @Override
    protected boolean handleMessage(Message message) {
        if (message.getType() == Message.Type.file_request) {
            sendMessage(TrackerConnectionController.handleCommand(message));
            return true;
        }
        return false;
    }

    @Override
    public void run() {
        super.run();
    }

    public Map<String, String> getFileAndHashes() {
        return Map.copyOf(fileAndHashes);
    }
}
