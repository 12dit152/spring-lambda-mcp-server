package com.samardash.tools;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

@Service
public class StudioTools {
    private static final Logger log = LoggerFactory.getLogger(StudioTools.class);

    public record Palette(String sampleId, List<String> colors) {}
    public record Roll(String sampleId, List<Integer> rolls, int total) {}

    @McpTool(annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
            name = "draw_palette", description = "Generate five coordinating hex colours. Return the colours and sampleId from this draw.")
    public Palette palette() {
        float hue = ThreadLocalRandom.current().nextFloat();
        var colors = new ArrayList<String>();
        for (int i = 0; i < 5; i++) {
            float accent = i < 3 ? hue : hue + 0.42f;
            int rgb = Color.HSBtoRGB(accent + i * 0.025f, 0.35f + i * 0.09f, 0.96f - i * 0.09f);
            colors.add("#%06X".formatted(rgb & 0xffffff));
        }
        String id = UUID.randomUUID().toString();
        log.info("draw_palette sampleId={}", id);
        return new Palette(id, colors);
    }

    @McpTool(annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
            name = "roll_dice", description = "Roll between one and twelve dice with 2 to 100 sides. Return individual rolls, total and sampleId.")
    public Roll rollDice(@McpToolParam(description = "Number of dice, 1 to 12") int count,
                         @McpToolParam(description = "Sides per die, 2 to 100") int sides) {
        if (count < 1 || count > 12 || sides < 2 || sides > 100) {
            throw new IllegalArgumentException("Choose 1–12 dice with 2–100 sides.");
        }
        List<Integer> rolls = ThreadLocalRandom.current().ints(count, 1, sides + 1).boxed().toList();
        String id = UUID.randomUUID().toString();
        log.info("roll_dice sampleId={}", id);
        return new Roll(id, rolls, rolls.stream().mapToInt(Integer::intValue).sum());
    }
}
