package com.darwinruiz.uspglocalgallerylab.util;

import java.nio.file.Paths;
import java.time.LocalDate;

public class NamePolicy {
    public static String normalize(String original) {
        if (original == null || original.isEmpty()) {
            return "";
        }
        // Tomar solo el nombre base (sin ruta)
        String baseName = Paths.get(original).getFileName().toString();

        // A minúsculas
        baseName = baseName.toLowerCase();

        // Reemplazar espacios por guiones
        baseName = baseName.replace(' ', '-');

        // Remover caracteres no permitidos (mantener solo a-z0-9._-)
        baseName = baseName.replaceAll("[^a-z0-9._-]", "");

        // Limitar a 80 caracteres, conservando extensión
        if (baseName.length() > 80) {
            int dotIndex = baseName.lastIndexOf('.');
            if (dotIndex > 0) {
                String nameWithoutExt = baseName.substring(0, dotIndex);
                String ext = baseName.substring(dotIndex);
                nameWithoutExt = nameWithoutExt.substring(0, Math.min(nameWithoutExt.length(), 80 - ext.length()));
                baseName = nameWithoutExt + ext;
            } else {
                baseName = baseName.substring(0, 80);
            }
        }

        return baseName;
    }

    /** subcarpeta por fecha: "imagenes/yyyy/MM/dd" */
    public static String datedSubdir(LocalDate d) {
        return String.format("imagenes/%04d/%02d/%02d", d.getYear(), d.getMonthValue(), d.getDayOfMonth());
    }
}