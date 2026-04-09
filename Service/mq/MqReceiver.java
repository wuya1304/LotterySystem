package com.springboot.lotterysystem.Service.mq;

import cn.hutool.core.date.DateUtil;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.Utils.MailUtil;
import com.springboot.lotterysystem.Controller.Param.DrawPrizeParam;
import com.springboot.lotterysystem.Dao.DataObject.ActivityPrizeDO;
import com.springboot.lotterysystem.Dao.DataObject.WinningRecordDO;
import com.springboot.lotterysystem.Dao.Mapper.ActivityPrizeMapper;
import com.springboot.lotterysystem.Dao.Mapper.WinningRecordMapper;
import com.springboot.lotterysystem.Service.ActivityStatus.ActivityStatusManager;
import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;
import com.springboot.lotterysystem.Service.DrawPrizeService;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeTiersEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static com.springboot.lotterysystem.Common.Config.DirectRabbitConfig.QUEUE_NAME;

//rabbit监听器
@RabbitListener(queues = QUEUE_NAME)
@Component
public class MqReceiver {
    private static final Logger logger = LoggerFactory.getLogger(MqReceiver.class);
    @Autowired
    private DrawPrizeService drawPrizeService;
    @Autowired
    private ActivityStatusManager activityStatusManager;
    @Autowired
    private ThreadPoolTaskExecutor asyncServiceExecutor;
    @Autowired
    private MailUtil mailUtil;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private WinningRecordMapper winningRecordMapper;
    //监听消息后处理消息
    @RabbitHandler
    public void process(Map<String,String> message) {
        // 成功接收队列消息
        logger.info("成功接收到消息 MqReceiver process message:{}", JacksonUtil.writeValueAsString(message));
        // 获取消息参数
        String paramString = message.get("messageData");
        DrawPrizeParam param = JacksonUtil.readValue(paramString, DrawPrizeParam.class);
        //处理抽奖流程
        try{
            // 校验抽奖参数
            if (!drawPrizeService.checkDrawPrizeParam(param)){
                return;
            }
            // 活动,人员,奖品的状态处理
            statusConvert(param);
            // 保存中奖者名单 
            List<WinningRecordDO> winningRecordDOS = drawPrizeService.saveWinnerRecords(param);
            // 通知中奖者
            syncExecute(winningRecordDOS);
        } catch (ServiceException e){
            //如果发生异常,需要保证事务一致性,需要回滚.抛出异常,让rabbitMQ得知发生异常
            logger.error("处理MQ消息异常! {}:{}",e.getCode(),e.getMessage());
            rollback(param);
            throw e;
        } catch (Exception e){
            logger.error("处理MQ消息异常!",e);
            rollback(param);
            throw e;
        }
    }

    /**
     * 抽奖过程发送异常 进行回滚
     * @param param
     */
    private void rollback(DrawPrizeParam param) {
        //1.回滚状态 活动,奖品,人员
        //如果状态不需要回滚(状态扭转出现异常) 直接return
        if (!statusNeedRollback(param)){
            return;
        }
        //需要回滚 进行回滚
        rollbackStatus(param);
        //2.回滚中奖人员名单
        //不需要回滚 return
        if (!winnerNeedRollback(param)){
            return;
        }
        //需要回滚 进行回滚
        rollbackWinner(param);
    }

    /**
     * 回滚中奖者
     * @param param
     */
    private void rollbackWinner(DrawPrizeParam param) {
        drawPrizeService.deleteRecords(param.getActivityId(),param.getPrizeId());
    }

    /**
     * 判断中奖名单是否需要回滚
     * @param param
     * @return 存在中奖者 需要回滚 返回true
     */
    private boolean winnerNeedRollback(DrawPrizeParam param) {
        //判断活动中的奖品是否存在中奖者
        int n = winningRecordMapper.countByAPId(param.getActivityId(),param.getPrizeId());
        return n > 0;
    }

