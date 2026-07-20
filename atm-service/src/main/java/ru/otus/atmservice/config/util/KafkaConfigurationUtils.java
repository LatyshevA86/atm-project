package ru.otus.atmservice.config.util;

import static org.apache.kafka.clients.CommonClientConfigs.SECURITY_PROTOCOL_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.common.config.SaslConfigs.SASL_JAAS_CONFIG;
import static org.apache.kafka.common.config.SaslConfigs.SASL_MECHANISM;
import static ru.otus.atmservice.constants.StringConstants.EMPTY_STRING;
import static ru.otus.common.constants.KafkaConstants.PLAIN_LOGIN_MODULE;
import static ru.otus.common.constants.KafkaConstants.PROTOCOL_SASL_PREFIX;
import static ru.otus.common.constants.KafkaConstants.SASL_JAAS_CONFIG_TEMPLATE;
import static ru.otus.common.constants.KafkaConstants.SASL_MECHANISM_PLAIN;
import static ru.otus.common.constants.KafkaConstants.SCRAM_LOGIN_MODULE;

import java.util.HashMap;
import java.util.Map;
import lombok.experimental.UtilityClass;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.config.properties.KafkaProperties;

@UtilityClass
public class KafkaConfigurationUtils {

    public static void enrichWithConsumerProperties(KafkaProperties props, Map<String, Object> configProps) {
        configProps.put(BOOTSTRAP_SERVERS_CONFIG, props.bootstrapServers());
        configProps.put(GROUP_ID_CONFIG, props.consumer().groupId());
        configProps.put(KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(AUTO_OFFSET_RESET_CONFIG, props.consumer().autoOffsetReset());
        configProps.put(ENABLE_AUTO_COMMIT_CONFIG, props.consumer().enableAutoCommit());
        configProps.put(ALLOW_AUTO_CREATE_TOPICS_CONFIG, false);
    }

    public static void enrichWithProduceProperties(KafkaProperties props, Map<String, Object> configProps) {
        configProps.put(BOOTSTRAP_SERVERS_CONFIG, props.bootstrapServers());
        configProps.put(KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(REQUEST_TIMEOUT_MS_CONFIG, (int) props.producer().requestTimeout().toMillis());
    }

    public static void enrichWithSecurityProperties(
            KafkaProperties.KafkaSecurityProperties props,
            Map<String, Object> configProps) {
        configProps.put(SECURITY_PROTOCOL_CONFIG, props.protocol());
        if (props.protocol() != null && props.protocol().startsWith(PROTOCOL_SASL_PREFIX)) {
            configProps.put(SASL_MECHANISM, props.saslMechanism());
            configProps.put(SASL_JAAS_CONFIG, buildSaslJaasConfig(props));
        }
    }

    public static String buildSaslJaasConfig(KafkaProperties.KafkaSecurityProperties props) {
        String mechanism = props.saslMechanism() == null ? EMPTY_STRING : props.saslMechanism();
        String loginModule = mechanism.equalsIgnoreCase(SASL_MECHANISM_PLAIN)
                ? PLAIN_LOGIN_MODULE
                : SCRAM_LOGIN_MODULE;
        return SASL_JAAS_CONFIG_TEMPLATE.formatted(
                loginModule,
                nullToEmpty(props.saslUsername()),
                nullToEmpty(props.saslPassword()));
    }

    public static void enrichWithErrorHandler(
            ApplicationProperties applicationProperties,
            ConcurrentKafkaListenerContainerFactory<String, String> factory) {
        KafkaProperties.KafkaConsumerProperties consumer = applicationProperties.kafka().consumer();
        factory.setCommonErrorHandler(new DefaultErrorHandler(
                new FixedBackOff(
                        consumer.badProcessingAttemptsTimeout().toMillis(),
                        consumer.badProcessingAttempts())));
    }

    public static Map<String, Object> newConfigMap() {
        return new HashMap<>();
    }

    private static String nullToEmpty(String value) {
        return value == null ? EMPTY_STRING : value;
    }
}
