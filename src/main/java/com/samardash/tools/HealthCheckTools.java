package com.samardash.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

@Service
public class HealthCheckTools {

    @McpTool(annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
            name = "health_check", description = "Health check tool for mcp server")
    public String healthCheck() {
        return "Healthy";
    }
}
