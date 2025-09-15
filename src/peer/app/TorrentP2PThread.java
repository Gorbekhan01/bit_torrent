package peer.app;

import common.utils.MD5Hash;

import java.io.*;
import java.net.Socket;

public class TorrentP2PThread extends Thread {
    private final Socket socket;
    private final File file;
    private final String receiver;
    private final BufferedOutputStream dataOutputStream;

    public TorrentP2PThread(Socket socket, File file, String receiver) throws IOException {
        this.socket = socket;
        this.file = file;
        this.receiver = receiver;
        this.dataOutputStream = new BufferedOutputStream(socket.getOutputStream());
        PeerApp.addTorrentP2PThread(this);
    }

    public void run() {
        try (InputStream fis = new FileInputStream(file);
             OutputStream out = socket.getOutputStream()) {

            byte[] buf = new byte[8192];
            int len;

            while ((len = fis.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            out.flush();
            InputStream is = socket.getInputStream();
            int conf;
            try {
                conf = is.read();
                if (conf != 0x42) {
                    System.err.println("Warning: Confirmation byte not received.");
                    return;
                }
                PeerApp.addSentFile(receiver, file.getName() + " " + MD5Hash.HashFile(file.getAbsolutePath()));
                System.out.println(receiver + " " + file.getName() + " " + MD5Hash.HashFile(file.getAbsolutePath()));

            } catch (Exception e) {
                PeerApp.addSentFile(receiver, file.getName() + " " + MD5Hash.HashFile(file.getAbsolutePath()));
            }

        } catch (Exception e) {
            System.out.println("exe");
        } finally {
            try {
                PeerApp.removeTorrentP2PThread(this);
                socket.close();
            } catch (Exception ignore) {
            }
        }

        // TODO: Implement file transfer
        // 1. Open file input stream
        // 2. Read file in chunks and send to peer
        // 3. Flush and close output stream
        // 4. Update sent files list with file name and MD5 hash

    }

    public void end() {
        try {
            dataOutputStream.close();
            socket.close();
        } catch (Exception e) {
        }
    }
}
