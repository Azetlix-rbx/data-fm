package com.azetlix.datafm;

interface IFileService {
    String[] list(String path);
    boolean copy(String src, String dstDir);
    boolean move(String src, String dstDir);
    boolean delete(String path);
    boolean mkdir(String path);
    void destroy() = 16777114;
}
