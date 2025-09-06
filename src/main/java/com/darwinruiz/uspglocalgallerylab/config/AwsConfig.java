package com.darwinruiz.uspglocalgallerylab.config;

public class AwsConfig {
    // ⚠️ Reemplazar credenciales antes de ejecutar
    public static final String ACCESS_KEY = "<TU_ACCESS_KEY>";
    public static final String SECRET_KEY = "<TU_SECRET_KEY>";
    public static final String REGION = "us-east-2";
    public static final String BUCKET = "uspg";      // deja el nombre de tu bucket
    public static final long PRESIGNED_MS = 5 * 60 * 1000; // 5 min
}
