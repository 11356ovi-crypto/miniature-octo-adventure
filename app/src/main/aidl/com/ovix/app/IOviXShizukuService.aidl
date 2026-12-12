package com.ovix.app;

interface IOviXShizukuService {
    String getForegroundPackage() = 1;
    void destroy() = 2;
}