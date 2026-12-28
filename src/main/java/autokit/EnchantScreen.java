package autokit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;

import java.util.Comparator;

/** Pick which enchantments have to match. */
final class EnchantScreen extends Screen {
    private final Screen parent;
    private int page;

    EnchantScreen(Screen parent) {
        super(Component.literal("Enchants to check"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        var all = minecraft.player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .sorted(Comparator.comparing(h -> h.value().description().getString()))
                .toList();
        int rows = Math.max(1, (height - 65) / 22);
        int perPage = rows * 2;
        int pages = Math.max(1, (all.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        for (int i = page * perPage; i < Math.min(all.size(), (page + 1) * perPage); i++) {
            var holder = all.get(i);
            String id = holder.getRegisteredName();
            int n = i - page * perPage;
            String label = (Settings.enchants.contains(id) ? "[ON] " : "[off] ")
                    + holder.value().description().getString();
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                if (!Settings.enchants.remove(id)) Settings.enchants.add(id);
                Settings.saveEnchants();
                rebuildWidgets();
            }).bounds(width / 2 - 155 + (n % 2) * 160, 30 + (n / 2) * 22, 150, 20).build());
        }

        int y = height - 26;
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(width / 2 - 155, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All on"), b -> {
            all.forEach(h -> Settings.enchants.add(h.getRegisteredName()));
            Settings.saveEnchants();
            rebuildWidgets();
        }).bounds(width / 2 - 80, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("All off"), b -> {
            Settings.enchants.clear();
            Settings.saveEnchants();
            rebuildWidgets();
        }).bounds(width / 2 - 5, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Page " + (page + 1) + "/" + pages), b -> {
            page = (page + 1) % pages;
            rebuildWidgets();
        }).bounds(width / 2 + 75, y, 80, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
