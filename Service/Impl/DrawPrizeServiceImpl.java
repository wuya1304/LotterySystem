package com.springboot.lotterysystem.Service.Impl;

import com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.Utils.RedisUtil;
import com.springboot.lotterysystem.Controller.Param.DrawPrizeParam;
import com.springboot.lotterysystem.Controller.Param.WinningRecordParam;
import com.springboot.lotterysystem.Dao.DataObject.*;
import com.springboot.lotterysystem.Dao.Mapper.*;
import com.springboot.lotterysystem.Service.DTO.WinningRecordDTO;
import com.springboot.lotterysystem.Service.DrawPrizeService;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeTiersEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

import static com.springboot.lotterysystem.Common.Config.DirectRabbitConfig.EXCHANGE_NAME;
import static com.springboot.lotterysystem.Common.Config.DirectRabbitConfig.ROUTING;

@Service
public class DrawPrizeServiceImpl implements DrawPrizeService {
    private final Long WINNING_RECORDS_TIMEOUT = 60*60*24*3L;
    private final String WINNING_RECORDS_PREFIX = "WINNING_RECORDS_";
    private static final Logger logger = LoggerFactory.getLogger(DrawPrizeServiceImpl.class);
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PrizeMapper prizeMapper;
    @Autowired
    private WinningRecordMapper winningRecordMapper;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 异步抽奖 添加抽奖消息
     * @param param
     */
    @Override
    public void drawPrize(DrawPrizeParam param) {
        //构造消息
        Map<String,String> map = new HashMap<>();
        map.put("messageId", String.valueOf(UUID.randomUUID()));
        map.put("messageData", JacksonUtil.writeValueAsString(param));
        //发送消息:交换机,绑定的key,消息体
        rabbitTemplate.convertAndSend(EXCHANGE_NAME,ROUTING,map);
        logger.info("MQ消息发送成功:map={}",JacksonUtil.writeValueAsString(map));
    }

    /**
     * 校验抽奖请求参数
     * @param param 请求参数
     */
    @Override
    public boolean checkDrawPrizeParam(DrawPrizeParam param) {
        //活动,奖品是否存在
        ActivityDO activityDO = activityMapper.selectById(param.getActivityId());
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper.selectByAPId(
                param.getActivityId(), param.getPrizeId());
        if (activityDO == null || activityPrizeDO == null) {
            logger.info("校验抽奖请求失败！失败原因：{}",
                    ServiceErrorCode.ACTIVITY_OR_PRIZE_IS_EMPTY.getMsg());
            return false;
            //throw new ServiceException(ServiceErrorCode.ACTIVITY_OR_PRIZE_IS_EMPTY);
        }
        //活动是否有效
        if (activityDO.getStatus().equalsIgnoreCase(ActivityStatusEnum.COMPLETED.name())){
            //活动状态是已完成
            logger.info("校验抽奖请求失败！失败原因：{}",
                    ServiceErrorCode.ACTIVITY_COMPLETED.getMsg());
            return false;
            //throw new ServiceException(ServiceErrorCode.ACTIVITY_COMPLETED);
        }
        //奖品是否有效
        if (activityPrizeDO.getStatus().equalsIgnoreCase(ActivityPrizeStatusEnum.COMPLETED.name())){
            logger.info("校验抽奖请求失败！失败原因：{}",
                    ServiceErrorCode.ACTIVITY_PRIZE_COMPLETED.getMsg());
            return false;
            //throw new ServiceException(ServiceErrorCode.ACTIVITY_PRIZE_COMPLETED);
        }
        //中奖人员和设置奖品数量是否一致
        if (activityPrizeDO.getPrizeAmount() != param.getWinnerList().size()){
            logger.info("校验抽奖请求失败！失败原因：{}",
                    ServiceErrorCode.WINNER_PRIZE_AMOUNT_ERROR.getMsg());
            return false;
            //throw new ServiceException(ServiceErrorCode.WINNER_PRIZE_AMOUNT_ERROR);
        }
        return true;
    }

    /**
     * 保存中奖者名单
     * @param param
     */
    @Override
    public List<WinningRecordDO> saveWinnerRecords(DrawPrizeParam param) {
        //查询相关信息:活动,人员,奖品,活动关联奖品
        ActivityDO activityDO = activityMapper.selectById(param.getActivityId());
        List<UserDo> userDoList = userMapper.selectByIds(param.getWinnerList().stream()
                .map(DrawPrizeParam.Winner::getUserId).toList());
        PrizeDO prizeDO = prizeMapper.selectById(param.getPrizeId());
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper.selectByAPId(param.getActivityId(), param.getPrizeId());
        //构造中奖者记录,保存
        List<WinningRecordDO> winnerList = userDoList.stream()
                .map(userDo -> {
                    WinningRecordDO winningRecordDO = new WinningRecordDO();
                    winningRecordDO.setActivityId(activityDO.getId());
                    winningRecordDO.setActivityName(activityDO.getActivityName());
                    winningRecordDO.setPrizeId(prizeDO.getId());
                    winningRecordDO.setPrizeName(prizeDO.getName());
                    winningRecordDO.setPrizeTier(activityPrizeDO.getPrizeTiers());
                    winningRecordDO.setWinnerId(userDo.getId());
                    winningRecordDO.setWinnerName(userDo.getUserName());
                    winningRecordDO.setWinnerEmail(userDo.getEmail());
                    winningRecordDO.setWinnerPhoneNumber(userDo.getPhoneNumber());
                    winningRecordDO.setWinningTime(param.getWinningTime());
                    return winningRecordDO;
                }).toList();
        winningRecordMapper.batchInsert(winnerList);
        //缓存奖品维度中奖信息(activityId_prizeId,winnerList(奖品维度的中奖名单))
        cacheWinningRecords(param.getActivityId()+"_"+param.getPrizeId(),
                winnerList,WINNING_RECORDS_TIMEOUT);
        //缓存活动维度中奖记录(activityId,winnerList(活动维度的中奖名单))
        if (activityDO.getStatus().
                equalsIgnoreCase(ActivityStatusEnum.COMPLETED.name())){
            //当抽奖活动完成时,才缓存活动维度的中奖记录
            List<WinningRecordDO> winningRecordDOS = winningRecordMapper.selectByActivityId(param.getActivityId());
            cacheWinningRecords(String.valueOf(param.getActivityId()), winningRecordDOS, WINNING_RECORDS_TIMEOUT);
        }
        return winnerList;
    }

