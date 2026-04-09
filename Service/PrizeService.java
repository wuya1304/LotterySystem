package com.springboot.lotterysystem.Service;

import com.springboot.lotterysystem.Controller.Param.CreatePrizeParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;
import com.springboot.lotterysystem.Service.DTO.PrizeDTO;
import org.springframework.web.multipart.MultipartFile;

public interface PrizeService {
    //创建奖品 返回奖品id
    Long createPrize(CreatePrizeParam param, MultipartFile file);
    //获取奖品列表
    PageListDTO<PrizeDTO> getPrizeList(PageParam param);
}
