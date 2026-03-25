package com.base.modules.cloud.rabbitmq;


/**
 * RabbitMq接受者2
 * （@RabbitListener声明类上，一个类只能监听一个队列）
 */
/*
@Slf4j
@RabbitListener(queues = CloudConstant.MQ_BASE_PLACE_ORDER)
@RabbitComponent(value = "helloReceiver2")
public class HelloReceiver2 extends BaseRabbiMqHandler<BaseMap> {

    @RabbitHandler
    public void onMessage(BaseMap baseMap, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        super.onMessage(baseMap, deliveryTag, channel, new MqListener<BaseMap>() {
            @Override
            public void handler(BaseMap map, Channel channel) {
                //业务处理
                String orderId = map.get("orderId").toString();
                log.info("MQ Receiver2，orderId : " + orderId);
            }
        });
    }

}*/
