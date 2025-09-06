package com.darwinruiz.uspglocalgallerylab.services;

import com.darwinruiz.uspglocalgallerylab.dto.UploadResult;
import com.darwinruiz.uspglocalgallerylab.repositories.IFileRepository;
import com.darwinruiz.uspglocalgallerylab.util.ImageValidator;
import com.darwinruiz.uspglocalgallerylab.util.NamePolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Part;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class ImageService {
    private final IFileRepository repo;
    private static final long MAX_SIZE = 3L * 1024 * 1024; // 3 MB

    public ImageService(IFileRepository repo) {
        this.repo = repo;
    }

    /**
     * Sube imágenes usando el repositorio configurado (Local o S3)
     * aplicando validaciones de extensión, MIME y tamaño.
     */
    public UploadResult uploadImages(Collection<Part> parts) throws IOException, ServletException {
        int ok = 0, bad = 0;
        List<String> saved = new ArrayList<>();
        String subdir = NamePolicy.datedSubdir(LocalDate.now()); // yyyy/MM/dd

        for (Part p : parts) {
            if (!"file".equals(p.getName()) || p.getSize() == 0) continue;

            String submitted = p.getSubmittedFileName();
            if (submitted == null || submitted.isEmpty()) {
                bad++;
                continue;
            }

            if (p.getSize() > MAX_SIZE) {
                System.err.println("File too large: " + submitted + " (" + p.getSize() + " bytes)");
                bad++;
                continue;
            }

            String fileName = NamePolicy.normalize(submitted);

            if (ImageValidator.isValid(p, fileName)) {
                try (InputStream in = p.getInputStream()) {
                    // Leer todos los bytes para que S3 reciba tamaño correcto
                    byte[] bytes = in.readAllBytes();
                    ByteArrayInputStream safeStream = new ByteArrayInputStream(bytes);

                    // Generar UUID para evitar colisiones
                    String uuid = UUID.randomUUID().toString();
                    String s3Key = subdir + "/" + uuid + "_" + fileName;

                    // Guardar usando repo (Local o S3)
                    String savedPath = repo.save(null, s3Key, safeStream);
                    saved.add(savedPath);
                    ok++;
                } catch (IOException e) {
                    System.err.println("Error saving file: " + fileName + ", " + e.getMessage());
                    bad++;
                }
            } else {
                System.err.println("Invalid file: " + fileName);
                bad++;
            }
        }

        return new UploadResult(ok, bad, saved);
    }
}
