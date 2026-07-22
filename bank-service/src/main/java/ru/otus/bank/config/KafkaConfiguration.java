package ru.otus.bank.config;

import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import ru.otus.bank.config.properties.ApplicationProperties;
import ru.otus.bank.config.util.KafkaConfigurationUtils;

import static ru.otus.bank.config.util.KafkaConfigurationUtils.enrichWithConsumerProperties;
import static ru.otus.bank.config.util.KafkaConfigurationUtils.enrichWithErrorHandler;
import static ru.otus.bank.config.util.KafkaConfigurationUtils.enrichWithProduceProperties;
import static ru.otus.bank.config.util.KafkaConfigurationUtils.enrichWithSecurityProperties;

@EnableKafka
@Configuration
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
public class KafkaConfiguration {

    @Bean
    public ConsumerFactory<String, String> consumerFactory(ApplicationProperties applicationProperties) {
        Map<String, Object> configProps = KafkaConfigurationUtils.newConfigMap();
        enrichWithConsumerProperties(applicationProperties.kafka(), configProps);
        enrichWithSecurityProperties(applicationProperties.kafka().security(), configProps);
        return new DefaultKafkaConsumerFactory<>(configProps);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ApplicationProperties applicationProperties,
            ConsumerFactory<String, String> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        enrichWithErrorHandler(applicationProperties, factory);
        return factory;
    }

    @Bean
    public ProducerFactory<String, String> producerFactory(ApplicationProperties applicationProperties) {
        Map<String, Object> configProps = KafkaConfigurationUtils.newConfigMap();
        enrichWithProduceProperties(applicationProperties.kafka(), configProps);
        enrichWithSecurityProperties(applicationProperties.kafka().security(), configProps);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate(ProducerFactory<String, String> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
