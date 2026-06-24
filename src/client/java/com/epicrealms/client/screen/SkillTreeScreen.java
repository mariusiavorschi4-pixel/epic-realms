package com.epicrealms.client.screen;

import com.epicrealms.client.ClientPlayerData;
import com.epicrealms.network.payload.UnlockSkillPayload;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

public class SkillTreeScreen extends Screen {

    private Skill hoveredSkill = null;

    public SkillTreeScreen() {
        super(Text.literal("Skill Tree"));
    }

    @Override
    protected void init() {
        RPGClass playerClass = ClientPlayerData.rpgClass;
        if (playerClass == null) return;

        List<Skill> classSkills = getSkillsForClass(playerClass);
        int startX = (width - 360) / 2;
        int baseY = 80;

        for (int i = 0; i < classSkills.size(); i++) {
            Skill skill = classSkills.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = startX + col * 185;
            int y = baseY + row * 80;

            boolean unlocked = ClientPlayerData.unlockedSkills.contains(skill);
            boolean canUnlock = !unlocked && ClientPlayerData.skillPoints > 0
                    && ClientPlayerData.level >= skill.getRequiredLevel()
                    && (skill.getTier() == 1 || hasTier1Skill(playerClass));

            Skill finalSkill = skill;
            ButtonWidget btn = ButtonWidget.builder(Text.literal(unlocked ? "§aUnlocked" : (canUnlock ? "§eUnlock" : "§cLocked")),
                    b -> {
                        if (canUnlock) {
                            ClientPlayNetworking.send(new UnlockSkillPayload(finalSkill.name()));
                        }
                    }).dimensions(x + 110, y + 30, 70, 18).build();
            addDrawableChild(btn);
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        RPGClass playerClass = ClientPlayerData.rpgClass;
        if (playerClass == null) {
            context.drawCenteredTextWithShadow(textRenderer, "§cNo class selected!", width / 2, height / 2, 0xFFFFFF);
            super.render(context, mouseX, mouseY, delta);
            return;
        }

        // Header
        context.drawCenteredTextWithShadow(textRenderer,
                "§l" + playerClass.getDisplayName() + " Skill Tree", width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7Level: §e" + ClientPlayerData.level +
                        " §7| Skill Points: §a" + ClientPlayerData.skillPoints,
                width / 2, 26, 0xFFFFFF);

        List<Skill> classSkills = getSkillsForClass(playerClass);
        int startX = (width - 360) / 2;
        int baseY = 80;
        hoveredSkill = null;

        for (int i = 0; i < classSkills.size(); i++) {
            Skill skill = classSkills.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = startX + col * 185;
            int y = baseY + row * 80;

            boolean unlocked = ClientPlayerData.unlockedSkills.contains(skill);
            boolean canUnlock = !unlocked && ClientPlayerData.skillPoints > 0
                    && ClientPlayerData.level >= skill.getRequiredLevel()
                    && (skill.getTier() == 1 || hasTier1Skill(playerClass));

            int bgColor = unlocked ? 0x8000AA00 : canUnlock ? 0x80AAAA00 : 0x80333333;
            int borderColor = unlocked ? 0xFF00FF00 : canUnlock ? 0xFFFFFF00 : 0xFF555555;

            context.fill(x, y, x + 180, y + 54, bgColor);
            context.drawBorder(x, y, 180, 54, borderColor);

            context.drawTextWithShadow(textRenderer, "§l" + skill.getDisplayName(), x + 5, y + 5, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "§7Tier " + skill.getTier() +
                    " | Req. Lv." + skill.getRequiredLevel(), x + 5, y + 18, 0xAAAAAA);

            String descLine = skill.getDescription();
            if (descLine.length() > 36) descLine = descLine.substring(0, 33) + "...";
            context.drawTextWithShadow(textRenderer, "§8" + descLine, x + 5, y + 30, 0x888888);

            if (mouseX >= x && mouseX <= x + 180 && mouseY >= y && mouseY <= y + 54) {
                hoveredSkill = skill;
            }
        }

        // Tooltip for hovered skill
        if (hoveredSkill != null) {
            context.fill(mouseX + 4, mouseY - 10, mouseX + 280, mouseY + 20, 0xEE000000);
            context.drawBorder(mouseX + 4, mouseY - 10, 276, 30, 0xFFAAAAAA);
            context.drawTextWithShadow(textRenderer, "§e" + hoveredSkill.getDisplayName(), mouseX + 8, mouseY - 6, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "§7" + hoveredSkill.getDescription(), mouseX + 8, mouseY + 6, 0xAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private boolean hasTier1Skill(RPGClass playerClass) {
        return ClientPlayerData.unlockedSkills.stream()
                .anyMatch(s -> s.getRequiredClass() == playerClass && s.getTier() == 1);
    }

    private List<Skill> getSkillsForClass(RPGClass playerClass) {
        return Arrays.stream(Skill.values())
                .filter(s -> s.getRequiredClass() == playerClass)
                .toList();
    }
}