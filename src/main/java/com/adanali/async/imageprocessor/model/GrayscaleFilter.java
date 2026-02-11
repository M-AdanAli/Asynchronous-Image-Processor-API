package com.adanali.async.imageprocessor.model;

public class GrayscaleFilter implements ImageFilter{
    @Override
    public void apply(int[] pixels, int start, int length) {
        for (int i = 0; i < length; i++) {
            int index = start + i;
            int rgb = pixels[index];

            // Extract ARGB
            int a = (rgb >> 24) & 0xff;
            int r = (rgb >> 16) & 0xff;
            int g = (rgb >> 8) & 0xff;
            int b = rgb & 0xff;

            // Luminosity Method
            int gray = (int)(0.299 * r + 0.587 * g + 0.114 * b);

            // Overwrite the pixel directly
            pixels[index] = (a << 24) | (gray << 16) | (gray << 8) | gray;
        }
    }
}
