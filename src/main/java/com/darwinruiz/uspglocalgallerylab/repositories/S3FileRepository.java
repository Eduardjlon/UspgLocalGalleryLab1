package com.darwinruiz.uspglocalgallerylab.repositories;

import com.darwinruiz.uspglocalgallerylab.config.AwsConfig;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class S3FileRepository implements IFileRepository, AutoCloseable {

    private final S3Client s3;
    private final S3Presigner presigner;

    public S3FileRepository() {
        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(
                AwsConfig.ACCESS_KEY,
                AwsConfig.SECRET_KEY
        );

        this.s3 = S3Client.builder()
                .region(Region.of(AwsConfig.REGION))
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();

        this.presigner = S3Presigner.builder()
                .region(Region.of(AwsConfig.REGION))
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();
    }

    // Guardar en S3
    @Override
    public String save(String subdir, String fileName, InputStream in) throws IOException {
        String key = (subdir == null || subdir.isBlank())
                ? fileName
                : subdir + "/" + fileName;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(AwsConfig.BUCKET)
                .key(key)
                .contentType("image/*")
                .build();

        s3.putObject(request, RequestBody.fromInputStream(in, in.available()));
        return key;
    }

    // Leer un archivo desde S3
    @Override
    public InputStream read(String relativePath) {
        GetObjectRequest req = GetObjectRequest.builder()
                .bucket(AwsConfig.BUCKET)
                .key(relativePath)
                .build();

        ResponseInputStream<GetObjectResponse> obj = s3.getObject(req);
        return obj;
    }

    // Listar archivos filtrando por extensiones
    @Override
    public List<String> listByExtensionsRecursive(String subdir, String... exts) {
        List<String> keys = new ArrayList<>();
        ListObjectsV2Request listReq = ListObjectsV2Request.builder()
                .bucket(AwsConfig.BUCKET)
                .prefix(subdir == null ? "" : subdir)
                .build();

        ListObjectsV2Response res = s3.listObjectsV2(listReq);

        for (S3Object obj : res.contents()) {
            String lower = obj.key().toLowerCase();
            if (Arrays.stream(exts).anyMatch(lower::endsWith)) {
                keys.add(obj.key());
            }
        }

        return keys;
    }

    // Implementación correcta de baseDir()
    @Override
    public Path baseDir() {
        return Path.of(""); // Puedes poner un subdirectorio base si quieres
    }

    // Nuevo método: listar keys retornando List<String>
    public List<String> listKeys(String bucketName, String prefix) {
        List<String> keys = new ArrayList<>();
        ListObjectsV2Request listReq = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(prefix == null ? "" : prefix)
                .build();

        ListObjectsV2Response res = s3.listObjectsV2(listReq);
        for (S3Object obj : res.contents()) {
            keys.add(obj.key());
        }
        return keys;
    }

    // Eliminar de S3
    @Override
    public boolean delete(String relativePath) {
        DeleteObjectRequest req = DeleteObjectRequest.builder()
                .bucket(AwsConfig.BUCKET)
                .key(relativePath)
                .build();

        s3.deleteObject(req);
        return true;
    }

    // Generar URL pre-firmada
    public URL presignGetUrl(String bucket, String key, long ttlMillis) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getObjectRequest)
                .signatureDuration(Duration.ofMillis(ttlMillis))
                .build();

        return presigner.presignGetObject(presignRequest).url();
    }

    // Método para validar credenciales y acceso al bucket
    public void validateCredentials() throws IOException {
        try {
            ListObjectsV2Request req = ListObjectsV2Request.builder()
                    .bucket(AwsConfig.BUCKET)
                    .maxKeys(1)
                    .build();
            s3.listObjectsV2(req);
            System.out.println("✅ Credenciales S3 correctas y bucket accesible");
        } catch (S3Exception e) {
            throw new IOException("❌ Error en credenciales o permisos S3: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    // Cerrar recursos
    @Override
    public void close() {
        s3.close();
        presigner.close();
    }
}
