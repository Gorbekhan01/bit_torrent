package peer.controllers;

import common.models.Message;
import common.utils.FileUtils;
import peer.app.PeerApp;

import java.util.regex.Matcher;

public class PeerCLIController {
    public static String processCommand(String command) {
        Matcher matcher = PeerCommands.DOWNLOAD.getMatcher(command);
        if (matcher.matches()) {
            return handleDownload(matcher.group("file"));
        }
        if (PeerCommands.LIST.getMatcher(command).matches()) {
            return handleListFiles();
        }
        if (PeerCommands.END.getMatcher(command).matches()) {
            return endProgram();
        }
        return PeerCommands.invalidCommand;

        // TODO: Process Peer CLI commands
        // 1. Check command type (END_PROGRAM, DOWNLOAD, LIST)
        // 2. Call appropriate handler
        // 3. Return result or error message
//        throw new UnsupportedOperationException("processCommand not implemented yet");
    }

    private static String handleListFiles() {

        String result = FileUtils.getSortedFileList(FileUtils.listFilesInFolder(PeerApp.getSharedFolderPath()));
        if (result.isEmpty()) {
            return "Repository is empty.";
        } else {
            return result;
        }
        // TODO: Handle list files command
//        throw new UnsupportedOperationException("handleListFiles not implemented yet");
    }

    private static String handleDownload(String command) {
        String filename = command.trim();

        try {
            Message trackerResponse = P2TConnectionController.sendFileRequest(PeerApp.getP2TConnection(), filename);
            if ("peer_found".equals(trackerResponse.getFromBody("response"))) {
                Object portObj = trackerResponse.getFromBody("peer_port");
                int port;
                if (portObj instanceof Number) {
                    port = ((Number) portObj).intValue();
                } else if (portObj instanceof String) {
                    port = Integer.parseInt((String) portObj);
                } else {
                    port = 0;
                }
                PeerApp.requestDownload(trackerResponse.getFromBody("peer_have"),
                        port
                        , filename, trackerResponse.getFromBody("md5"));

            } else if ("not_found".equals(trackerResponse.getFromBody("error"))) {
                return "No peer has the file!";
            } else if ("multiple_hash".equals(trackerResponse.getFromBody("error"))) {
                return "Multiple hashes found!";
            } else {
                return "Unknown tracker error!";
            }

        } catch (Exception e) {
            return "Error processing download request: " + e.getMessage();
        }
        return "";

        // TODO: Handle download command
        // Send file request to tracker
        // Get peer info and file hash
        // Request file from peer
        // Return success or error message
//        throw new UnsupportedOperationException("handleDownload not implemented yet");
    }

    public static String endProgram() {
        PeerApp.endAll();
        return "";
    }
}
