package com.adanali.async.imageprocessor.handler;

import com.adanali.async.imageprocessor.service.ImageProcessingService;
import com.adanali.async.imageprocessor.util.MultipartParser;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ImageHandler implements HttpHandler {
    private File tempDirectory;

    public ImageHandler(){
        Path tempPath = Paths.get(System.getProperty("java.io.tmpdir"), "DiviPix-uploads");
        try {
            if (Files.notExists(tempPath)) {
                Files.createDirectories(tempPath);
            }
            this.tempDirectory = tempPath.toFile();
        } catch (IOException e) {
            this.tempDirectory = new File(System.getProperty("java.io.tmpdir"));
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Headers responseHeaders = exchange.getResponseHeaders();
        responseHeaders.add("Access-Control-Allow-Origin","*");
        responseHeaders.add("Access-Control-Allow-Methods", "GET, POST");

        String method = exchange.getRequestMethod();

        if ("POST".equalsIgnoreCase(method)) {
            handlePost(exchange);
        } else if ("GET".equalsIgnoreCase(method)) {
            handleGet(exchange);
        }else {
            sendResponse(exchange, 405, "Method Not Allowed");
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {

        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");

        if (contentType == null || !contentType.startsWith("multipart/form-data") || !contentType.contains("boundary=")){
            sendResponse(exchange,400,"Missing Multipart Boundary");
            return;
        }

        String boundary = contentType.substring(contentType.indexOf("boundary=") + 9);

        if (boundary.startsWith("\"") && boundary.endsWith("\"")) {
            boundary = boundary.substring(1, boundary.length() - 1);
        }
        try {
            File targetFile = MultipartParser.saveMultipartFile(exchange.getRequestBody(),boundary,tempDirectory);

            BufferedImage image = ImageIO.read(targetFile);
            if (image == null) {
                targetFile.delete(); // Delete fake files
                sendResponse(exchange, 400, "Invalid file format. Please upload an image.");
                return;
            }

            String code = ImageProcessingService.INSTANCE.offerImage(targetFile);

            String response = "{ \"code\": \"" + code + "\" }";
            sendResponse(exchange, 202, response);
        } catch (IOException e) {
            sendResponse(exchange,400,e.getMessage());
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        System.out.println("Received GET Request");
        String query = exchange.getRequestURI().getQuery();

        if (query != null && query.contains("code=")) {
            String code = query.split("=")[1];
            System.out.println("Checking status for code: " + code);

            sendResponse(exchange, 200, "Status: Checking code " + code);
        } else {
            sendResponse(exchange, 400, "Missing 'code' parameter.");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.sendResponseHeaders(statusCode, response.length());
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}
