package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.S3FileRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/delete")
public class DeleteServlet extends HttpServlet {
    private S3FileRepository repo;
    private static final String PREFIX = "imagenes/";

    @Override
    public void init() {
        repo = new S3FileRepository();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rel = req.getParameter("path");

        // Validación básica + prefijo
        if (rel == null || rel.isBlank() || rel.contains("..") || !rel.startsWith(PREFIX)) {
            System.err.println("Intento de path inválido: " + rel);
            resp.sendError(400, "Path inválido");
            return;
        }

        try {
            boolean deleted = repo.delete(rel);
            if (!deleted) {
                System.err.println("Archivo no encontrado en S3: " + rel);
                resp.sendError(404, "Archivo no encontrado");
                return;
            }
        } catch (IOException e) {
            System.err.println("Error al borrar archivo en S3: " + rel + ", " + e.getMessage());
            resp.sendError(500, "Error al borrar archivo en S3");
            return;
        }

        // Redirigir preservando page/size
        String page = req.getParameter("page");
        String size = req.getParameter("size");
        StringBuilder redirectUrl = new StringBuilder(req.getContextPath() + "/list");
        if (page != null || size != null) {
            redirectUrl.append("?");
            if (page != null) redirectUrl.append("page=").append(page).append("&");
            if (size != null) redirectUrl.append("size=").append(size);
            // Limpieza de posibles & sobrantes
            String url = redirectUrl.toString().replace("?&", "?").replace("&&", "&");
            if (url.endsWith("&") || url.endsWith("?")) url = url.substring(0, url.length() - 1);
            resp.sendRedirect(url);
        } else {
            resp.sendRedirect(redirectUrl.toString());
        }
    }

    @Override
    public void destroy() {
        if (repo != null) {
            try { repo.close(); } catch (Exception ignored) {}
        }
    }
}
