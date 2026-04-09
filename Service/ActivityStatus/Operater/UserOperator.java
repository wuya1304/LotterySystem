package com.springboot.lotterysystem.Service.ActivityStatus.Operater;

import com.springboot.lotterysystem.Dao.DataObject.ActivityUserDO;
import com.springboot.lotterysystem.Dao.Mapper.ActivityUserMapper;
import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserOperator extends AbstractActivityOperator{
    @Autowired
    private ActivityUserMapper activityUserMapper;
    @Override
    public Integer sequence() {
        return 1;
    }

    @Override
    public Boolean needConvert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        //状态不是COMPLETED则转换 返回true
        Long activityId = convertActivityStatusDTO.getActivityId();
        List<Long> userIds = convertActivityStatusDTO.getUserIds();
        ActivityUserStatusEnum targetUserStatus = convertActivityStatusDTO.getTargetUserStatus();
        if (activityId == null||
                userIds == null ||
                targetUserStatus == null){
            return false;
        }
        List<ActivityUserDO> activityUserDOList = activityUserMapper.selectByAUIds(activityId, userIds);
        if (activityUserDOList == null){
            return false;
        }
        for (ActivityUserDO aUDO : activityUserDOList) {
            if(aUDO.getStatus().equalsIgnoreCase(targetUserStatus.name())){
                return false;
            }
        }
        return true;
    }

    @Override
    public Boolean convert(ConvertActivityStatusDTO convertActivityStatusDTO) {
        Long activityId = convertActivityStatusDTO.getActivityId();
        List<Long> userIds = convertActivityStatusDTO.getUserIds();
        ActivityUserStatusEnum targetUserStatus = convertActivityStatusDTO.getTargetUserStatus();
        try{
            activityUserMapper.updateStatus(activityId, userIds, targetUserStatus);
            return true;
        } catch (Exception e){
            return false;
        }
    }
}
