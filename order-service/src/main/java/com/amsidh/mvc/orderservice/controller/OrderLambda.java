package com.amsidh.mvc.orderservice.controller;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.amsidh.mvc.orderservice.dto.OrderRequestDTO;
import com.amsidh.mvc.orderservice.dto.OrderResponseDTO;
import com.amsidh.mvc.orderservice.mapper.OrderMapper;
import com.amsidh.mvc.orderservice.repository.OrderRepository;
import com.amsidh.mvc.orderservice.service.OrderPublisher;
import com.amsidh.mvc.orderservice.service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.lambda.powertools.logging.Logging;
import software.amazon.lambda.powertools.tracing.Tracing;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static software.amazon.lambda.powertools.tracing.CaptureMode.DISABLED;

public class OrderLambda implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final OrderService orderService;
    private static final Logger log = LoggerFactory.getLogger(OrderLambda.class);

    public OrderLambda() {
        log.info("Initializing OrderLambda");
        // Create clients without tracing annotations
        DynamoDbEnhancedClient dynamoDbClient = DynamoDbEnhancedClient.create();
        SqsClient sqsClient = SqsClient.create();

        this.orderService = new OrderService(
                new OrderRepository(dynamoDbClient),
                new OrderPublisher(sqsClient, System.getenv("PAYMENT_QUEUE_URL"))
        );
    }

    @Logging(logEvent = true, samplingRate = 0.0, clearState = false)
    @Tracing
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context lambdaContext) {
        ThreadContext.put("AWSRequestId", lambdaContext.getAwsRequestId()); // <-- manually set
        try {
            OrderRequestDTO orderRequest = extractAndLogOrder(request);
            OrderResponseDTO response = processOrder(orderRequest);
            return buildSuccessResponse(response);
        } catch (Exception e) {
            log.error("Error processing order", e);
            return buildErrorResponse(e);
        }
    }

    @Tracing(namespace = "OrderProcessing", captureMode = DISABLED)
    private OrderRequestDTO extractAndLogOrder(APIGatewayProxyRequestEvent request) throws IOException {
        OrderRequestDTO orderRequest = OrderMapper.parseOrderRequest(request.getBody());
        log.info("Processing order for customer: {}", orderRequest.getUserId());
        log.debug("Order details - Items: {}, Total: {}",
                orderRequest.getItems().size(),
                orderRequest.getItems().stream(
                ).map(item -> {
                            double totalPrice = item.getUnitPrice() * item.getQuantity();
                            return totalPrice + (totalPrice * item.getTaxRate()) / 100;
                        }
                ).reduce(0.0, Double::sum)
        );
        return orderRequest;
    }

    @Tracing
    private OrderResponseDTO processOrder(OrderRequestDTO orderRequest) {
        return orderService.processOrder(orderRequest);
    }

    private APIGatewayProxyResponseEvent buildSuccessResponse(OrderResponseDTO response) throws JsonProcessingException {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(201)
                .withBody(OrderMapper.toJson(response))
                .withHeaders(responseHeaders());
    }

    private APIGatewayProxyResponseEvent buildErrorResponse(Exception e) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(500)
                .withBody(String.format("{\"error\":\"%s\"}", e.getMessage()))
                .withHeaders(responseHeaders());
    }

    private Map<String, String> responseHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("X-Custom-Header", "application/json");
        headers.put("X-Powered-By", "AWS Lambda Powertools");
        return headers;
    }
}