package com.springboot.lotterysystem.Service;

import com.springboot.lotterysystem.Controller.Param.DrawPrizeParam;
import com.springboot.lotterysystem.Controller.Param.WinningRecordParam;
import com.springboot.lotterysystem.Dao.DataObject.WinningRecordDO;
import com.springboot.lotterysystem.Service.DTO.WinningRecordDTO;

import java.util.List;

public interface DrawPrizeService {
    void drawPrize(DrawPrizeParam param);

    boolean checkDrawPrizeParam(DrawPrizeParam param);

    List<WinningRecordDO> saveWinnerRecords(DrawPrizeParam param);

    void deleteRecords(Long activityId, Long prizeId);

    List<WinningRecordDTO> getWinnerList(WinningRecordParam param);
}
