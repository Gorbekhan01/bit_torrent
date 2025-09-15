package tracker.controllers;

import common.utils.FileUtils;
import tracker.app.PeerConnectionThread;
import tracker.app.TrackerApp;

import java.util.*;
import java.util.regex.Matcher;

public class TrackerCLIController {
    public static String processCommand(String command) {
        if (TrackerCommands.END.matches(command)) {
            return endProgram();
        } else if (TrackerCommands.REFRESH_FILES.matches(command)) {
            return refreshFiles();
        } else if (TrackerCommands.RESET_CONNECTIONS.matches(command)) {
            return resetConnections();
        } else if (TrackerCommands.LIST_PEERS.matches(command)) {
            return listPeers();
        }
        Matcher matcher = TrackerCommands.LIST_FILES.getMatcher(command);
        if (matcher.matches()) {
            return listFiles(matcher.group("IP"));
        }

        matcher = TrackerCommands.GET_RECEIVES.getMatcher(command);
        if (matcher.matches()) {
            return getReceives(matcher.group("IP"));
        }

        matcher = TrackerCommands.GET_SENDS.getMatcher(command);
        if (matcher.matches()) {
            return getSends(matcher.group("IP"));
        }

        return TrackerCommands.invalidCommand;
        // TODO: Process tracker CLI commands
        // 1. Check command type (END_PROGRAM, REFRESH_FILES, RESET_CONNECTIONS, LIST_PEERS, LIST_FILES, GET_RECEIVES, GET_SENDS)
        // 2. Call appropriate handler
        // 3. Return result or error message
//        throw new UnsupportedOperationException("processCommand not implemented yet");
    }

    private static String getReceives(String command) {
        String[] commands = command.split(":");
        String ip = commands[0];
        int port = Integer.parseInt(commands[1]);
        PeerConnectionThread connectionThread = TrackerApp.getConnectionByIpPort(ip, port);
        if (connectionThread == null) {
            return "Peer not found.";
        } else {
            Map<String, List<String>> sentFiles = TrackerConnectionController.getReceives(connectionThread);
            List<String> received = new ArrayList<>();
            if (sentFiles.isEmpty()) {
                return "No files received by " + ip + ":" + port;
            }
            for (Map.Entry<String, List<String>> entry : sentFiles.entrySet()) {
                String receiverAddress = entry.getKey();
                List<String> files = entry.getValue();
                for (String file : files) {
                    received.add(file + " - " + receiverAddress);
                }
            }
            received.sort(
                    Comparator.comparing((String s) -> s.split(" - ")[0])
                            .thenComparing(s -> s.split(" - ")[1])
            );
            return String.join("\n", received);
        }
        // TODO: Get list of files received by a peer
//        throw new UnsupportedOperationException("getReceives not implemented yet");
    }

    private static String getSends(String command) {
        String[] commands = command.split(":");
        String ip = commands[0];
        int port = Integer.parseInt(commands[1]);
        PeerConnectionThread connectionThread = TrackerApp.getConnectionByIpPort(ip, port);
        if (connectionThread == null) {
            return "Peer not found.";
        } else {
            Map<String, List<String>> sentFiles = TrackerConnectionController.getSends(connectionThread);
            List<String> sends = new ArrayList<>();
            if (sentFiles.isEmpty()) {
                return "No files sent by " + ip + ":" + port;
            }
            for (Map.Entry<String, List<String>> entry : sentFiles.entrySet()) {
                String receiverAddress = entry.getKey();
                List<String> files = entry.getValue();

                for (String file : files) {
                    sends.add(file + " - " + receiverAddress);
                }
            }
            sends.sort(
                    Comparator.comparing((String s) -> s.split(" - ")[0])
                            .thenComparing(s -> s.split(" - ")[1])
            );

            return String.join("\n", sends);

        }

        // TODO: Get list of files sent by a peer
//        throw new UnsupportedOperationException("getSends not implemented yet");
    }

    private static String listFiles(String command) {
        String[] commands = command.split(":");
        String ip = commands[0];
        int port = Integer.parseInt(commands[1]);
        PeerConnectionThread connectionThread = TrackerApp.getConnectionByIpPort(ip, port);
        if (connectionThread == null) {
            return "Peer not found.";
        } else {
            String result = FileUtils.getSortedFileList(connectionThread.getFileAndHashes());
            if (result.isEmpty()) {
                return "Repository is empty.";
            } else {
                return result;
            }
        }

        // TODO: List files of a peer (do not send command, use the cached list)
//        throw new UnsupportedOperationException("listFiles not implemented yet");
    }

    private static String listPeers() {
        StringBuilder peers = new StringBuilder();
        for (PeerConnectionThread connection : TrackerApp.getConnections()) {
            peers.append(connection.getOtherSideIP()).append(":").append(connection.getOtherSidePort()).append("\n");
        }
        if (peers.isEmpty()) {
            return "No peers connected.";
        }
        return peers.toString();

        // TODO: List all connected peers
//		throw new UnsupportedOperationException("listPeers not implemented yet");
    }

    private static String resetConnections() {

        List<PeerConnectionThread> connections = TrackerApp.getConnections();
        ArrayList<PeerConnectionThread> toRemove = new ArrayList<>();
        for (PeerConnectionThread connection : connections) {
            if (connection.isAlive()) {
                connection.refreshStatus();
                if (connection.getOtherSideIP() != null) {
                    connection.refreshFileList();
                } else {
                    toRemove.add(connection);
                }
            } else {
                toRemove.add(connection);
            }
        }
        for (PeerConnectionThread connection : toRemove) {
            TrackerApp.removePeerConnection(connection);
        }
        return "";

        // TODO: Reset all peer connections
        // Refresh status and file list for each peer
//        throw new UnsupportedOperationException("resetConnections not implemented yet");
    }


    // TODO: Reset all peer connections
    // Refresh status and file list for each peer
//        throw new UnsupportedOperationException("resetConnections not implemented yet");

    private static String refreshFiles() {
        for (PeerConnectionThread connectionThread : TrackerApp.getConnections()) {
            if (!connectionThread.isAlive()) {
                connectionThread.start();
            }
            connectionThread.refreshFileList();
        }
        // TODO: Refresh file lists for all peers
//		throw new UnsupportedOperationException("refreshFiles not implemented yet");
        return "";
    }

    private static String endProgram() {
        TrackerApp.endAll();
        return "";
    }
}