    /**
     * 删除活动奖品下的中奖记录
     * @param activityId
     * @param prizeId
     */
    @Override
    public void deleteRecords(Long activityId, Long prizeId) {
        if (activityId == null || prizeId == null){
            logger.warn("要删除的中奖记录相关参数异常");
            return;
        }
        //删除数据库中的数据
        winningRecordMapper.deleteByAPId(activityId, prizeId);
        //删除缓存中的数据 奖品的缓存 活动的缓存
        deleteWinningRecords(activityId+"_"+prizeId);
        deleteWinningRecords(String.valueOf(activityId));
    }

    @Override
    public List<WinningRecordDTO> getWinnerList(WinningRecordParam param) {
        // 查询redis
        String key = param.getPrizeId() == null ? String.valueOf(param.getActivityId()) :
                param.getActivityId()+"_"+param.getPrizeId();
        List<WinningRecordDO> winningRecords = getWinningRecords(key);
        if (!winningRecords.isEmpty()){
            return convertToDTOList(winningRecords);
        }
        //如果redis中不存在 查询数据库
        winningRecords = winningRecordMapper.selectByActivityIdOrPrizeId(param.getActivityId(),param.getPrizeId());
        //将数据库中查到的信息存放redis
        if (winningRecords.isEmpty()){
            logger.info("查询的中奖记录为空,param:{}",JacksonUtil.writeValueAsString(param));
        }
        cacheWinningRecords(key,winningRecords,WINNING_RECORDS_TIMEOUT);
        return convertToDTOList(winningRecords);
    }

    private List<WinningRecordDTO> convertToDTOList(List<WinningRecordDO> winningRecords) {
        if (winningRecords.isEmpty()){
            return Arrays.asList();
        }
        return winningRecords.stream().
                map(winningRecordDO -> {
                    WinningRecordDTO winningRecordDTO = new WinningRecordDTO();
                    winningRecordDTO.setWinnerId(winningRecordDO.getWinnerId());
                    winningRecordDTO.setWinnerName(winningRecordDO.getWinnerName());
                    winningRecordDTO.setPrizeName(winningRecordDO.getPrizeName());
                    winningRecordDTO.setPrizeTier(ActivityPrizeTiersEnum.forName(winningRecordDO.getPrizeTier()));
                    winningRecordDTO.setWinningTime(winningRecordDO.getWinningTime());
                    return winningRecordDTO;
                }).toList();
    }


    /**
     * 缓存中奖记录
     * @param key
     * @param winnerList
     * @param time
     */
    private void cacheWinningRecords(String key, List<WinningRecordDO> winnerList, Long time) {
        String value = "";
        try{
            if (!StringUtils.hasText(key) || winnerList.isEmpty()){
                logger.warn("要缓存的内容为空！key:{}, value:{}",
                        key, JacksonUtil.writeValueAsString(winnerList));
            }
            value = JacksonUtil.writeValueAsString(winnerList);
            redisUtil.set(WINNING_RECORDS_PREFIX+key,value,time);
        }catch (Exception e){
            logger.error("缓存中奖记录异常！key:{}, value:{}", WINNING_RECORDS_PREFIX + key, value);
        }
    }

    /**
     * 从缓存中获取中奖记录
     * @param key
     * @return
     */
    private List<WinningRecordDO> getWinningRecords(String key) {
        try{
            if (!StringUtils.hasText(key)){
                logger.warn("从缓存中获取中奖者列表时key为空");
                return new ArrayList<>();
            }
            String value = redisUtil.get(WINNING_RECORDS_PREFIX+key);
            if (!StringUtils.hasText(value)){
                logger.info("从缓存中获取中奖者列表时,获取的中奖者列表为空key:{}", WINNING_RECORDS_PREFIX + key);
                return new ArrayList<>();
            }
            return JacksonUtil.readListValue(value,WinningRecordDO.class);
        }catch (Exception e){
            logger.error("从缓存中查询中奖记录异常！key:{}", WINNING_RECORDS_PREFIX + key);
            return new ArrayList<>();
        }
    }

    /**
     * 从缓存中删除信息
     * @param key
     */
    private void deleteWinningRecords(String key) {
        key = WINNING_RECORDS_PREFIX+key;
        try{
            if (redisUtil.hasKey(key)) {
                //缓存中存在key
                redisUtil.del(key);
            }
        }catch (Exception e){
            logger.error("从缓存中删除数据时出现异常,key:{}",key);
        }

    }
}
