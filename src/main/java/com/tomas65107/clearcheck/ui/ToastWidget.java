package com.tomas65107.clearcheck.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.awt.*;

import static com.tomas65107.helpers.ColorHelper.rgb;
import static com.tomas65107.helpers.ColorHelper.withAlpha;

public class ToastWidget extends AbstractWidget {

    private final ResourceLocation image;

    private int imageWidth = 16;
    private int imageHeight = 16;
    private final MultiLineTextWidget text;
    private int BACKGROUND_COLOR = rgb(Color.BLACK);

    private static final int CORNER_SIZE = 4;
    private static final int PADDING = 8;

    public ToastWidget(
            ResourceLocation image,
            Component message,
            int bgcolor
    ) {
        this(image, message, bgcolor, 0, 0, Math.min(740, Minecraft.getInstance().screen.width - 100));
    }

    public ToastWidget(
            ResourceLocation image,
            Component message,
            int bgcolor,
            int x,
            int y,
            int width
    ) {
        super(x, y, width, 1, Component.empty());

        if (bgcolor != -1) BACKGROUND_COLOR = bgcolor;

        BACKGROUND_COLOR = withAlpha(BACKGROUND_COLOR, 50);

        this.image = image;

        if (this.image == null) {
            imageWidth = 0;
            imageHeight = 0;
        }

        this.text = new MultiLineTextWidget(message, Minecraft.getInstance().font)
                .setCentered(false)
                .setMaxWidth(this.width - imageWidth - 20);

        this.setHeight(Math.max(text.getHeight(), imageHeight) + PADDING * 2);
    }

    private void renderBackground(GuiGraphics graphics, int height) {
        int x = getX();
        int y = getY();
        int width = this.width;

        // Main background
        graphics.fill(
                x,
                y + CORNER_SIZE,
                x + width,
                y + height - CORNER_SIZE,
                BACKGROUND_COLOR
        );

        // Pixelated rounded corners
        graphics.fill(x + 2, y + 1, x + width - 2, y + 2, BACKGROUND_COLOR);
        graphics.fill(x + 1, y + 2, x + width - 1, y + 3, BACKGROUND_COLOR);
        graphics.fill(x, y + 3, x + width, y + CORNER_SIZE, BACKGROUND_COLOR);
        graphics.fill(x, y + height - CORNER_SIZE, x + width, y + height - 3, BACKGROUND_COLOR);
        graphics.fill(x + 1, y + height - 3, x + width - 1, y + height - 2, BACKGROUND_COLOR);
        graphics.fill(x + 2, y + height - 2, x + width - 2, y + height - 1, BACKGROUND_COLOR);
    }

    @Override
    protected void renderWidget(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        int textHeight = text.getHeight();
        int totalHeight = Math.max(textHeight, imageHeight) + PADDING * 2;
        renderBackground(graphics, totalHeight);

        int imageX = getX() + PADDING;
        int imageY = getY() + (totalHeight - imageHeight) / 2;

        int textX = getX() + imageWidth + PADDING * 2;
        int textY = getY() + (totalHeight - textHeight) / 2;
        if (this.image == null) textX = imageX;

        if (this.image != null) {
            graphics.blit(
                    image,
                    imageX,
                    imageY,
                    0,
                    0,
                    imageWidth,
                    imageHeight,
                    imageWidth,
                    imageHeight
            );
        }
        text.setPosition(textX, textY);
        text.render(graphics, mouseX, mouseY, partialTick);
    }
    @Override
    protected void updateWidgetNarration(
            net.minecraft.client.gui.narration.NarrationElementOutput output
    ) {
        defaultButtonNarrationText(output);
    }

}