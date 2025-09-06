package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.dto.UploadResult;
import com.darwinruiz.uspglocalgallerylab.repositories.S3FileRepository;
import com.darwinruiz.uspglocalgallerylab.services.ImageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/upload")
@MultipartConfig(
        fileSizeThreshold = 2 * 1024 * 1024,
        maxFileSize = 3L * 1024 * 1024,
        maxRequestSize = 30L * 1024 * 1024
)
public class UploadServlet extends HttpServlet {
    private ImageService service;
    private S3FileRepository s3Repo;

    @Override
    public void init() {
        // Inyectamos S3 como repositorio para que ImageService suba a S3
        s3Repo = new S3FileRepository();
        service = new ImageService(s3Repo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        try {
            req.setCharacterEncoding("UTF-8");
            // Método genérico del servicio (usa S3 por el repo inyectado)
            UploadResult r = service.uploadImages(req.getParts());
            resp.sendRedirect(req.getContextPath()
                    + "/upload.jsp?uploaded=" + r.uploaded + "&rejected=" + r.rejected);
        } catch (Exception e) {
            System.err.println("Error uploading files to S3: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/upload.jsp?error=upload_failed");
        }
    }

    @Override
    public void destroy() {
        if (s3Repo != null) {
            try { s3Repo.close(); } catch (Exception ignored) {}
        }
    }
}
