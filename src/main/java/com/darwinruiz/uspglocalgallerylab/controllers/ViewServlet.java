package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.S3FileRepository;
import com.darwinruiz.uspglocalgallerylab.config.AwsConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URL;

@WebServlet("/view")
public class ViewServlet extends HttpServlet {
    private S3FileRepository repo;

    @Override
    public void init() {
        repo = new S3FileRepository();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rel = req.getParameter("path");
        if (rel == null || rel.isBlank() || rel.contains("..") || !rel.startsWith("imagenes/")) {
            System.err.println("Invalid path attempt: " + rel);
            resp.sendError(400, "path inválido");
            return;
        }

        try {
            // Generar URL prefirmada
            URL presignedUrl = repo.presignGetUrl(AwsConfig.BUCKET, rel, AwsConfig.PRESIGNED_MS);
            // Redirigir al cliente a S3
            resp.sendRedirect(presignedUrl.toString());
        } catch (Exception e) {
            System.err.println("Error generating presigned URL for: " + rel + ", " + e.getMessage());
            resp.sendError(500, "Error al generar URL de la imagen");
        }
    }

    @Override
    public void destroy() {
        if (repo != null) {
            try { repo.close(); } catch (Exception ignored) {}
        }
    }
}
