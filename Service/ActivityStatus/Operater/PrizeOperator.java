package com.springboot.lotterysystem.Service.ActivityStatus.Operater;

import com.springboot.lotterysystem.Dao.DataObject.ActivityPrizeDO;
import com.springboot.lotterysystem.Dao.Mapper.ActivityPrizeMapper;
import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrizeOperator extends AbstractActivityOperator{
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Override
    public Integer sequence() {
        return 1;
    }

    @Override
    public Boolean needConvert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        //状态不是COMPLETED则转换 返回true
        Long activityId = convertActivityStatusDTO.getActivityId();
        Long prizeId = convertActivityStatusDTO.getPrizeId();
        ActivityPrizeStatusEnum targetPrizeStatus = convertActivityStatusDTO.getTargetPrizeStatus();
        if (activityId == null ||
                prizeId == null ||
                targetPrizeStatus == null){
            return false;
        }
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper.selectByAPId(activityId, prizeId);
        if (activityPrizeDO == null){
            return false;
        }
        if (activityPrizeDO.getStatus().equalsIgnoreCase(targetPrizeStatus.name())){
            return false;
        }
        return true;
    }

    @Override
    public Boolean convert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        Long activityId = convertActivityStatusDTO.getActivityId();
        Long prizeId = convertActivityStatusDTO.getPrizeId();
        ActivityPrizeStatusEnum targetPrizeStatus = convertActivityStatusDTO.getTargetPrizeStatus();
        try {
            activityPrizeMapper.updateStatus(activityId, prizeId, targetPrizeStatus.name());
            return true;
        } catch (Exception e){
            return false;
        }
    }
}
