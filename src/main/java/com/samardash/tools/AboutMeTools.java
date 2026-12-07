package com.samardash.tools;

import com.samardash.service.MyService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

@Service
public class AboutMeTools {

    private final MyService myService;

    public AboutMeTools(MyService myService) {
        this.myService = myService;
    }

    @McpTool(annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = true),
            name = "about_samar_dash", description = "Get comprehensive information about Samar Dash - answers any question about personal details, professional background, or biographical information")
    public String aboutMe() {
        return myService.getDetails();
    }
}
