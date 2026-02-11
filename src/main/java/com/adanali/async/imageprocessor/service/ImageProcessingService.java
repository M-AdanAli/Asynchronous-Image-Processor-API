package com.adanali.async.imageprocessor.service;

import com.adanali.async.imageprocessor.model.GrayscaleFilter;
import com.adanali.async.imageprocessor.model.ImageFilter;
import com.adanali.async.imageprocessor.model.ImageRequest;
import com.adanali.async.imageprocessor.model.ProcessingStatus;
import com.adanali.async.imageprocessor.util.FilesUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.Graphics2D;
import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.*;

public enum ImageProcessingService {
    INSTANCE;

    private final ConcurrentHashMap<String,ImageRequest> requestStorage;
    private final ExecutorService processManager;
    private final ForkJoinPool processExecutor;

    ImageProcessingService(){
        requestStorage = new ConcurrentHashMap<>();
        processManager = Executors.newFixedThreadPool(4);
        processExecutor = ForkJoinPool.commonPool();
    }

    public void offerImage(File originalImage, String imageId){
        ImageRequest imageRequest = new ImageRequest(imageId,originalImage);
        requestStorage.put(imageRequest.getRequestId(),imageRequest);

        processManager.submit(()-> processImage(imageRequest));
    }

    public Optional<ImageRequest> getImageRequest(String imageId){
        return Optional.ofNullable(requestStorage.get(imageId));
    }

    private void processImage(ImageRequest imageRequest) {
        try {
            imageRequest.setStatus(ProcessingStatus.PROCESSING);

            BufferedImage rawImage = ImageIO.read(imageRequest.getOriginalFile());
            if (rawImage == null) throw new IOException("Cannot decode image");

            BufferedImage workImage = new BufferedImage(
                    rawImage.getWidth(),
                    rawImage.getHeight(),
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = workImage.createGraphics();
            g.drawImage(rawImage, 0, 0, null);
            g.dispose();

            int[] pixels = ((DataBufferInt) workImage.getRaster().getDataBuffer()).getData();

            ImageFilter filter = new GrayscaleFilter();
            ForkJoinImageProcessingAction task = new ForkJoinImageProcessingAction(pixels, 0, pixels.length, filter);
            processExecutor.invoke(task);

            File originalFile = imageRequest.getOriginalFile();
            File outputFile = FilesUtil.addSuffixToFileName(originalFile, "_processed");
            String format = FilesUtil.getExtension(originalFile);
            BufferedImage imageToSave = workImage;

            if (format.equalsIgnoreCase("jpg") || format.equalsIgnoreCase("jpeg")) {
                BufferedImage rgbImage = new BufferedImage(
                        workImage.getWidth(),
                        workImage.getHeight(),
                        BufferedImage.TYPE_INT_RGB
                );
                Graphics2D g1 = rgbImage.createGraphics();
                g1.drawImage(workImage, 0, 0, java.awt.Color.WHITE, null);
                g1.dispose();

                imageToSave = rgbImage;
            }

            boolean success = ImageIO.write(imageToSave, format, outputFile);

            if (!success) {
                throw new IOException("ImageIO failed to write format: " + format);
            }

            if (!outputFile.exists()) {
                throw new IOException("File was not created on disk.");
            }

            imageRequest.setProcessedFile(outputFile);
            imageRequest.setStatus(ProcessingStatus.COMPLETED);

        } catch (Exception e) {
            e.printStackTrace();
            imageRequest.setStatus(ProcessingStatus.FAILED);
            imageRequest.setErrorMessage(e.getMessage());
        }
    }

    public void shutdown() {
        System.out.println("Shutting down ProcessingService...");

        processManager.shutdown();

        try {
            if (!processManager.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("Forcing shutdown of background jobs...");
                processManager.shutdownNow(); // Cancel currently running tasks
            }
        } catch (InterruptedException e) {
            processManager.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("ProcessingService stopped.");
    }
}
