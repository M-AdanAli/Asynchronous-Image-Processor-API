package com.adanali.async.imageprocessor.service;

import com.adanali.async.imageprocessor.model.ImageFilter;

import java.util.concurrent.RecursiveAction;

public class ForkJoinImageProcessingAction extends RecursiveAction {
    private final int[] pixels;
    private final int start;
    private final int length;
    private final ImageFilter filter;
    private static final int THRESHOLD = 50_000;

    public ForkJoinImageProcessingAction(int[] pixels, int start, int length, ImageFilter filter) {
        this.pixels = pixels;
        this.start = start;
        this.length = length;
        this.filter = filter;
    }

    @Override
    protected void compute() {
        if (length <= THRESHOLD) {
            // Base Case: Process directly
            filter.apply(pixels, start, length);
        } else {
            int mid = length / 2;

            ForkJoinImageProcessingAction left = new ForkJoinImageProcessingAction(pixels, start, mid, filter);
            ForkJoinImageProcessingAction right = new ForkJoinImageProcessingAction(pixels, start + mid, length - mid, filter);

            invokeAll(left, right);
        }
    }
}
