package com.adanali.async.imageprocessor.model;

public interface ImageFilter {
    void apply(int[] pixels, int start, int length);
}
