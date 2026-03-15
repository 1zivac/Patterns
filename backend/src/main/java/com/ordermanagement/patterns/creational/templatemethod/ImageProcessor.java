package com.ordermanagement.patterns.creational.templatemethod;

import java.io.InputStream;

// PATTERN: Template Method — defines image processing pipeline
public abstract class ImageProcessor {

    // Template method — fixed algorithm
    public final String process(InputStream imageData, String originalFilename) {
        validate(originalFilename);
        byte[] data = readBytes(imageData);
        byte[] processed = transform(data);
        return save(processed, originalFilename);
    }

    protected void validate(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }
        String lower = filename.toLowerCase();
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg")
                && !lower.endsWith(".png") && !lower.endsWith(".webp")) {
            throw new IllegalArgumentException("Only JPG, PNG, WEBP images allowed");
        }
    }

    protected byte[] readBytes(InputStream is) {
        try {
            return is.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read image data", e);
        }
    }

    // Hook — subclasses can override to transform (resize, compress, etc.)
    protected byte[] transform(byte[] data) {
        return data; // default: no transformation
    }

    // Abstract — subclasses define WHERE to save
    protected abstract String save(byte[] data, String originalFilename);
}
