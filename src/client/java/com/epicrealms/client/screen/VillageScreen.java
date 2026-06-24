package com.epicrealms.client.screen;

import com.epicrealms.network.payload.VillageBuildPayload;
import com.epicrealms.village.BuildingType;
import com.epicrealms.village.VillageData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VillageScreen extends Screen {

    private VillageData village;

    public VillageScreen(VillageData village) {
        super(Text.literal("Village Management"));
        this.village = village;
    }

    @Override
    protected void init() {
        BuildingType[] buildings = BuildingType.values();
        int startX = (width - 380) / 2;
        int baseY = 90;

        for (int i = 0; i < buildings.length; i++) {
            BuildingType type = buildings[i];
            int y = baseY + i * 44;
            BuildingType finalType = type;
            addDrawableChild(ButtonWidget.builder(Text.literal("§eBuild"), btn -> {
                ClientPlayNetworking.send(new VillageBuildPayload(finalType.name()));
            }).dimensions(startX + 295, y + 10, 55, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // Header
        context.drawCenteredTextWithShadow(textRenderer, "§6§l" + village.getName(), width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7Villagers: §a" + village.getVillagerCount() + "/" + village.getMaxVillagers(),
                width / 2, 26, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7Total Buildings: §e" + village.getBuildings().values().stream().mapToInt(Integer::intValue).sum(),
                width / 2, 38, 0xFFFFFF);

        // Column headers
        int startX = (width - 380) / 2;
        context.drawTextWithShadow(textRenderer, "§7Building", startX + 8, 72, 0xAAAAAA);
        context.drawTextWithShadow(textRenderer, "§7Count", startX + 170, 72, 0xAAAAAA);
        context.drawTextWithShadow(textRenderer, "§7Cost", startX + 220, 72, 0xAAAAAA);

        BuildingType[] buildings = BuildingType.values();
        int baseY = 90;
        for (int i = 0; i < buildings.length; i++) {
            BuildingType type = buildings[i];
            int y = baseY + i * 44;

            context.fill(startX, y, startX + 380, y + 38, 0x80000000);
            context.drawBorder(startX, y, 380, 38, 0xFF444444);

            context.drawTextWithShadow(textRenderer, "§f" + type.getDisplayName(), startX + 8, y + 5, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "§8" + type.getDescription(), startX + 8, y + 18, 0x888888);
            context.drawTextWithShadow(textRenderer,
                    "§e" + village.getBuildingCount(type), startX + 175, y + 12, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer,
                    "§7" + type.getCostString(), startX + 220, y + 12, 0xAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }
}