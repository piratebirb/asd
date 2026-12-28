package autokit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

final class KitScreen extends Screen {
    private static final int PER_PAGE = 6;
    private final KitRunner runner;
    private int page;

    KitScreen(KitRunner runner) {
        super(Component.literal("Auto Kit"));
        this.runner = runner;
    }

    @Override
    protected void init() {
        int x = width / 2 - 120;
        addRenderableWidget(Button.builder(Component.literal("Enchants..."),
                b -> minecraft.setScreen(new EnchantScreen(this))).bounds(5, 5, 100, 20).build());
        String duration = Settings.checkDuration ? "Duration: ON" : "Duration: OFF";
        addRenderableWidget(Button.builder(Component.literal(duration), b -> {
            Settings.toggleDuration();
            rebuildWidgets();
        }).bounds(width - 105, 5, 100, 20).build());
        EditBox name = new EditBox(font, x, 30, 160, 20, Component.literal("Kit name"));
        name.setMaxLength(24);
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.literal("Save inventory"), b -> {
            String n = name.getValue().trim();
            if (n.isEmpty()) return;
            Presets.save(minecraft, n);
            rebuildWidgets();
        }).bounds(x + 165, 30, 90, 20).build());

        List<String> names = new ArrayList<>(Presets.load().keySet());
        int pages = Math.max(1, (names.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);
        int y = 60;
        for (int i = page * PER_PAGE; i < Math.min(names.size(), (page + 1) * PER_PAGE); i++) {
            String n = names.get(i);
            addRenderableWidget(Button.builder(Component.literal("Make kit: " + n), b -> {
                onClose();
                runner.start(minecraft, n);
            }).bounds(x, y, 140, 20).build());
            addRenderableWidget(Button.builder(Component.literal(n.equals(Sorter.active) ? "Sort: ON" : "Sort: OFF"), b -> {
                Sorter.active = n.equals(Sorter.active) ? null : n; // one preset at a time
                rebuildWidgets();
            }).bounds(x + 145, y, 55, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Delete"), b -> {
                minecraft.setScreen(new ConfirmScreen(yes -> {
                    if (yes) {
                        Presets.delete(n);
                        if (n.equals(Sorter.active)) Sorter.active = null;
                    }
                    minecraft.setScreen(this);
                }, Component.literal("Delete kit \"" + n + "\"?"), Component.literal("This cannot be undone.")));
            }).bounds(x + 205, y, 50, 20).build());
            y += 23;
        }
        if (pages > 1) {
            addRenderableWidget(Button.builder(Component.literal("Next page"), b -> {
                page = (page + 1) % pages;
                rebuildWidgets();
            }).bounds(x, y, 100, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
