package com.wy.dataplayback.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * @Title: FileService
 * @Author 王禹
 * @Package com.wy.dataplayback.service
 * @Date 2025/1/4 12:53
 * @description:
 */
public interface FileService {
    void saveChunk(MultipartFile file, String fileName, Integer index, Integer totalChunks) throws IOException;

    void mergeChunks(String fileName, Integer totalChunks) throws IOException;
}
