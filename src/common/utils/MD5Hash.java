package common.utils;

import java.io.FileInputStream;
import java.security.MessageDigest;

public class MD5Hash {
	public static String HashFile(String filePath) {

		try {
			FileInputStream fis = new FileInputStream(filePath);

			MessageDigest md = MessageDigest.getInstance("MD5");

			byte[] buffer = new byte[1024];
			int bytesRead;
			while ((bytesRead = fis.read(buffer)) != -1) {
				md.update(buffer, 0, bytesRead);
			}
			fis.close();

			byte[] digestBytes = md.digest();
			StringBuilder sb = new StringBuilder();
			for (byte b : digestBytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException("Error calculating MD5 hash: " + e.getMessage(), e);
		}
	}
		// TODO: Calculate MD5 hash of file
		// 1. Open file input stream
		// 2. Create message digest
		// 3. Read file in chunks and update digest
		// 4. Convert digest to hex string
		// 5. Handle errors
//		throw new UnsupportedOperationException("MD5 hash calculation not implemented yet");
//	}
}
