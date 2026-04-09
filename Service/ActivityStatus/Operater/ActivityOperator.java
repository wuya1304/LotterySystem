package com.springboot.lotterysystem.Service.ActivityStatus.Operater;

import com.springboot.lotterysystem.Dao.DataObject.ActivityDO;
import com.springboot.lotterysystem.Dao.Mapper.ActivityMapper;
import com.springboot.lotterysystem.Dao.Mapper.ActivityPrizeMapper;
import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ActivityOperator extends AbstractActivityOperator{
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Override
    public Integer sequence() {
        return 2;
    }

    @Override
    public Boolean needConvert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        //奖品抽完了 则进行转换 返回true
        Long activityId = convertActivityStatusDTO.getActivityId();
        ActivityStatusEnum targetActivityStatus = convertActivityStatusDTO.getTargetActivityStatus();
        if (activityId == null ||
                targetActivityStatus == null){
            return false;
        }
        ActivityDO activityDO = activityMapper.selectById(activityId);
        if (activityDO == null){
            return false;
        }
        //判断活动状态与目标状态是否一致,一致则不处理
        if (activityDO.getStatus().equalsIgnoreCase(targetActivityStatus.name())){
            return false;
        }
        //奖品已抽完则转换
        //查询RUNNING奖品个数,如果大于0则没有抽完
        int n = activityPrizeMapper.countPrize(activityId, ActivityPrizeStatusEnum.INIT.name());
        return !(n > 0);
    }

    @Override
    public Boolean convert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        try{
            activityMapper.updateStatus(convertActivityStatusDTO.getActivityId(),
                    convertActivityStatusDTO.getTargetActivityStatus().name());
            return true;
        } catch (Exception e){
            return false;
        }
    }
}
