package com.indiaride.fraud_decision_engine.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange decisionExchange(Environment env) {
        String ex = env.getProperty("indiaride.rabbit.exchange", "indiaride.decisions.exchange");
        return new TopicExchange(ex, true, false);
    }

    // Notification service binds its queue(s) externally (docker-compose args) or we could declare default queues here.
}