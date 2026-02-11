package com.adanali.async.imageprocessor.model;

import java.io.File;
import java.time.LocalDateTime;

public class ImageRequest {
    private final String requestId;
    private final File originalImage;
    private final LocalDateTime createdTime;
    private LocalDateTime completedTime;
    private File processedImage;
    private volatile ProcessingStatus status;
    private String errorMessage;

    public ImageRequest(String requestId, File originalImage) {
        this.requestId = requestId;
        this.originalImage = originalImage;
        this.status = ProcessingStatus.PENDING;
        this.createdTime = LocalDateTime.now();
    }

    public String getRequestId() { return requestId; }
    public File getOriginalFile() { return originalImage; }

    public File getProcessedFile() { return processedImage; }
    public void setProcessedFile(File processedFile) { this.processedImage = processedFile; }

    public ProcessingStatus getStatus() { return status; }
    public void setStatus(ProcessingStatus status) {
        this.status = status;
        if (status == ProcessingStatus.COMPLETED || status == ProcessingStatus.FAILED) {
            this.completedTime = LocalDateTime.now();
        }
    }

    public LocalDateTime getCreatedTime() { return createdTime; }

    public LocalDateTime getCompletedTime() {return completedTime;}

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
