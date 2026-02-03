package com.shop.workerservice.configuration;

import org.springframework.boot.autoconfigure.kafka.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfiguration {

    @Bean
    public KafkaTemplate<String, Object> dltTemplate(ProducerFactory<String, Object> pf) {
        return new KafkaTemplate<>(pf);
    }

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> dltTemplate) {
        // Nếu xử lý lỗi, đẩy sang topic mặc định là {topic_gốc}.DLT
        var recoverer = new DeadLetterPublishingRecoverer(dltTemplate);

        // Thử lại 3 lần, mỗi lần cách nhau 5 giây
        return new DefaultErrorHandler(recoverer, new FixedBackOff(5000L, 3));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Object, Object> kafkaListenerContainerFactory(
            ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
            ConsumerFactory<Object, Object> kafkaConsumerFactory) {

        ConcurrentKafkaListenerContainerFactory<Object, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        configurer.configure(factory, kafkaConsumerFactory);


        factory.getContainerProperties().setObservationEnabled(true);

        return factory;
    }

//    // 1. Factory xử lý BATCH (Dành cho Elasticsearch)
//    @Bean("batchKafkaFactory")
//    public ConcurrentKafkaListenerContainerFactory<Object, Object> batchKafkaFactory(
//            ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
//            ConsumerFactory<Object, Object> kafkaConsumerFactory) {
//
//        ConcurrentKafkaListenerContainerFactory<Object, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
//        configurer.configure(factory, kafkaConsumerFactory);
//
//        factory.setBatchListener(true); // Kích hoạt chế độ Batch
//        factory.getContainerProperties().setObservationEnabled(true);
//
//        // Với Batch, thường dùng MANUAL_IMMEDIATE để tự quản lý việc commit sau khi Bulk ES xong
//        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
//
//        return factory;
//    }
//
//    // 2. Factory xử lý SINGLE (Dành cho ViewCount - Mặc định)
//    @Bean("singleKafkaFactory")
//    public ConcurrentKafkaListenerContainerFactory<Object, Object> singleKafkaFactory(
//            ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
//            ConsumerFactory<Object, Object> kafkaConsumerFactory) {
//
//        ConcurrentKafkaListenerContainerFactory<Object, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
//        configurer.configure(factory, kafkaConsumerFactory);
//
//        factory.setBatchListener(false); // Xử lý từng record một
//        factory.getContainerProperties().setObservationEnabled(true);
//
//        // Với Single, RECORD ack mode là lựa chọn an toàn và đơn giản
//        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
//
//        return factory;
//    }
}
