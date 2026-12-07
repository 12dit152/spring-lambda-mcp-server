package com.samardash.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LambdaWireTest {
    @Test void answersToolCallInsideAnApiGatewayV1Envelope() throws Exception {
        var mapper = new ObjectMapper();
        var request = Map.of("path", "/mcp", "httpMethod", "POST",
                "multiValueHeaders", Map.of("Content-Type", List.of("application/json"),
                        "Accept", List.of("application/json, text/event-stream")),
                "requestContext", Map.of("stage", "dev", "identity", Map.of("sourceIp", "127.0.0.1")),
                "body", """
                        {"jsonrpc":"2.0","id":5,"method":"tools/call","params":{"name":"draw_palette","arguments":{}}}
                        """);
        var context = mock(Context.class);
        when(context.getAwsRequestId()).thenReturn("mcp-wire-test");
        when(context.getRemainingTimeInMillis()).thenReturn(30000);
        var output = new ByteArrayOutputStream();
        new LambdaHandler().handleRequest(new ByteArrayInputStream(mapper.writeValueAsBytes(request)), output, context);
        var gateway = mapper.readTree(output.toString(StandardCharsets.UTF_8));
        assertEquals(200, gateway.path("statusCode").asInt());
        var rpc = mapper.readTree(gateway.path("body").asString());
        assertEquals(5, rpc.path("id").asInt());
        var result = mapper.readTree(rpc.at("/result/content/0/text").asString());
        assertEquals(5, result.path("colors").size());
    }
}
