package com.adanali.async.imageprocessor.controller;

import com.adanali.async.imageprocessor.handler.ImageHandler;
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
        System.out.println("Image Processing Server started on the address : "+httpServer.getAddress());
    }

    public void stop(){
        httpServer.stop(0);
        executorService.shutdown();
        System.out.println("Image Processing Server stopped.");
    }
}
