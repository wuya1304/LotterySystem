package com.springboot.lotterysystem.Controller;

import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.pojo.CommonResult;
import com.springboot.lotterysystem.Controller.Param.DrawPrizeParam;
import com.springboot.lotterysystem.Controller.Param.WinningRecordParam;
import com.springboot.lotterysystem.Controller.Result.WinningRecordResult;
import com.springboot.lotterysystem.Service.DTO.WinningRecordDTO;
import com.springboot.lotterysystem.Service.DrawPrizeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class DrawPrizeController {
    @Autowired
    private DrawPrizeService drawPrizeService;
    private static final Logger logger = LoggerFactory.getLogger(DrawPrizeController.class);

    @RequestMapping("/drawPrize")
    public CommonResult<Boolean> drawPrize(@Validated @RequestBody DrawPrizeParam param) {
        logger.info("抽奖 DrawPrizeController drawPrize param={}", JacksonUtil.writeValueAsString(param));
        drawPrizeService.drawPrize(param);
        return CommonResult.success(true);
    }

    @RequestMapping("/getWinnerList")
    public CommonResult<List<WinningRecordResult>> getWinnerList(@Validated @RequestBody WinningRecordParam param){
        logger.info("查询中奖名单 DrawPrizeController getWinnerList param={}", JacksonUtil.writeValueAsString(param));
        List<WinningRecordDTO> winningRecordDTOList =  drawPrizeService.getWinnerList(param);
        return CommonResult.success(
                convertToWinningRecordResultList(
                        drawPrizeService.getWinnerList(param)));
    }

    private List<WinningRecordResult> convertToWinningRecordResultList(List<WinningRecordDTO> winningRecordDTOList) {
        if (winningRecordDTOList.isEmpty()){
            return Arrays.asList();
        }
        return winningRecordDTOList.stream().
                map(winningDTO -> {
                    WinningRecordResult winningRecordResult = new WinningRecordResult();
                    winningRecordResult.setWinnerId(winningDTO.getWinnerId());
                    winningRecordResult.setWinnerName(winningDTO.getWinnerName());
                    winningRecordResult.setPrizeName(winningDTO.getPrizeName());
                    winningRecordResult.setPrizeTier(winningDTO.getPrizeTier().getMessage());
                    winningRecordResult.setWinningTime(winningDTO.getWinningTime());
                    return winningRecordResult;
                }).toList();
    }
}
