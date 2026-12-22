package com.tomas65107.clearcheck.ui;

import com.tomas65107.managers.ColorsManager;
import com.tomas65107.managers.DirectoryManager;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.tomas65107.clearcheck.Configs.SUPPRESS_SANDBOXING_SCREEN;
import static com.tomas65107.helpers.ColorHelper.rgb;

public class SandboxingWarningScreen extends Screen {

    private int timer = 140;
    private Button acceptbutton = Button.builder(Component.empty(), b -> {
        SUPPRESS_SANDBOXING_SCREEN.set(true);
        SUPPRESS_SANDBOXING_SCREEN.save();
        try {
            Files.createDirectories(Path.of(DirectoryManager.CLEARCHECK_DIR));
        } catch (IOException e) {
            throw new RuntimeException("Directory creation failed after manual intervention", e);
        }
        this.onClose();
    }).width(200).build();

    public SandboxingWarningScreen() {
        super(Component.empty());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (timer > 0) {
            acceptbutton.active = false;
            acceptbutton.setMessage(Component.literal(
                    Component.translatable("gui.clearcheck.acknowledge_sandbox").getString() + " ("+((timer/20)+1)+")"
            ).withStyle(ChatFormatting.GRAY));

            timer--;
        } else {
            acceptbutton.active = true;

            acceptbutton.setMessage(Component.translatable("gui.clearcheck.acknowledge_sandbox").withColor(rgb(ColorsManager.ERROR)));
        }
    }

    @Override
    protected void init() {
        super.init();

        LinearLayout layout = LinearLayout.vertical().spacing(8);
        layout.defaultCellSetting().alignHorizontallyCenter();

        layout.addChild(new StringWidget(Component.translatable("gui.clearcheck.sandbox_screen.title").withStyle(ChatFormatting.BOLD), this.font));
        layout.addChild(new MultiLineTextWidget(Component.translatable("gui.clearcheck.sandbox_screen.message"), this.font).setCentered(true).setMaxWidth(this.width - 90));

        layout.addChild(new ToastWidget(
                ResourceLocation.fromNamespaceAndPath("clearcheck", "textures/gui/sprites/icon_warning.png"),
                Component.translatable("gui.clearcheck.toast.no_access_to_outside_tokens").withColor(rgb(ColorsManager.HEADER_WARNING)),
                rgb(ColorsManager.HEADER_WARNING)
        ));

        layout.addChild(new ToastWidget(
                ResourceLocation.fromNamespaceAndPath("clearcheck", "textures/gui/sprites/icon_info.png"),
                Component.translatable("gui.clearcheck.toast.keeping_sandbox_on").withColor(rgb(ColorsManager.HEADER)),
                rgb(ColorsManager.HEADER)
        ));

        layout.addChild(Button.builder(Component.translatable("gui.clearcheck.open_website"), n -> Util.getPlatform().openUri("https://docs.tomas65107.dev/clearcheck/sandboxing")).width(200).build());

        LinearLayout buttonLayout = LinearLayout.horizontal().spacing(8);
        buttonLayout.addChild(Button.builder(Component.translatable("menu.quit"), b -> {
            Minecraft.getInstance().stop();
        }).width(100).build());
        buttonLayout.addChild(acceptbutton);
        layout.addChild(buttonLayout);

        layout.arrangeElements();
        layout.setPosition(this.width / 2 - layout.getWidth() / 2, this.height / 2 - layout.getHeight() / 2);
        layout.visitWidgets(this::addRenderableWidget);
    }
}
