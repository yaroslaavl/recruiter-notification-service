package org.yaroslaavl.notificationservice.config;

import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.avro.specific.SpecificRecord;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Bean
    KafkaAdmin.NewTopics notificationDltTopics(
            @Value("${kafka.topics.user-notification}") String userTopic,
            @Value("${kafka.topics.recruiting-notification}") String recruitingTopic,
            @Value("${kafka.topics.communication-notification}") String communicationTopic,
            @Value("${kafka.dlt.replicas}") int replicas) {
        return new KafkaAdmin.NewTopics(
                dltTopic(userTopic, replicas),
                dltTopic(recruitingTopic, replicas),
                dltTopic(communicationTopic, replicas)
        );
    }

    private NewTopic dltTopic(String sourceTopic, int replicas) {
        return TopicBuilder.name(sourceTopic + ".DLT")
                .partitions(1)
                .replicas(replicas)
                .config("min.insync.replicas", "1")
                .build();
    }

    @Bean
    KafkaTemplate<String, Object> dltKafkaTemplate(KafkaProperties kafkaProperties, SslBundles sslBundles) {
        Map<String, Object> producerProperties = new HashMap<>(kafkaProperties.buildProducerProperties(sslBundles));
        producerProperties.put(ProducerConfig.ACKS_CONFIG, "all");
        producerProperties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        producerProperties.put("avro.remove.java.properties", true);

        Map<Class<?>, Serializer<?>> serializers = new LinkedHashMap<>();
        serializers.put(byte[].class, new ByteArraySerializer());
        serializers.put(SpecificRecord.class, new KafkaAvroSerializer());

        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(
                producerProperties,
                new StringSerializer(),
                new DelegatingByTypeSerializer(serializers, true)
        ));
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> dltKafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                dltKafkaTemplate,
                (record, exception) -> new TopicPartition(record.topic() + ".DLT", -1)
        );
        recoverer.setFailIfSendResultIsError(true);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(2000L, 3L));
        errorHandler.setAckAfterHandle(true);
        return errorHandler;
    }
}
