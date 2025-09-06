package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.S3FileRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/test-s3")
public class TestS3Servlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try (S3FileRepository repo = new S3FileRepository()) {
            repo.validateCredentials(); // valida el acceso al bucket
            resp.getWriter().println("✅ Credenciales correctas y bucket accesible");
        } catch (Exception e) {
            resp.getWriter().println("❌ Error al validar S3: " + e.getMessage());
        }
    }
}
