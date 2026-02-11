package com.adanali.async.imageprocessor.controller;

import com.adanali.async.imageprocessor.handler.ImageHandler;
import com.adanali.async.imageprocessor.service.ImageProcessingService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageController {
    private final HttpServer httpServer;
    private final ExecutorService executorService;

    public ImageController(int port) throws IOException {
        this.httpServer = HttpServer.create(new InetSocketAddress(port),0);
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        httpServer.setExecutor(executorService);
        this.httpServer.createContext("/image", new ImageHandler());
    }

    public void start(){
        httpServer.start();
        System.out.println("DiviPix Server started on the port : "+httpServer.getAddress().getPort());
    }

    public void stop(){
        httpServer.stop(1);
        executorService.shutdown();
        ImageProcessingService.INSTANCE.shutdown();
        System.out.println("DiviPix Server stopped.");
    }
}
