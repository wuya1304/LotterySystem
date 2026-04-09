package com.springboot.lotterysystem.Service.mq;

import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.springboot.lotterysystem.Common.Config.DirectRabbitConfig.*;

//监听死信队列
@RabbitListener(queues = DLX_QUEUE_NAME)
@Component
public class DlxReceiver {
    private static final Logger logger = LoggerFactory.getLogger(DlxReceiver.class);
    @Autowired
    private RabbitTemplate rabbitTemplate;
    //监听消息后处理消息
    @RabbitHandler
    public void process(Map<String,String> message) {
        logger.info("开始处理死信队列中的异常消息:{}", JacksonUtil.writeValueAsString(message));
        //重新发送回处理队列
        rabbitTemplate.convertAndSend(EXCHANGE_NAME,ROUTING,message);
        // 该流程是有问题的，在这里只是为了演示处理过程中发生异常：消息堆积 -> 处理异常 ->消息重发
        // 正确的流程：
        // 1、接收到异常消息，可以将异常消息存放到数据库表中
        // 2、存放后，当前异常消息消费完成，死信队列消息处理完成，但异常消息被我们持久化存储到表中了
        // 3、解决异常
        // 4、完成脚本任务，判断异常消息表中是否存在数据，如果存在，表示有消息未完成，此时处理消息
        // 5、处理消息：将消息发送给普通队列进行处理
    }
}
