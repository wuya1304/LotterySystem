package com.springboot.lotterysystem.Service;

import org.springframework.web.multipart.MultipartFile;

public interface PictureService {
    /**
     * 保存图片
     * @param multipartFile 上传文件的工具类
     * @return 索引 定位图片
     */
    String savePicture(MultipartFile multipartFile);
}
