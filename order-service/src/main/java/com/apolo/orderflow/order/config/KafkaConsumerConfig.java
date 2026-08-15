package com.apolo.orderflow.order.config;

import com.apolo.orderflow.order.event.model.StockRejectedEvent;
import com.apolo.orderflow.order.event.model.StockReservedEvent;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ConsumerFactory<String, StockReservedEvent>
    stockReservedConsumerFactory() {

        JsonDeserializer<StockReservedEvent> deserializer =
                new JsonDeserializer<>(StockReservedEvent.class);

        deserializer.addTrustedPackages(
                "com.apolo.orderflow.order.event.model"
        );

        return new DefaultKafkaConsumerFactory<>(
                consumerProperties(),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockReservedEvent>
    stockReservedKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, StockReservedEvent>
                factory = new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(
                stockReservedConsumerFactory()
        );

        return factory;
    }

    @Bean
    public ConsumerFactory<String, StockRejectedEvent>
    stockRejectedConsumerFactory() {

        JsonDeserializer<StockRejectedEvent> deserializer =
                new JsonDeserializer<>(StockRejectedEvent.class);

        deserializer.addTrustedPackages(
                "com.apolo.orderflow.order.event.model"
        );

        return new DefaultKafkaConsumerFactory<>(
                consumerProperties(),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StockRejectedEvent>
    stockRejectedKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, StockRejectedEvent>
                factory = new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(
                stockRejectedConsumerFactory()
        );

        return factory;
    }

    private Map<String, Object> consumerProperties() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        properties.put(
                org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG,
                "order-service"
        );

        properties.put(
                org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest"
        );

        return properties;
    }
}