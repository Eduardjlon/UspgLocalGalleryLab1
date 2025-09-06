package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.S3FileRepository;
import com.darwinruiz.uspglocalgallerylab.config.AwsConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebServlet("/list")
public class ListServlet extends HttpServlet {
    private S3FileRepository repo;

    @Override
    public void init() {
        repo = new S3FileRepository();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        int page = 1;
        int size = 12;

        try {
            page = Integer.parseInt(req.getParameter("page"));
            if (page < 1) page = 1;
        } catch (NumberFormatException ignored) {}

        try {
            size = Integer.parseInt(req.getParameter("size"));
            if (size < 1 || size > 100) size = 12;
        } catch (NumberFormatException ignored) {}

        // Listar objetos en S3 con extensiones válidas usando el método correcto
        List<String> allKeys = repo.listByExtensionsRecursive(
                "imagenes/",
                ".png", ".jpg", ".jpeg", ".gif", ".webp"
        );

        // Generar URLs pre-firmadas para cada objeto
        List<URL> urls = new ArrayList<>();
        for (String key : allKeys) {
            urls.add(repo.presignGetUrl(AwsConfig.BUCKET, key, AwsConfig.PRESIGNED_MS));
        }

        // Paginación
        int total = urls.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<URL> pageItems = (fromIndex < total) ? urls.subList(fromIndex, toIndex) : Collections.emptyList();

        // Setear atributos
        req.setAttribute("s3Images", pageItems);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);
        req.setAttribute("isEmpty", pageItems.isEmpty());

        req.getRequestDispatcher("/gallery.jsp").forward(req, resp);
    }

    @Override
    public void destroy() {
        if (repo != null) {
            try { repo.close(); } catch (Exception ignored) {}
        }
    }
}
