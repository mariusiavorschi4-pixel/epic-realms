package com.epicrealms.client.hud;

import com.epicrealms.EpicRealms;
import com.epicrealms.client.ClientPlayerData;
import com.epicrealms.client.screen.SkillTreeScreen;
import com.epicrealms.network.payload.UnlockSkillPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class RPGHudRenderer {

    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(
            Identifier.of(EpicRealms.MOD_ID, "main"));

    public static final KeyBinding SKILL_TREE_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.epicrealms.skill_tree", GLFW.GLFW_KEY_K, CATEGORY));

    public static void initialize() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.STATUS_BARS,
                Identifier.of(EpicRealms.MOD_ID, "rpg_hud"),
                (context, tickCounter) -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    if (client.player == null || ClientPlayerData.rpgClass == null) return;

                    int screenW = context.getScaledWindowWidth();
                    int screenH = context.getScaledWindowHeight();

                    // Class + level badge (top-left)
                    String classLabel = "§l" + ClientPlayerData.rpgClass.getDisplayName()
                            + " §r§7Lv." + ClientPlayerData.level;
                    context.drawTextWithShadow(client.textRenderer, classLabel, 4, 4, 0xFFFFFF);

                    // XP bar (top-left, below class)
                    int xpBarW = 80;
                    int xpFill = (int) (xpBarW * ClientPlayerData.getXpPercent());
                    context.fill(4, 17, 4 + xpBarW, 23, 0x80000000);
                    context.fill(4, 17, 4 + xpFill, 23, 0xFF00CCFF);
                    context.drawTextWithShadow(client.textRenderer,
                            "§bXP " + ClientPlayerData.xp + "/" + ClientPlayerData.xpToNext, 4, 25, 0xFFFFFF);

                    // Mana bar (above hotbar, centered)
                    if (ClientPlayerData.maxMana > 0) {
                        int barW = 80;
                        int barX = (screenW - barW) / 2;
                        int barY = screenH - 32;
                        int manaFill = (int) (barW * ClientPlayerData.getManaPercent());
                        context.fill(barX, barY, barX + barW, barY + 6, 0x80000000);
                        context.fill(barX, barY, barX + manaFill, barY + 6, 0xFF3399FF);
                        String manaLabel = "§9" + ClientPlayerData.mana + "/" + ClientPlayerData.maxMana;
                        int labelW = client.textRenderer.getWidth(manaLabel);
                        context.drawTextWithShadow(client.textRenderer, manaLabel,
                                (screenW - labelW) / 2, barY - 10, 0xFFFFFF);
                    }

                    // Skill points notification
                    if (ClientPlayerData.skillPoints > 0) {
                        String spNotif = "§a✦ " + ClientPlayerData.skillPoints + " Skill Point(s) — Press K";
                        int notifW = client.textRenderer.getWidth(spNotif);
                        context.drawTextWithShadow(client.textRenderer, spNotif,
                                (screenW - notifW) / 2, screenH - 55, 0xFFFFFF);
                    }
                });

        // Keybinding handler
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (SKILL_TREE_KEY.wasPressed() && client.player != null && ClientPlayerData.rpgClass != null) {
                client.setScreen(new SkillTreeScreen());
            }
        });
    }
}