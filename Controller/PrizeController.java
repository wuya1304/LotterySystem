package com.springboot.lotterysystem.Controller;

import com.springboot.lotterysystem.Common.ErrorCode.ControllerErrorCode;
import com.springboot.lotterysystem.Common.Exception.ControllerException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.pojo.CommonResult;
import com.springboot.lotterysystem.Controller.Param.CreatePrizeParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Controller.Result.PrizeListResult;
import com.springboot.lotterysystem.Dao.DataObject.PrizeDO;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;
import com.springboot.lotterysystem.Service.DTO.PrizeDTO;
import com.springboot.lotterysystem.Service.PictureService;
import com.springboot.lotterysystem.Service.PrizeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;


@RestController
public class PrizeController {
    private final Logger logger = LoggerFactory.getLogger(PrizeController.class);
    @Autowired
    private PictureService pictureService;
    @Autowired
    private PrizeService prizeService;
    @RequestMapping("/pic/upload")
    public String uploadPic(MultipartFile file) {
        return pictureService.savePicture(file);
    }

    /**创建奖品
     * RequestPart 用于接收表单数据 multipart/form-data
     * @param param 创建奖品参数
     * @param file 奖品图片文件
     * @return
     */
    @RequestMapping("/prize/create")
    public CommonResult<Long> createPrize(@Validated @RequestPart("param") CreatePrizeParam param,
                                          @RequestPart("prizePic") MultipartFile file){
        logger.info("创建奖品 PrizeController createPrize:param {}", JacksonUtil.writeValueAsString(param));
        return CommonResult.success(prizeService.createPrize(param, file));
    }

    /**
     * 获取奖品列表
     * @param param 页码信息
     * @return
     */
    @RequestMapping("/prize/getPrizeList")
    public CommonResult<PrizeListResult> getPrizeList(PageParam param){
        logger.info("获取奖品列表 PrizeController getPrizeList:param {}", JacksonUtil.writeValueAsString(param));
        PageListDTO<PrizeDTO> prizeListDTO = prizeService.getPrizeList(param);
        return CommonResult.success(convertToPrizeListResult(prizeListDTO));
    }

    private PrizeListResult convertToPrizeListResult(PageListDTO<PrizeDTO> prizeListDTO) {
        if (prizeListDTO == null){
            throw new ControllerException(ControllerErrorCode.PRIZE_LIST_IS_EMPTY);
        }
        PrizeListResult prizeListResult = new PrizeListResult();
        prizeListResult.setTotal(prizeListDTO.getTotal());
        List<PrizeListResult.PrizeInfo> list = new ArrayList<>();
        for (PrizeDTO prizeDTO : prizeListDTO.getRecords()){
            PrizeListResult.PrizeInfo info = new PrizeListResult.PrizeInfo();
            info.setPrizeId(prizeDTO.getId());
            info.setPrizeName(prizeDTO.getName());
            info.setDescription(prizeDTO.getDescription());
            info.setPrice(prizeDTO.getPrice());
            info.setImageUrl(prizeDTO.getImageUrl());
            list.add(info);
        }
        prizeListResult.setRecords(list);
        return prizeListResult;
    }
}
