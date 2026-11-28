package org.game.scheisseRenderer.UI.menus;

import org.game.input.Input;
import org.game.input.InputCondition;
import org.game.scheisseRenderer.UI.UI;
import org.game.server.client.Client;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;

public class GameUI {

    private final UI ui = new UI();

    private final Map<MenuType, GameMenu> menus = new EnumMap<>(MenuType.class);
    private final Deque<MenuType> history = new ArrayDeque<>();

    // Menu changes are queued and applied once per frame, after the UI has updated.
    // This stops a click from triggering several switches or hitting the new menu's
    // buttons in the same frame, and avoids changing menus while the UI is iterating.
    private final Queue<Runnable> pending = new ArrayDeque<>();

    private MenuType current;

    public GameUI() {
        menus.put(MenuType.START, new StartMenu(this));
        menus.put(MenuType.WORLD_SELECTOR, new WorldSelectorMenu(this));
        menus.put(MenuType.WORLD_CREATOR, new WorldCreatorMenu(this));
        menus.put(MenuType.SERVER_SELECTOR, new ServerSelectorMenu(this));
        menus.put(MenuType.HUD, new GameHUD(this));
        menus.put(MenuType.MAIN, new MainMenu(this));

        menus.values().forEach(GameMenu::awake);

        // The single escape binding for the whole UI
        Input.add_to_input_map(GLFW.GLFW_KEY_ESCAPE, InputCondition.PRESS, this::escape_pressed);

        show(MenuType.START);
    }

    // ---- Public API: this is all the menus need ----

    /** Open a menu, remembering the current one so back() returns to it. */
    public void open(MenuType type) {
        pending.add(() -> {
            if (type == current) return;
            history.push(current);
            show(type);
        });
    }

    /** Go to a menu and forget the history (e.g. entering the game, quitting to title). */
    public void open_root(MenuType type) {
        pending.add(() -> {
            history.clear();
            show(type);
        });
    }

    /** Return to the previous menu, if there is one. */
    public void back() {
        pending.add(() -> {
            if (!history.isEmpty()) show(history.pop());
        });
    }

    public void update() {
        if (current != null) menus.get(current).update();
        ui.update_ui();

        Runnable change;
        while ((change = pending.poll()) != null) change.run();
    }

    public UI get_ui() { return ui; }
    public MenuType get_current() { return current; }

    // ---- Internals ----

    private void escape_pressed() {
        pending.add(() -> menus.get(current).on_back_pressed());
    }

    private void show(MenuType type) {
        if (current != null) menus.get(current).set_active(false);
        current = type;
        GameMenu menu = menus.get(type);
        menu.set_active(true);
        menu.on_open();
    }

    public void upon_client_connection(Client client) {
        for (var menu : menus.values()) {
            menu.upon_client_connection(client);
        }
    }
}