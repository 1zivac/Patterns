package com.ordermanagement.patterns.creational.templatemethod;

import java.io.File;
import java.io.FileOutputStream;
import java.util.UUID;

// PATTERN: Template Method — saves to local disk
public class LocalDiskImageProcessor extends ImageProcessor {

    private final String uploadDir;

    public LocalDiskImageProcessor(String uploadDir) {
        this.uploadDir = uploadDir;
        new File(uploadDir).mkdirs();
    }

    @Override
    protected String save(byte[] data, String originalFilename) {
        String ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        String filename = UUID.randomUUID() + ext;
        File file = new File(uploadDir, filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save image to disk", e);
        }
        return "/uploads/" + filename;
    }
}
