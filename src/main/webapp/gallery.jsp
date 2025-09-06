<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <title>Galería S3 - USPG Lab</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        .thumb { object-fit: cover; height: 180px }
    </style>
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand" href="<%=request.getContextPath()%>/">USPG Lab</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMain">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div id="navMain" class="collapse navbar-collapse show">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="<%=request.getContextPath()%>/upload.jsp"><i class="bi bi-upload"></i> Subir</a></li>
                <li class="nav-item"><a class="nav-link active" href="#"><i class="bi bi-image"></i> Imágenes S3</a></li>
            </ul>
        </div>
    </div>
</nav>

<main class="container py-4">

    <%
        // Atributos desde ListServlet
        java.util.List<java.net.URL> s3Images = (java.util.List<java.net.URL>) request.getAttribute("s3Images");
        Integer pageNum = (Integer) request.getAttribute("page");
        Integer pageSize = (Integer) request.getAttribute("size");
        Integer total = (Integer) request.getAttribute("total");

        if (s3Images == null) s3Images = new java.util.ArrayList<>();
        if (pageNum == null) pageNum = 1;
        if (pageSize == null) pageSize = 12;
        if (total == null) total = s3Images.size();

        int totalPages = (int) Math.ceil(total / (double) pageSize);
        if (totalPages == 0) totalPages = 1;

        int prev = Math.max(1, pageNum - 1);
        int next = Math.min(totalPages, pageNum + 1);
    %>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="m-0">
            Imágenes S3 <small class="text-muted fs-6">(página <%=pageNum%>/<%=totalPages%>)</small>
        </h3>
        <div class="btn-group">
            <a class="btn btn-sm btn-outline-secondary" href="<%=request.getContextPath()%>/list?page=<%=prev%>&size=<%=pageSize%>">« Anterior</a>
            <a class="btn btn-sm btn-outline-secondary" href="<%=request.getContextPath()%>/list?page=<%=next%>&size=<%=pageSize%>">Siguiente »</a>
        </div>
    </div>

    <% if (s3Images.isEmpty()) { %>
    <div class="alert alert-warning">
        No hay imágenes aún. Sube algunas desde la pestaña <strong>Subir</strong>.
    </div>
    <% } else { %>
    <div class="row g-3">
        <% for (java.net.URL url : s3Images) {
            String fileName = url.getPath().substring(url.getPath().lastIndexOf('/') + 1);
        %>
        <div class="col-6 col-md-3">
            <div class="card shadow-sm">
                <img class="thumb card-img-top" src="<%=url.toString()%>" alt="Imagen <%=fileName%>">
                <div class="card-body small text-truncate"><%=fileName%></div>
                <div class="card-footer bg-white">
                    <form method="post" action="<%=request.getContextPath()%>/delete" class="d-inline">
                        <input type="hidden" name="path" value="<%=url.getPath().substring(1)%>">
                        <button class="btn btn-sm btn-outline-danger">
                            <i class="bi bi-trash"></i> Eliminar
                        </button>
                    </form>
                </div>
            </div>
        </div>
        <% } %>
    </div>
    <% } %>

</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
