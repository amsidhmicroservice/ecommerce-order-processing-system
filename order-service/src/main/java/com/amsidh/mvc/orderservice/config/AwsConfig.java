package com.amsidh.mvc.orderservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.lambda.powertools.tracing.Tracing;

public class AwsConfig {
    private static final Logger log = LoggerFactory.getLogger(AwsConfig.class);

    @Tracing
    public static DynamoDbEnhancedClient dynamoDbEnhancedClient() {
        log.info("Initializing DynamoDbEnhancedClient");
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(DynamoDbClient.builder()
                        .region(Region.EU_NORTH_1)
                        .credentialsProvider(DefaultCredentialsProvider.create())
                        .build())
                .build();
    }

    @Tracing
    public static SqsClient sqsClient() {
        log.info("Initializing SqsClient");
        return SqsClient.builder()
                .region(Region.EU_NORTH_1)
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}
