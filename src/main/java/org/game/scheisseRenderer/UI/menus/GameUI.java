package org.game.scheisseRenderer.UI.menus;

import org.game.input.Input;
import org.game.input.InputCondition;
import org.game.scheisseRenderer.UI.UI;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.server.client.Client;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class GameUI {

    private final UI ui = new UI();

    private final Map<MenuType, GameMenu> menus = new EnumMap<>(MenuType.class);

    // Open menus, bottom first. The last element is the top of the stack.
    private final List<GameMenu> stack = new ArrayList<>();

    // Menu changes are queued and applied once per frame, after the UI has updated.
    // This stops a click from triggering several changes, hitting the newly opened
    // menu's buttons in the same frame, or changing the stack while it is iterated.
    private final Queue<Runnable> pending = new ArrayDeque<>();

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

        open_root(MenuType.START);
        apply_pending();   // so the first frame already has a menu showing
    }

    // ---- Public API: this is all the menus need ----

    /** Put a menu on top of the stack. Whatever is below stays open (and visible, unless the new one is a SCREEN). */
    public void open(MenuType type) {
        pending.add(() -> push(type));
    }

    /** Swap the top menu for another one. */
    public void replace(MenuType type) {
        pending.add(() -> {
            pop();
            push(type);
        });
    }

    /** Close every open menu and open this one (e.g. entering the game, quitting to title). */
    public void open_root(MenuType type) {
        pending.add(() -> {
            while (!stack.isEmpty()) pop();
            push(type);
        });
    }

    /** Close the top menu. The bottom menu can't be closed this way. */
    public void back() {
        pending.add(() -> {
            if (stack.size() > 1) pop();
        });
    }

    public void update() {
        // Every visible menu runs its own logic (so the HUD stays live behind the pause menu)...
        for (int i = first_visible(); i < stack.size(); i++) {
            stack.get(i).update();
        }

        // ...but only menus that aren't blocked get hover and click handling. Top first.
        List<UI_Menu> interactive = new ArrayList<>();
        for (int i = stack.size() - 1; i >= first_interactive(); i--) {
            interactive.addAll(stack.get(i).get_menus());
        }
        ui.update_ui(interactive);

        apply_pending();
    }

    public void draw() {
        // Bottom to top, so later menus paint over earlier ones.
        List<UI_Menu> visible = new ArrayList<>();
        for (int i = first_visible(); i < stack.size(); i++) {
            visible.addAll(stack.get(i).get_menus());
        }
        ui.draw_menus(visible);
    }

    public void upon_client_connection(Client client) {
        for (GameMenu menu : menus.values()) {
            menu.upon_client_connection(client);
        }
    }

    public void upon_client_disconnection(Client client) {
        for (GameMenu menu : menus.values()) menu.upon_client_disconnection(client);
    }

    public UI get_ui() { return ui; }
    public MenuType get_current() { return stack.isEmpty() ? null : top().get_type(); }
    public boolean is_open(MenuType type) { return stack.contains(menus.get(type)); }

    // ---- Internals ----

    private GameMenu top() { return stack.get(stack.size() - 1); }

    private void apply_pending() {
        Runnable change;
        while ((change = pending.poll()) != null) change.run();
    }

    private void escape_pressed() {
        pending.add(() -> {
            if (!stack.isEmpty()) top().on_back_pressed();
        });
    }

    private void push(MenuType type) {
        GameMenu menu = menus.get(type);
        if (stack.contains(menu)) return;           // already open somewhere in the stack

        if (!stack.isEmpty()) top().on_covered();

        stack.add(menu);
        menu.get_menus().forEach(m -> m.set_active(true));
        menu.on_open();
    }

    private void pop() {
        if (stack.isEmpty()) return;

        GameMenu closed = stack.remove(stack.size() - 1);
        closed.get_menus().forEach(m -> m.set_active(false));
        closed.on_close();

        if (!stack.isEmpty()) top().on_uncovered();
    }

    /** Lowest stack index that is drawn: the highest SCREEN menu, or 0 if there is none. */
    private int first_visible() {
        for (int i = stack.size() - 1; i >= 0; i--) {
            if (stack.get(i).get_layer() == GameMenu.Layer.SCREEN) return i;
        }
        return 0;
    }

    /** Lowest stack index that still receives input: the highest MODAL or SCREEN menu, or 0. */
    private int first_interactive() {
        for (int i = stack.size() - 1; i >= 0; i--) {
            if (stack.get(i).get_layer() != GameMenu.Layer.OVERLAY) return i;
        }
        return 0;
    }

    public boolean is_top(GameMenu menu) {
        return !stack.isEmpty() && top() == menu;
    }

    public boolean is_visible(GameMenu menu) {
        int index = stack.indexOf(menu);
        return index >= 0 && index >= first_visible();
    }

    /** True if nothing modal or fullscreen sits above this menu, so clicks and keys should reach it. */
    public boolean is_interactive(GameMenu menu) {
        int index = stack.indexOf(menu);
        return index >= 0 && index >= first_interactive();
    }
}