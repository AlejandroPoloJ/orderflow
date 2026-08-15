package com.apolo.orderflow.payment.config;

import com.apolo.orderflow.payment.event.model.OrderCreatedEvent;
import com.apolo.orderflow.payment.event.model.StockReservedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, StockReservedEvent>
    stockReservedConsumerFactory() {

        JsonDeserializer<StockReservedEvent> deserializer =
                new JsonDeserializer<>(StockReservedEvent.class);

        deserializer.addTrustedPackages(
                "com.apolo.orderflow.payment.event.model"
        );

        return new DefaultKafkaConsumerFactory<>(
                consumerProperties("stock-reserved-consumer"),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockReservedEvent>
    stockReservedKafkaListenerContainerFactory() {

        var factory =
                new ConcurrentKafkaListenerContainerFactory<String, StockReservedEvent>();

        factory.setConsumerFactory(stockReservedConsumerFactory());

        return factory;
    }

    @Bean
    public ConsumerFactory<String, OrderCreatedEvent>
    orderCreatedConsumerFactory() {

        JsonDeserializer<OrderCreatedEvent> deserializer =
                new JsonDeserializer<>(OrderCreatedEvent.class);

        deserializer.addTrustedPackages(
                "com.apolo.orderflow.payment.event.model"
        );

        return new DefaultKafkaConsumerFactory<>(
                consumerProperties("order-created-consumer"),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderCreatedEvent>
    orderCreatedKafkaListenerContainerFactory() {

        var factory =
                new ConcurrentKafkaListenerContainerFactory<String, OrderCreatedEvent>();

        factory.setConsumerFactory(orderCreatedConsumerFactory());

        return factory;
    }

    private Map<String, Object> consumerProperties(String groupId) {

        Map<String, Object> properties = new HashMap<>();

        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return properties;
    }
}