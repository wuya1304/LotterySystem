package com.springboot.lotterysystem.Service.ActivityStatus.Impl;

import com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Service.ActivityService;
import com.springboot.lotterysystem.Service.ActivityStatus.ActivityStatusManager;
import com.springboot.lotterysystem.Service.ActivityStatus.Operater.AbstractActivityOperator;
import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class ActivityStatusManagerImpl implements ActivityStatusManager {
    @Autowired
    private final Map<String, AbstractActivityOperator> operatorMap = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(ActivityStatusManagerImpl.class);
    @Autowired
    private ActivityService activityService;
    /**
     * 处理活动相关状态转换
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO) {
        if (operatorMap.isEmpty()){
            logger.warn("operatorMap 为空!");
            return;
        }
        Map<String, AbstractActivityOperator> curMap = new HashMap<>(operatorMap);
        Boolean update = false;
        //先处理人员,奖品等
        update = processConvertStatus(convertActivityStatusDTO, curMap, 1);
        //后处理活动
        update = processConvertStatus(convertActivityStatusDTO, curMap, 2) || update;
        //更新redis缓存中的活动完整信息
        if (update) {
            //数据更新,更新缓存中信息
            activityService.cacheActivity(convertActivityStatusDTO.getActivityId());
        }
    }

    @Override
    public void rollbackHandlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO) {
        //遍历并转换状态
        for (AbstractActivityOperator operator : operatorMap.values()){
            operator.convert(convertActivityStatusDTO);
        }
        //更新缓存
        activityService.cacheActivity(convertActivityStatusDTO.getActivityId());
    }

    /**
     * 状态扭转
     * @param convertActivityStatusDTO
     * @param curMap
     * @param sequence
     * @return
     */
    private Boolean processConvertStatus(ConvertActivityStatusDTO convertActivityStatusDTO,
                                         Map<String, AbstractActivityOperator> curMap,
                                         int sequence) {
        Boolean update = false;
        //遍历curMap
        //获取迭代器
        Iterator<Map.Entry<String, AbstractActivityOperator>> iterator = curMap.entrySet().iterator();
        while (iterator.hasNext()) {
            AbstractActivityOperator operator = iterator.next().getValue();
            //判断是否需要转换,如果需要则转换
            if (operator.sequence() != sequence ||
                    !operator.needConvert(convertActivityStatusDTO)){
                continue;
            }
            //需要转换
            if (!operator.convert(convertActivityStatusDTO)){
                //转换失败
                logger.error("{}状态转换失败",operator.getClass().getName());
                throw new ServiceException(ServiceErrorCode.ACTIVITY_STATUS_CONVERT_ERROR);
            }
            //curMap删除当前operator
            iterator.remove();
            update = true;
        }
        //返回
        return update;
    }
}
