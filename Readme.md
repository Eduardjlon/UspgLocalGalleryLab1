# UspgLocalGalleryLab – Galería de Imágenes con Amazon S3

## Grupo

- Daniela Lopez
- Andrea Lopez
- Juan Pirir
- Luis Franco
- Jonathan Jolón

---

## Descripción del Proyecto

Este proyecto extiende la galería local de imágenes para que las imágenes se almacenen y sirvan desde **Amazon S3**, manteniendo el flujo:

**Subir → Listar → Visualizar → Eliminar**

Se utilizan **pre-signed URLs** para mostrar las imágenes sin exponer las credenciales ni habilitar acceso público al bucket.

---

## Requisitos Funcionales

1. Subir imágenes a S3 (múltiples archivos a la vez).
2. Guardar bajo un prefijo por fecha: `imagenes/yyyy/MM/dd/archivo.ext`.
3. Listar las imágenes existentes en S3 (prefijo `imagenes/`) y mostrar miniaturas en la galería.
4. Visualizar cada imagen usando URLs prefirmadas con expiración de 5 minutos.
5. Validaciones:
    - Extensiones válidas: `png`, `jpg`, `jpeg`, `gif`, `webp`.
    - Content-Type: `image/*`.
    - Tamaño máximo: 3 MB.

---

## Configuración de AWS

En `AwsConfig.java` se definen las credenciales y bucket que utiliza la aplicación:

```java
public class AwsConfig {
    public static final String ACCESS_KEY = "<TU_ACCESS_KEY>";
    public static final String SECRET_KEY = "<TU_SECRET_KEY>";
    public static final String REGION = "us-east-2";
    public static final String BUCKET = "uspg";
    public static final long PRESIGNED_MS = 5 * 60 * 1000; // 5 min
}
