package com.indiaride.notification_service.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DecisionListener {
    private static final Logger log = LoggerFactory.getLogger(DecisionListener.class);
    private final ObjectMapper mapper = new ObjectMapper();

    @RabbitListener(queues = {"${indiaride.rabbit.queue.notify_warn:indiaride.notify.warn.queue}"})
    public void onWarn(Map<String,Object> payload) {
        // Mock sending warnings
        log.info("NOTIFICATION[WARN] => driverId={} rideId={} reason={}", payload.get("driverId"), payload.get("rideId"), payload.get("reason"));
    }

    @RabbitListener(queues = {"${indiaride.rabbit.queue.notify_block:indiaride.notify.block.queue}"})
    public void onBlock(Map<String,Object> payload) {
        // Mock sending block notice
        log.info("NOTIFICATION[BLOCK] => driverId={} rideId={} reason={}", payload.get("driverId"), payload.get("rideId"), payload.get("reason"));
    }

    @RabbitListener(queues = {"${indiaride.rabbit.queue.notify_allow:indiaride.notify.allow.queue}"})
    public void onAllow(Map<String,Object> payload) {
        log.info("NOTIFICATION[ALLOW] => driverId={} rideId={} reason={}", payload.get("driverId"), payload.get("rideId"), payload.get("reason"));
    }
}