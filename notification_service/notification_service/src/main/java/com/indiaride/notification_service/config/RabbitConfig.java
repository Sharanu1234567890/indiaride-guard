package com.indiaride.notification_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.naming.Binding;
import java.util.Queue;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange decisionExchange(Environment env) {
        String ex = env.getProperty("indiaride.rabbit.exchange","indiaride.decisions.exchange");
        return new TopicExchange(ex, true, false);
    }

    @Bean
    public Queue warnQueue(Environment env) {
        return QueueBuilder.durable(env.getProperty("indiaride.rabbit.queue.notify_warn","indiaride.notify.warn.queue")).build();
    }

    @Bean
    public Queue blockQueue(Environment env) {
        return QueueBuilder.durable(env.getProperty("indiaride.rabbit.queue.notify_block","indiaride.notify.block.queue")).build();
    }

    @Bean
    public Queue allowQueue(Environment env) {
        return QueueBuilder.durable(env.getProperty("indiaride.rabbit.queue.notify_allow","indiaride.notify.allow.queue")).build();
    }

    @Bean
    public Binding bindingWarn(Queue warnQueue, TopicExchange decisionExchange) {
        return BindingBuilder.bind((org.springframework.amqp.core.Queue) warnQueue).to(decisionExchange).with("decision.WARN");
    }
    @Bean
    public Binding bindingBlock(Queue blockQueue, TopicExchange decisionExchange) {
        return BindingBuilder.bind((org.springframework.amqp.core.Queue) blockQueue).to(decisionExchange).with("decision.BLOCK");
    }
    @Bean
    public Binding bindingAllow(Queue allowQueue, TopicExchange decisionExchange) {
        return BindingBuilder.bind((org.springframework.amqp.core.Queue) allowQueue).to(decisionExchange).with("decision.ALLOW");
    }
}