package dev.relism.polymerizednetherores;

import eu.pb4.polymer.resourcepack.api.ResourcePackBuilder;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class NetherOreResources {
    private static final int BACKGROUND_THRESHOLD = 12;

    private NetherOreResources() {
    }

    public static void populatePack(ResourcePackBuilder builder, Logger logger) {
        MinecraftServer server = PolymerizedNetherOres.getServer();
        if (server == null) {
            logger.warn("Server instance not available for resource generation.");
            return;
        }

        ResourceManager resourceManager = server.getResourceManager();
        BufferedImage baseTexture = readTexture(resourceManager, NetherOreRegistry.getBaseTexture(), logger);
        if (baseTexture == null) {
            logger.warn("Missing base netherrack texture. Skipping texture generation.");
            return;
        }

        for (NetherOreRegistry.NetherOreEntry entry : NetherOreRegistry.getEntries()) {
            byte[] modelJson = buildModelJson(entry);
            byte[] blockstateJson = buildBlockstateJson(entry);
            byte[] texture = buildOverlayTexture(resourceManager, baseTexture, entry, logger);

            if (texture == null) {
                logger.warn("Skipping texture for {} due to missing source texture.", entry.sourceId());
                continue;
            }

            builder.addData("assets/" + PolymerizedNetherOres.MOD_ID + "/models/block/" + entry.netherId().getPath() + ".json", modelJson);
            builder.addData("assets/" + PolymerizedNetherOres.MOD_ID + "/blockstates/" + entry.netherId().getPath() + ".json", blockstateJson);
            builder.addData("assets/" + PolymerizedNetherOres.MOD_ID + "/textures/block/" + entry.netherId().getPath() + ".png", texture);
        }
    }

    private static byte[] buildModelJson(NetherOreRegistry.NetherOreEntry entry) {
        String json = "{"
                + "\"parent\":\"minecraft:block/cube_all\","
                + "\"textures\":{\"all\":\"" + PolymerizedNetherOres.MOD_ID + ":block/" + entry.netherId().getPath() + "\"}"
                + "}";
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildBlockstateJson(NetherOreRegistry.NetherOreEntry entry) {
        String json = "{"
                + "\"variants\":{\"\":{\"model\":\"" + PolymerizedNetherOres.MOD_ID + ":block/" + entry.netherId().getPath() + "\"}}"
                + "}";
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildOverlayTexture(ResourceManager resourceManager, BufferedImage baseTexture, NetherOreRegistry.NetherOreEntry entry, Logger logger) {
        BufferedImage oreTexture = readTexture(resourceManager, entry.sourceTexture(), logger);
        if (oreTexture == null) {
            return null;
        }

        BufferedImage scaledOverlay = scaleTo(oreTexture, baseTexture.getWidth(), baseTexture.getHeight());
        int backgroundColor = mostCommonColor(scaledOverlay);
        BufferedImage overlayMask = extractOverlay(scaledOverlay, backgroundColor);

        BufferedImage output = new BufferedImage(baseTexture.getWidth(), baseTexture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = output.createGraphics();
        graphics.drawImage(baseTexture, 0, 0, null);
        graphics.drawImage(overlayMask, 0, 0, null);
        graphics.dispose();

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(output, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            logger.warn("Failed to encode texture for {}.", entry.sourceId(), e);
            return null;
        }
    }

    private static BufferedImage readTexture(ResourceManager resourceManager, Identifier textureId, Logger logger) {
        try {
            Resource resource = resourceManager.getResource(textureId).orElse(null);
            if (resource == null) {
                return null;
            }
            try (InputStream stream = resource.getInputStream()) {
                return ImageIO.read(stream);
            }
        } catch (IOException e) {
            logger.warn("Failed to read texture {}.", textureId, e);
            return null;
        }
    }

    private static BufferedImage scaleTo(BufferedImage input, int width, int height) {
        if (input.getWidth() == width && input.getHeight() == height) {
            return input;
        }
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.drawImage(input, 0, 0, width, height, null);
        graphics.dispose();
        return scaled;
    }

    private static int mostCommonColor(BufferedImage image) {
        Map<Integer, Integer> counts = new HashMap<>();
        int width = image.getWidth();
        int height = image.getHeight();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int argb = image.getRGB(x, y);
                int alpha = (argb >> 24) & 0xFF;
                if (alpha == 0) {
                    continue;
                }
                counts.merge(argb & 0x00FFFFFF, 1, Integer::sum);
            }
        }

        int maxCount = -1;
        int color = 0x000000;
        for (var entry : counts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                color = entry.getKey();
            }
        }
        return color;
    }

    private static BufferedImage extractOverlay(BufferedImage image, int backgroundRgb) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage overlay = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        int bgR = (backgroundRgb >> 16) & 0xFF;
        int bgG = (backgroundRgb >> 8) & 0xFF;
        int bgB = backgroundRgb & 0xFF;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int argb = image.getRGB(x, y);
                int alpha = (argb >> 24) & 0xFF;
                if (alpha == 0) {
                    continue;
                }
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int diff = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                if (diff <= BACKGROUND_THRESHOLD) {
                    continue;
                }
                overlay.setRGB(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
            }
        }

        return overlay;
    }
}
