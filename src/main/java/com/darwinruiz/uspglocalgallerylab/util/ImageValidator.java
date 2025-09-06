package com.darwinruiz.uspglocalgallerylab.util;

import jakarta.servlet.http.Part;

import java.util.Set;

public class ImageValidator {
    public static final long MAX_BYTES = 3L * 1024 * 1024;
    public static final Set<String> ALLOWED_EXT = Set.of(".png", ".jpg", ".jpeg", ".gif", ".webp");

    public static boolean isValid(Part part, String fileName) {
        // Verificar tamaño
        if (part.getSize() <= 0 || part.getSize() > MAX_BYTES) {
            return false;
        }

        // Verificar contentType
        String contentType = part.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            return false;
        }

        // Verificar extensión (en minúsculas)
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        String ext = fileName.substring(fileName.lastIndexOf('.')).toLowerCase();
        return ALLOWED_EXT.contains(ext);
    }
}