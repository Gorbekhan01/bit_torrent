package peer.app;

import common.models.Message;
import common.utils.MD5Hash;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.*;

public class PeerApp {
    public static final int TIMEOUT_MILLIS = 500;
    public static String peerIP;
    public static int peerPort;
    public static String trackerIP;
    public static int trackerPort;
    public static String sharedFolderPath;
    private static boolean exitFlag = false;
    private static final Map<String, List<String>> sentFiles = new HashMap<>();
    private static final Map<String, List<String>> receivedFiles = new HashMap<>();
    private static P2TConnectionThread p2tConnectionThread = null;
    private static P2PListenerThread p2pListenerThread = null;
    private static final ArrayList<TorrentP2PThread> torrentP2PThreads = new ArrayList<>();

    public static boolean isEnded() {
        return exitFlag;
    }

    public static void initFromArgs(String[] args) throws Exception {
        String[] peerAddress = args[0].split(":");
        if (peerAddress.length != 2) {
            throw new IllegalArgumentException("Invalid peer address format. Expected ip:port");
        }
        peerIP = peerAddress[0];
        peerPort = Integer.parseInt(peerAddress[1]);

        String[] trackerAddress = args[1].split(":");
        if (trackerAddress.length != 2) {
            throw new IllegalArgumentException("Invalid tracker address format. Expected ip:port");
        }
        trackerIP = trackerAddress[0];
        trackerPort = Integer.parseInt(trackerAddress[1]);

        sharedFolderPath = args[2];
    }

    public static void endAll() {
        exitFlag = true;
        // TODO: Implement cleanup
        for (TorrentP2PThread t : torrentP2PThreads) {
            t.end();
        }
        p2tConnectionThread.end();
        sentFiles.clear();
        receivedFiles.clear();

        // 1. End tracker connection
        // 2. End all torrent threads
        // 3. Clear file lists
//		throw new UnsupportedOperationException("Cleanup not implemented yet");
    }

    public static void connectTracker() {
        try {
            if (p2tConnectionThread == null || !p2tConnectionThread.isAlive()) {
                Socket trackerSocket = new Socket(trackerIP, trackerPort);
                p2tConnectionThread = new P2TConnectionThread(trackerSocket);
                p2tConnectionThread.start();
            }
        } catch (Exception e) {
            System.err.println("Error connecting to tracker: " + e.getMessage());
        }
    }


    public static void startListening() {
        try {
            if (p2pListenerThread == null || !p2pListenerThread.isAlive()) {
                p2pListenerThread = new P2PListenerThread(peerPort);
                p2pListenerThread.start();
            }
        } catch (Exception e) {
            System.err.println("Error starting listener thread: " + e.getMessage());
        }

        // TODO: Start peer listener thread
        // Check if thread exists and not running, then Start thread
//		throw new UnsupportedOperationException("Peer listener thread not implemented yet");
    }

    public static void removeTorrentP2PThread(TorrentP2PThread torrentP2PThread) {
        torrentP2PThread.end();
        torrentP2PThreads.remove(torrentP2PThread);

        // TODO: Remove and cleanup torrent thread
//		throw new UnsupportedOperationException("Torrent P2P thread not implemented yet");
    }

    public static void addTorrentP2PThread(TorrentP2PThread torrentP2PThread) {
        if (torrentP2PThread != null && !torrentP2PThreads.contains(torrentP2PThread)) {
            torrentP2PThreads.add(torrentP2PThread);
        }

        // TODO: Add new torrent thread
        // 1. Check if thread is valid
        // 2. Check if already exists
        // 3. Add to list
//		throw new UnsupportedOperationException("Torrent P2P thread not implemented yet");
    }

    public static String getSharedFolderPath() {
        return sharedFolderPath;

    }

    public static void addSentFile(String receiver, String fileNameAndHash) {
        sentFiles.computeIfAbsent(receiver, k -> new ArrayList<>()).add(fileNameAndHash);
    }

    public static void addReceivedFile(String sender, String fileNameAndHash) {
        receivedFiles.computeIfAbsent(sender, k -> new ArrayList<>()).add(fileNameAndHash);

    }

    public static String getPeerIP() {
        return peerIP;

    }

    public static int getPeerPort() {
        return peerPort;

    }

    public static Map<String, List<String>> getSentFiles() {
        return Map.copyOf(sentFiles);

    }

    public static Map<String, List<String>> getReceivedFiles() {
        return Map.copyOf(receivedFiles);

    }

    public static P2TConnectionThread getP2TConnection() {
        return p2tConnectionThread;
    }

    public static void requestDownload(String ip, int port, String filename, String md5) throws Exception {

        File outputFile = new File(sharedFolderPath, filename);
        if (outputFile.exists()) {
            System.out.println("You already have the file!");
            return;
        }

        try (Socket peerSocket = new Socket(ip, port);
             ObjectOutputStream oos = new ObjectOutputStream(peerSocket.getOutputStream());
             InputStream is = peerSocket.getInputStream()) {

            HashMap<String, Object> requestBody = new HashMap<>();
            requestBody.put("name", filename);
            requestBody.put("md5", md5);
            requestBody.put("receiver_ip", peerIP);
            requestBody.put("receiver_port", peerPort);

            Message request = new Message(requestBody, Message.Type.download_request);
            oos.writeObject(request);
            oos.flush();

            byte[] buffer = new byte[8192];
            int bytesRead;
            boolean gotAnyData = false;
            FileOutputStream fos = null;

            while ((bytesRead = is.read(buffer)) != -1) {
                if (!gotAnyData) {
                    fos = new FileOutputStream(outputFile);
                    gotAnyData = true;
                }
                fos.write(buffer, 0, bytesRead);
            }

            if (fos != null) {
                fos.flush();
                fos.close();
                OutputStream os = peerSocket.getOutputStream();
                os.write(0x42);
                os.flush();
            }

            String receivedHash = MD5Hash.HashFile(outputFile.getAbsolutePath());
            if (!md5.equals(receivedHash)) {
                Files.delete(outputFile.toPath());
                System.out.println("The file has been downloaded from peer but is corrupted!");
            } else {
                addReceivedFile(ip + ":" + port, filename + " " + md5);
                System.out.println("File downloaded successfully: " + filename);
            }
        }


        // TODO: Implement file download from peer
        // 1. Check if file already exists
        // 2. Create download request message
        // 3. Connect to peer
        // 4. Send request
        // 5. Receive file data
        // 6. Save file
        // 7. Verify file integrity
        // 8. Update received files list
//		throw new UnsupportedOperationException("File download not implemented yet");
    }
}
