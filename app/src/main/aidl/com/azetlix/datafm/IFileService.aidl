package com.azetlix.datafm;

interface IFileService {
    void destroy() = 16777114;
    String[] list(String path) = 1;
    boolean copy(String src, String dstDir) = 2;
    boolean move(String src, String dstDir) = 3;
    boolean delete(String path) = 4;
    boolean mkdir(String path) = 5;
}
