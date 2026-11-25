package com.cbec.controller;

import com.cbec.common.BizException;
import com.cbec.common.LoginUser;
import com.cbec.common.Result;
import com.cbec.entity.SysFile;
import com.cbec.mapper.SysFileMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 通用文件上传：落盘到项目根 uploads/<bizType>/，返回可直接访问的 /uploads 相对路径
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final Set<String> ALLOWED = new HashSet<>(
            Arrays.asList("jpg", "jpeg", "png", "webp", "gif", "pdf", "doc", "docx", "xls", "xlsx"));

    @Value("${app.upload-path}")
    private String uploadPath;

    @Resource
    private SysFileMapper fileMapper;

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value = "bizType", defaultValue = "common") String bizType)
            throws Exception {
        if (file == null || file.isEmpty()) {
            throw BizException.badRequest("请选择要上传的文件");
        }
        String origin = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = origin.contains(".") ? origin.substring(origin.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) {
            throw BizException.badRequest("不支持的文件类型：" + ext);
        }
        if (file.getSize() > 20L * 1024 * 1024) {
            throw BizException.badRequest("文件不能超过 20MB");
        }
        String safeBiz = bizType.replaceAll("[^a-zA-Z0-9_-]", "");
        File dir = new File(uploadPath, safeBiz);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException(500, "上传目录创建失败");
        }
        String name = System.currentTimeMillis() + "-" + Math.abs(origin.hashCode()) + "." + ext;
        File target = new File(dir, name);
        file.transferTo(target.getAbsoluteFile());

        SysFile rec = new SysFile();
        rec.setBizType(safeBiz);
        rec.setOriginName(origin);
        rec.setStoragePath("/uploads/" + safeBiz + "/" + name);
        rec.setFileSize(file.getSize());
        rec.setMimeType(file.getContentType());
        rec.setUploaderId(LoginUser.id());
        rec.setCreateTime(LocalDateTime.now());
        fileMapper.insert(rec);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fileId", rec.getId());
        data.put("url", rec.getStoragePath());
        data.put("originName", origin);
        return Result.ok(data);
    }
}