    /**
     * 回滚状态
     * @param param
     */
    private void rollbackStatus(DrawPrizeParam param) {
        ConvertActivityStatusDTO convertActivityStatusDTO = new ConvertActivityStatusDTO();
        convertActivityStatusDTO.setActivityId(param.getActivityId());
        convertActivityStatusDTO.setTargetActivityStatus(ActivityStatusEnum.RUNNING);
        convertActivityStatusDTO.setPrizeId(param.getPrizeId());
        convertActivityStatusDTO.setTargetPrizeStatus(ActivityPrizeStatusEnum.INIT);
        convertActivityStatusDTO.setUserIds(
                param.getWinnerList().stream()
                        .map(DrawPrizeParam.Winner::getUserId)
                        .toList()
        );
        convertActivityStatusDTO.setTargetUserStatus(ActivityUserStatusEnum.INIT);
        activityStatusManager.rollbackHandlerEvent(convertActivityStatusDTO);
    }

    /**
     * 状态是否需要回滚
     * @param param
     * @return 需要回滚返回true
     */
    private boolean statusNeedRollback(DrawPrizeParam param) {
        //扭转状态时保证了事务一致性,要么全部扭转,要么全部不扭转
        //因此只需要判断奖品是否杯扭转即可
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper.
                selectByAPId(param.getActivityId(),param.getPrizeId());
        //如果状态是已被抽取,则需要扭转,返回true
        return activityPrizeDO.getStatus().equalsIgnoreCase(ActivityPrizeStatusEnum.COMPLETED.name());
    }

    /**
     * 并发处理抽奖后续流程
     * @param winningRecordDOS
     */
    private void syncExecute(List<WinningRecordDO> winningRecordDOS) {
        //使用线程池
        //发送邮件
        asyncServiceExecutor.execute(() -> sendMail(winningRecordDOS));
    }

    /**
     * 发送邮件
     * @param winningRecordDOS
     */
    private void sendMail(List<WinningRecordDO> winningRecordDOS) {
        if (winningRecordDOS.isEmpty()){
            logger.info("发送邮件时中奖列表为空");
            return;
        }
        for (WinningRecordDO winner: winningRecordDOS){
            String context = "Hi，" + winner.getWinnerName() + "。恭喜你在"
                    + winner.getActivityName() + "活动中获得"
                    + ActivityPrizeTiersEnum.forName(winner.getPrizeTier()).getMessage()
                    + "：" + winner.getPrizeName() + "。获奖时间为"
                    + DateUtil.formatTime(winner.getWinningTime()) + "，请尽快领取您的奖励！";
            mailUtil.sendSampleMail(winner.getWinnerEmail(), "中奖通知",context);
        }

    }

    /**
     * 状态扭转
     * @param param
     */
    private void statusConvert(DrawPrizeParam param){
        ConvertActivityStatusDTO convertActivityStatusDTO = new ConvertActivityStatusDTO();
        convertActivityStatusDTO.setActivityId(param.getActivityId());
        convertActivityStatusDTO.setTargetActivityStatus(ActivityStatusEnum.COMPLETED);
        convertActivityStatusDTO.setPrizeId(param.getPrizeId());
        convertActivityStatusDTO.setTargetPrizeStatus(ActivityPrizeStatusEnum.COMPLETED);
        convertActivityStatusDTO.setUserIds(
                param.getWinnerList().stream()
                        .map(DrawPrizeParam.Winner::getUserId)
                        .toList()
        );
        convertActivityStatusDTO.setTargetUserStatus(ActivityUserStatusEnum.COMPLETED);
        activityStatusManager.handlerEvent(convertActivityStatusDTO);
    }
//    private void statusConvert(DrawPrizeParam param) {
//
//        //活动关联的奖品状态 INIT -> COMPLETED
//        //查询活动关联的奖品信息
//        //如果状态不是COMPLETED,则扭转
//
//
//
//        //活动关联的人员状态 INIT -> COMPLETED
//        //查询活动关联的人员信息
//        //如果状态不是COMPLETED,则扭转
//
//
//
//        //活动状态的扭转依赖其他状态的扭转
//        //活动状态 当活动完全结束后 RUNNING -> COMPLETED
//        //查询活动信息
//        //如果状态不是COMPLETED,且奖品全部抽完之后,才扭转
//
//
//        //更新redis中的活动完整信息
//    }
}
