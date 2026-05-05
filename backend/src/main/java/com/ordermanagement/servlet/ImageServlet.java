package com.ordermanagement.servlet;

import com.ordermanagement.patterns.creational.templatemethod.LocalDiskImageProcessor;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

@MultipartConfig(maxFileSize = 5 * 1024 * 1024) // 5MB max
public class ImageServlet extends BaseServlet {

    private static final String UPLOAD_DIR = System.getenv("UPLOAD_DIR") != null
            ? System.getenv("UPLOAD_DIR") : "./uploads";

    private final LocalDiskImageProcessor processor = new LocalDiskImageProcessor(UPLOAD_DIR);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Part filePart = req.getPart("file");
            if (filePart == null) {
                sendError(res, 400, "No file provided");
                return;
            }
            String filename = getFilename(filePart);
            String url = processor.process(filePart.getInputStream(), filename);
            sendJson(res, HttpServletResponse.SC_CREATED, Map.of("url", url));
        } catch (IllegalArgumentException e) {
            sendError(res, 400, e.getMessage());
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            sendError(res, 400, "Filename required");
            return;
        }
        String filename = pathInfo.substring(1);
        File file = new File(UPLOAD_DIR, filename);
        if (!file.exists() || !file.getCanonicalPath().startsWith(new File(UPLOAD_DIR).getCanonicalPath())) {
            sendError(res, 404, "File not found");
            return;
        }
        String contentType = filename.endsWith(".png") ? "image/png"
                : filename.endsWith(".webp") ? "image/webp" : "image/jpeg";
        res.setContentType(contentType);
        res.setContentLength((int) file.length());
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream out = res.getOutputStream()) {
            fis.transferTo(out);
        }
    }

    private String getFilename(Part part) {
        String cd = part.getHeader("content-disposition");
        if (cd != null) {
            for (String token : cd.split(";")) {
                token = token.trim();
                if (token.startsWith("filename")) {
                    return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                }
            }
        }
        return "upload.jpg";
    }
}
