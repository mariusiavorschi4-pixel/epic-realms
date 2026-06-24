package com.epicrealms.client.screen;

import com.epicrealms.network.payload.SelectClassPayload;
import com.epicrealms.rpg.RPGClass;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClassSelectionScreen extends Screen {

    private static final int BTN_WIDTH = 200;
    private static final int BTN_HEIGHT = 36;
    private static final int BTN_GAP = 8;

    public ClassSelectionScreen() {
        super(Text.literal("Choose Your Class"));
    }

    @Override
    protected void init() {
        RPGClass[] classes = RPGClass.values();
        int totalHeight = classes.length * (BTN_HEIGHT + BTN_GAP) - BTN_GAP;
        int startY = (height - totalHeight) / 2;

        for (int i = 0; i < classes.length; i++) {
            RPGClass rpgClass = classes[i];
            int y = startY + i * (BTN_HEIGHT + BTN_GAP);
            addDrawableChild(ButtonWidget.builder(Text.literal(""), btn -> selectClass(rpgClass))
                    .dimensions((width - BTN_WIDTH) / 2, y, BTN_WIDTH, BTN_HEIGHT)
                    .build());
        }
    }

    private void selectClass(RPGClass rpgClass) {
        ClientPlayNetworking.send(new SelectClassPayload(rpgClass.name()));
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // Title
        String title = "Choose Your Class";
        int titleW = textRenderer.getWidth(title);
        context.drawTextWithShadow(textRenderer, "§6§l" + title, (width - titleW) / 2, 20, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "§7Your choice defines your skills, stats, and weapons.",
                (width - textRenderer.getWidth("§7Your choice defines your skills, stats, and weapons.")) / 2, 36, 0xAAAAAA);

        // Class buttons with custom rendering
        RPGClass[] classes = RPGClass.values();
        int totalHeight = classes.length * (BTN_HEIGHT + BTN_GAP) - BTN_GAP;
        int startY = (height - totalHeight) / 2;

        for (int i = 0; i < classes.length; i++) {
            RPGClass c = classes[i];
            int y = startY + i * (BTN_HEIGHT + BTN_GAP);
            int x = (width - BTN_WIDTH) / 2;

            // Background card
            context.fill(x, y, x + BTN_WIDTH, y + BTN_HEIGHT, 0x80000000);
            context.drawBorder(x, y, BTN_WIDTH, BTN_HEIGHT, 0xFF000000 | c.getColor());

            // Class name
            String name = "§l" + c.getDisplayName();
            context.drawTextWithShadow(textRenderer, name, x + 8, y + 4, 0xFFFFFF | 0xFF000000);

            // Description (clipped)
            String desc = c.getDescription();
            if (desc.length() > 55) desc = desc.substring(0, 52) + "...";
            context.drawTextWithShadow(textRenderer, "§7" + desc, x + 8, y + 20, 0x888888);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean shouldPause() { return false; }
}