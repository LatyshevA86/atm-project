package ru.otus.common.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class KafkaConstants {

    public static final String PROTOCOL_PLAINTEXT = "PLAINTEXT";
    public static final String PROTOCOL_SASL_PREFIX = "SASL";
    public static final String SASL_MECHANISM_PLAIN = "PLAIN";

    public static final String PLAIN_LOGIN_MODULE =
            "org.apache.kafka.common.security.plain.PlainLoginModule";
    public static final String SCRAM_LOGIN_MODULE =
            "org.apache.kafka.common.security.scram.ScramLoginModule";

    public static final String SASL_JAAS_CONFIG_TEMPLATE =
            "%s required username=\"%s\" password=\"%s\";";
}
