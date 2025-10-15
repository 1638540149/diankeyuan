package com.wy.dataplayback.controller;

import com.wy.dataplayback.constant.ResultStatus;
import com.wy.dataplayback.entity.Result;
import com.wy.dataplayback.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * @Title: FileController
 * @Author 王禹
 * @Package com.wy.dataplayback.controller
 * @Date 2025/1/4 12:45
 * @description:
 */
@Slf4j
@Controller
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @RequestMapping(value = "/uploads", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> uploads(
            @RequestParam("file") MultipartFile file,
            @RequestParam("fileName") String fileName,
            @RequestParam("index") Integer index,
            @RequestParam("totalChunks") Integer totalChunks
    ) {
        try {
            // 保存分片
            fileService.saveChunk(file, fileName, index, totalChunks);

            //检查是否所有分片上传完毕
            if (index == totalChunks - 1) {
                // 合并分片
                fileService.mergeChunks(fileName, totalChunks);
                return Result.ok("finish");
            }else {
                return Result.ok();
            }
        } catch (IOException e) {
            log.error("上传文件失败", e);
            return Result.error(ResultStatus.FAIL);
        }
    }
}
