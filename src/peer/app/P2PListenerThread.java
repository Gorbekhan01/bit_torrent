package peer.app;

import common.models.Message;
import common.utils.JSONUtils;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

import static peer.app.PeerApp.TIMEOUT_MILLIS;

public class P2PListenerThread extends Thread {
    private final ServerSocket serverSocket;

    public P2PListenerThread(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
    }

    private void handleConnection(Socket socket) {
        try {
            socket.setSoTimeout(TIMEOUT_MILLIS);

            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            Message message = (Message) ois.readObject();

            if (message.getType() == Message.Type.download_request) {
                if (message.getFromBody("receiver_port").equals(PeerApp.getPeerPort())) {
                    return;
                }
                String fileName = message.getFromBody("name");
                File file = new File(PeerApp.getSharedFolderPath(), fileName);
                if (!file.exists() || !file.isFile()) {
                    System.err.println("File not found: " + file.getAbsolutePath());
                    socket.close();
                    return;
                }
                TorrentP2PThread transferThread = new TorrentP2PThread(socket, file,
                        message.getFromBody("receiver_ip") + ":" +
                                message.getFromBody("receiver_port"));
                transferThread.start();
            } else {
                socket.close();
                this.interrupt();
            }
        } catch (Exception e) {
            System.err.println("Error handling connection: ");
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }


        // TODO: Implement peer connection handling
        // 1. Set socket timeout
        // 2. Read incoming message
        // 3. Parse message type
        // 4. Handle download requests by starting a new TorrentP2PThread
        // 5. Close socket for other message types (EOF)
    }

    @Override
    public void run() {
        while (!PeerApp.isEnded()) {
            try {
                Socket socket = serverSocket.accept();
                handleConnection(socket);
            } catch (Exception e) {
                break;
            }
        }

        try {
            serverSocket.close();
        } catch (Exception ignored) {
        }
    }
}
