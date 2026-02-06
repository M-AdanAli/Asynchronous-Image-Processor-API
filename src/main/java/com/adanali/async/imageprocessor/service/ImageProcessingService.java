package com.adanali.async.imageprocessor.service;

import java.io.File;
import java.util.UUID;

public enum ImageProcessingService {
    INSTANCE;

    public String offerImage(File image){
        return UUID.randomUUID().toString();
    }
}
