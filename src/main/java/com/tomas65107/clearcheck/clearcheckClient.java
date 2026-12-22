package com.tomas65107.clearcheck;

import com.tomas65107.clearcheck.ui.SandboxingWarningScreen;
import com.tomas65107.managers.DirectoryManager;
import com.tomas65107.managers.TokenManager;
import com.tomas65107.networking.JoinHandshake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import static net.neoforged.neoforge.network.PacketDistributor.sendToServer;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = clearcheck.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = clearcheck.MODID, value = Dist.CLIENT)
public class clearcheckClient {
    static boolean firstClientTickPassed = false;

    public clearcheckClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        String serverIp = Minecraft.getInstance().getCurrentServer() != null
                ? Minecraft.getInstance().getCurrentServer().ip
                : "singleplayer";

        if (serverIp.equals("singleplayer")) return;

        clearcheck.LOGGER.debug("Joined server: " + serverIp);

        if (Configs.CONSENT_GIVEN.isFalse()) {
            clearcheck.LOGGER.warn("Consent has not been given, not interfering with normal join code. Please restart Minecraft and give consent!");
            return;
        }
        if (TokenManager.retrieveForServer(serverIp) != null) {
            sendToServer(new JoinHandshake(InfoCollector.getMods(), InfoCollector.getResourcePacks(), InfoCollector.getUserInfo(), TokenManager.retrieveForServer(serverIp)));
        } else {
            sendToServer(new JoinHandshake(InfoCollector.getMods(), InfoCollector.getResourcePacks(), InfoCollector.getUserInfo(), "not_stated"));
        }

    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (DirectoryManager.IS_SANDBOXED) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.screen instanceof TitleScreen && !firstClientTickPassed) {
                minecraft.setScreen(new SandboxingWarningScreen());
                firstClientTickPassed = true;
            }
        }
    }

    public static void renderServerIcon(int top, int left, int width, GuiGraphics guiGraphics, String ip, int mouseX, int mouseY) {
        int iconX =  left + width - 21;
        int iconY = top + 5;

        boolean savedTokenForServer = TokenManager.retrieveForServer(ip) != null;
        if (!savedTokenForServer) return;

        guiGraphics.blit(
                ResourceLocation.fromNamespaceAndPath("clearcheck", "textures/gui/icon_id.png"),
                iconX,
                iconY,
                0,
                0,
                16,
                16,
                16,
                16
        );

        if (mouseX >= iconX+3 && mouseX <= iconX+7 + 10 && mouseY >= iconY+4 && mouseY <= iconY+3 + 10) {

            assert Minecraft.getInstance().screen != null;
            Minecraft.getInstance().screen.setTooltipForNextRenderPass(
                    Component.translatable("gui.clearcheck.token_saved")
            );
        }
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
    }
}
