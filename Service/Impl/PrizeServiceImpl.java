package com.springboot.lotterysystem.Service.Impl;

import com.springboot.lotterysystem.Controller.Param.CreatePrizeParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Dao.DataObject.PrizeDO;
import com.springboot.lotterysystem.Dao.Mapper.PrizeMapper;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;
import com.springboot.lotterysystem.Service.DTO.PrizeDTO;
import com.springboot.lotterysystem.Service.PictureService;
import com.springboot.lotterysystem.Service.PrizeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class PrizeServiceImpl implements PrizeService {
    @Autowired
    private PictureService pictureService;
    @Autowired
    private PrizeMapper mapper;

    @Override
    public Long createPrize(CreatePrizeParam param, MultipartFile file) {
        //上传图片
        String fileName = pictureService.savePicture(file);
        //存储信息
        PrizeDO prize = new PrizeDO();
        prize.setName(param.getPrizeName());
        prize.setDescription(param.getDescription());
        prize.setPrice(param.getPrice());
        prize.setImageUrl(fileName);
        mapper.insert(prize);
        return prize.getId();
    }

    @Override
    public PageListDTO<PrizeDTO> getPrizeList(PageParam param) {
        Integer total = mapper.countAll();
        List<PrizeDO> prizeDOList = mapper.selectByPage(param.offset(), param.getPageSize());
        List<PrizeDTO> prizeDTOList = new ArrayList<>();
        for (PrizeDO prizeDO : prizeDOList) {
            PrizeDTO prizeDTO = new PrizeDTO();
            prizeDTO.setId(prizeDO.getId());
            prizeDTO.setName(prizeDO.getName());
            prizeDTO.setDescription(prizeDO.getDescription());
            prizeDTO.setPrice(prizeDO.getPrice());
            prizeDTO.setImageUrl(prizeDO.getImageUrl());
            prizeDTOList.add(prizeDTO);
        }
        return new PageListDTO<>(total, prizeDTOList);
    }
}
