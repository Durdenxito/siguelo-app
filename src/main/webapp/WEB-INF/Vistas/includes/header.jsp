<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<nav class="navbar navbar-expand-lg navbar-courier sticky-top">
    <div class="container">
        <a class="navbar-brand d-flex align-items-center" href="${pageContext.request.contextPath}/">
            <img src="${pageContext.request.contextPath}/resources/images/logo.png" 
                 alt="Logo GoodFellas" 
                 height="40" 
                 class="d-inline-block align-text-top me-2">

            <span class="brand-text">GoodFellas</span>
        </a>
        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav ms-auto align-items-center">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/">Inicio</a></li>
                <li class="nav-item ms-lg-3">
                    <a href="${pageContext.request.contextPath}/usuario/login" class="btn btn-login-courier text-decoration-none">
                        ¿Eres de Goodfellas?
                    </a>
                </li>
            </ul>
        </div>
    </div>
</nav>