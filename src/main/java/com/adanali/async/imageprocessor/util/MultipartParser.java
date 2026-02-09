package com.adanali.async.imageprocessor.util;

import java.io.*;
import java.util.UUID;

public class MultipartParser {

    public static File saveMultipartFile(InputStream inputStream, String boundary, File parentDir) throws IOException {
        byte[] boundaryBytes = ("\r\n--"+boundary).getBytes();

        int bufferSize = Math.max(4096, boundaryBytes.length);
        PushbackInputStream pushbackStream = new PushbackInputStream(inputStream,bufferSize);

        String filename = null;
        String line;

        while ((line = readHeaderLine(pushbackStream)) != null){
            if (line.isBlank()){
                break;
            }
            if (line.toLowerCase().startsWith("content-disposition")) {
                filename = extractFilename(line);
            }
            if (line.toLowerCase().startsWith("content-type")) {
                String type = line.split(":")[1].trim().toLowerCase();
                if (!type.startsWith("image/")) {
                    throw new IOException("Invalid Content-Type: " + type + ". Only images are allowed.");
                }
            }
        }

        if (filename == null) {
            throw new IOException("'filename' parameter was missing in the request");
        }if (filename.trim().isEmpty()) {
            throw new IOException("No file was selected.");
        }if (!isImageExtension(filename)) {
            throw new IOException("Invalid file type: " + filename + ". Only images are allowed.");
        }

        String safeFilename = new File(filename).getName();
        String uniqueFileName = UUID.randomUUID()+" - "+safeFilename;
        File targetFile = new File(parentDir, uniqueFileName);

        try (FileOutputStream outputStream = new FileOutputStream(targetFile)) {
            int byteRead;
            while ((byteRead = pushbackStream.read()) != -1) {

                if (byteRead == boundaryBytes[0]) {
                    byte[] peekBuffer = new byte[boundaryBytes.length];
                    peekBuffer[0] = (byte) byteRead;

                    int bytesPeeked = pushbackStream.read(peekBuffer, 1, boundaryBytes.length - 1);

                    if (bytesPeeked != -1 && isMatch(peekBuffer, boundaryBytes)) {
                        break;
                    } else {
                        if (bytesPeeked != -1) {
                            pushbackStream.unread(peekBuffer, 1, bytesPeeked);
                        }
                        outputStream.write(byteRead);
                    }
                } else {
                    outputStream.write(byteRead);
                }
            }
        }

        return targetFile;
    }

    private static String readHeaderLine(PushbackInputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = stream.read()) != -1) {
            char c = (char) b;
            sb.append(c);
            // Check if line ends with \r\n
            if (sb.toString().endsWith("\r\n")) {
                // Return string without the \r\n
                return sb.substring(0, sb.length() - 2);
            }
        }
        return !sb.isEmpty() ? sb.toString() : null;
    }

    private static String extractFilename(String header) {
        String marker = "filename=";
        int start = header.indexOf(marker);
        if (start == -1) return null;

        String value = header.substring(start + marker.length());

        if (value.startsWith("\"")) {
            int end = value.indexOf("\"", 1);
            if (end != -1) {
                return value.substring(1, end);
            }
        } else {
            int end = value.indexOf(";");
            if (end != -1) {
                return value.substring(0, end);
            }
            return value;
        }
        return null;
    }

    private static boolean isMatch(byte[] source, byte[] target) {
        for (int i = 0; i < target.length; i++) {
            if (source[i] != target[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean isImageExtension(String filename) {
        String lower = filename.toLowerCase();
        return lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".gif") ||
                lower.endsWith(".bmp") ||
                lower.endsWith(".tiff") ||
                lower.endsWith(".tif") ||
                lower.endsWith(".webp") ||
                lower.endsWith(".heic") ||
                lower.endsWith(".heif") ||
                lower.endsWith(".svg");
    }
}
