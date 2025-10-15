package com.wy.dataplayback.service.impl;

import com.wy.dataplayback.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

/**
 * @Title: FileServiceImpl
 * @Author 王禹
 * @Package com.wy.dataplayback.service.impl
 * @Date 2025/1/4 12:53
 * @description:
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${filePath}")
    private String filePath;

    @Override
    public void saveChunk(MultipartFile file, String fileName, Integer index, Integer totalChunks) throws IOException {
        // 创建分片存储路径
        File chunkDir = new File(filePath + "/chunks/" + fileName.substring(0, fileName.lastIndexOf(".")));
        // 如果分片目录不存在，则创建
        if (!chunkDir.exists()) {
            chunkDir.mkdirs();
        }
        // 存储分片
        File chukFile = new File(chunkDir, "chunk_" + index);
        file.transferTo(chukFile);
    }

    @Override
    public void mergeChunks(String fileName, Integer totalChunks) throws IOException {
        File chunkDir = new File(filePath + "/chunks/" + fileName.substring(0, fileName.lastIndexOf(".")));
        File finalFile = new File(filePath + "/" + fileName);

        BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(finalFile));
        // 按照索引顺序读取分片
        for (int i = 0; i < totalChunks; i++) {
            File chunkFile = new File(chunkDir, "chunk_" + i);
            BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(chunkFile));
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            // 每写完一个文件就flush一次
            outputStream.flush();
            inputStream.close();
            // 删除分片
            chunkFile.delete();
        }
        // 关闭输出流
        outputStream.close();
        // 删除临时存储分片的文件夹
        chunkDir.delete();

        log.info("文件上传完成：" + finalFile.getAbsolutePath());
    }
}
