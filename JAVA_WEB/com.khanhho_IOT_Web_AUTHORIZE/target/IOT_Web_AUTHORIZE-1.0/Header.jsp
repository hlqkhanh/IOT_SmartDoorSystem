<%-- 
    Document   : Header
    Created on : Jun 26, 2025, 10:32:59 PM
    Author     : khanhho
--%>

<%@page import="entity.User"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!-- HEADER START -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
<link rel="stylesheet" href="https://cdn-uicons.flaticon.com/uicons-regular-rounded/css/uicons-regular-rounded.css">
<!-- Bootstrap Bundle with Popper.js (bắt buộc cho dropdown) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-ENjdO4Dr2bkBIFxQpeo5X9GC7oP4ylp4CkzQkzEEXJc+oYjEN5bHbn9uFSmL5x3U"
crossorigin="anonymous"></script>

<link rel="stylesheet" href="header/style.css"/>

<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">

<!-- Thanh điều hướng gộp icon vào giữa -->
<nav class="navbar navbar-expand-lg navbar-light bg-white shadow-sm px-4 sticky-top" style="height: 80px;">
    <div class="container-fluid d-flex justify-content-between align-items-center w-100">
        <a href="Home" target="target">
            <img src="image/iotlogo.png" style="width: 130px; height: 80px">
        </a>


        <%
            String uri = request.getRequestURI();
        %>

        <div class="menu">
            <a href="Home"
               class="btn btn-link text-dark fs-2 <%= uri.contains("Home") ? "active" : ""%>">
                <i class="fi fi-rr-home"></i>
            </a>

            <a href="Fingerprint"
               class="btn btn-link text-dark fs-2 <%= uri.contains("Fingerprint") ? "active" : ""%>">
                <i class="fi fi-rr-fingerprint"></i>
            </a>

            <a href="FaceID"
               class="btn btn-link text-dark fs-5 <%= uri.contains("FaceID") ? "active" : ""%>">
                <img src="image/face-id.png" alt="Face ID" style="width: 45px; height: 45px;">
            </a>

            <a href="Password"
               class="btn btn-link text-dark fs-5 <%= uri.contains("Password") ? "active" : ""%>">
                <img src="image/password.png" alt="Password" style="width: 45px; height: 45px; margin-top: -10px">
            </a>

            <a href="Feature"
               class="btn btn-link text-dark fs-5 <%= uri.contains("Feature") ? "active" : ""%>">
                <img src="image/feature.png" alt="Feature" style="width: 33px; height: 33px;">
            </a>
        </div>

        <%
            User user = (User) session.getAttribute("user");
            if (user == null) {
        %>
        <a href="Login" class="btn btn-warning text-white">Đăng nhập</a>
        <%
        } else {
        %>
        <div class="user-dropdown">
            <a class="btn btn-warning text-white user-dropdown-toggle" href="#" role="button" id="userDropdownToggle" data-bs-toggle="dropdown" aria-expanded="false">
                <i class="bi bi-person-fill" style="margin-left: -6px; margin-right: 5px"></i><%= user.getUsername()%><i class="bi bi-caret-down-fill" style="margin-left: 10px"></i>
            </a>
            <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="userDropdownToggle">
                <li>
                    <a class="dropdown-item d-flex align-items-center" href="Profile">
                        <i class="bi bi-person-badge me-2 fs-5"></i>
                        Hồ sơ
                    </a>
                </li>
                <li><hr class="dropdown-divider"></li>
                <li>
                    <a class="dropdown-item d-flex align-items-center text-danger" href="Login">
                        <i class="bi bi-box-arrow-right me-2 fs-5"></i>
                        Đăng xuất
                    </a>
                </li>
            </ul>
        </div>
        <%
            }
        %>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

</nav>
<!-- HEADER END -->
