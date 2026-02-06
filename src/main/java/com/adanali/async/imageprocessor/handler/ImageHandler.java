package com.adanali.async.imageprocessor.handler;

import com.adanali.async.imageprocessor.service.ImageProcessingService;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class ImageHandler implements HttpHandler {
    private final File tempDirectory;

    public ImageHandler(){
        this.tempDirectory = new File(System.getProperty("java.io.tmpdir") + File.separator + "divipix-uploads");
        if (!tempDirectory.exists()){
            tempDirectory.mkdir();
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
        System.out.println("Received POST Request");

        String tempFileName = UUID.randomUUID().toString() + ".jpg";
        File targetFile = new File(tempDirectory, tempFileName);

        try (InputStream is = exchange.getRequestBody()) {
            Files.copy(is, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        String code = ImageProcessingService.INSTANCE.offerImage(targetFile);

        String response = "{ \"code\": \"" + code + "\" }";
        sendResponse(exchange, 202, response);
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
