package com.springboot.lotterysystem.Service.Impl;

import com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Service.PictureService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class PictureServiceImpl implements PictureService {
    @Value("${pic.local-path}")
    private String localPath;

    /**
     * 保存图片
     * @param multipartFile 上传文件的工具类
     * @return 索引
     */
    @Override
    public String savePicture(MultipartFile multipartFile) {
        //创建目录
        File dir = new File(localPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        //创建索引
        String filename = multipartFile.getOriginalFilename();
        assert filename != null;
        //截取文件后缀名
        String suffix = filename.substring(filename.lastIndexOf("."));
        //生成一个自己管控的文件名
        filename = UUID.randomUUID() + suffix;
        //保存图片
        //将文件写入参数的文件中
        try {
            multipartFile.transferTo(new File(localPath+"/"+filename));
        } catch (IOException e) {
            throw new ServiceException(ServiceErrorCode.PICTURE_UPLOAD_ERROR);
        }
        return filename;
    }
}
