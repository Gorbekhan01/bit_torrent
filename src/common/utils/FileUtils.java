package common.utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class FileUtils {

	public static Map<String, String> listFilesInFolder(String folderPath) {

		HashMap<String, String> fileHashMap = new HashMap<>();
		File folder = new File(folderPath);

		if (!folder.isDirectory()) {
			throw new IllegalArgumentException("invalid folderPath");
		}

		File[] files = folder.listFiles();
		if (files != null) {
			for (File file : files) {
				if (file.isFile()) {
					String hash;
					try {
						hash = MD5Hash.HashFile(file.getAbsolutePath());
					} catch (Exception e) {
						hash = "ERROR";
					}
					fileHashMap.put(file.getName(), hash);
				}
			}
		}
		return fileHashMap;

		// TODO: List files in folder
		// 1. Create folder object
		// 2. Get list of files
		// 3. Calculate MD5 hash for each file
		// 4. Return map of filename to hash
//		throw new UnsupportedOperationException("List files in folder not implemented yet");
	}

	public static String getSortedFileList(Map<String, String> files) {
		if (files == null || files.isEmpty()) {
			return "";
		}

		String[] fileNames = files.keySet().toArray(new String[0]);
		java.util.Arrays.sort(fileNames);

		StringBuilder sb = new StringBuilder();
		for (String name : fileNames) {
			sb.append(name).append(" ").append(files.get(name)).append("\n");
		}

        return sb.toString().trim();

		// TODO: Get sorted file list
		// 1. Check if files map is empty
		// 2. Sort file names
		// 3. Create formatted string with names and hashes
//		throw new UnsupportedOperationException("Get sorted file list not implemented yet");
	}
}
