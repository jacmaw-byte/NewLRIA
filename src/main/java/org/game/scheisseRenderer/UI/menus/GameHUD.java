package org.game.scheisseRenderer.UI.menus;

import org.game.Time;
import org.game.globalStats.StatManager;
import org.game.input.InputCondition;
import org.game.player.client.ClientPlayer;
import org.game.scheisseRenderer.UI.UI_Inventory;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.scheisseRenderer.UI.UI_TextLabel;
import org.game.server.client.Client;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

import static org.Constants.SCR_HEIGHT;

public class GameHUD extends GameMenu {
    private static final int SLOT_SIZE = 70;
    private static final double FRAME_LOG_RATE = 0.5;
    private static final String FPS_PLACEHOLDER = "fps: ";

    // Lives as long as the menu
    private final UI_TextLabel fps_counter;

    // Lives as long as a client session: created on connection, removed on disconnection
    private UI_TextLabel coords;
    private UI_Inventory ui_inventory;
    private ClientPlayer player;

    private StatManager<Double> frame_stats = new StatManager<>();
    private double frame_time_counter = 0.0;

    public GameHUD(GameUI game_ui) {
        super(game_ui, MenuType.HUD, Layer.OVERLAY);

        menu = new UI_Menu("HUD", new Vector2f(), false);

        fps_counter = add_label(FPS_PLACEHOLDER, new Vector2f(100, SCR_HEIGHT - 50), 30);
    }

    @Override
    public void awake() {
        // Registered once. Input has no way to remove callbacks, so this checks the
        // current session instead of binding to one inventory.
        add_key_input(GLFW.GLFW_KEY_E, InputCondition.PRESS, this::toggle_inventory);
    }

    // ---- Session lifecycle ----

    @Override
    public void upon_client_connection(Client client) {
        player = client.get_player();

        float hotbar_width = player.get_inventory().hotbar_length * SLOT_SIZE;

        ui_inventory = add_inventory(
                player.get_inventory(),
                new Vector2f(centre_x(hotbar_width), SCR_HEIGHT - SLOT_SIZE),
                SLOT_SIZE
        );

        coords = add_label("x: 0 y: 0", new Vector2f(100, SCR_HEIGHT - 100), 30);
    }

    @Override
    public void upon_client_disconnection(Client client) {
        remove(ui_inventory);
        remove(coords);

        ui_inventory = null;
        coords = null;
        player = null;

        frame_stats = new StatManager<>();
        frame_time_counter = 0.0;
        fps_counter.set_text(FPS_PLACEHOLDER);
    }

    // ---- Per frame ----

    @Override
    public void update() {
        update_fps_counter();

        if (player == null) return;   // between sessions

        Vector2f position = player.get_position().floor();
        coords.set_text("x: " + (int) position.x + " y: " + (int) position.y);
    }

    private void update_fps_counter() {
        frame_time_counter += Time.delta_time;
        frame_stats.update(1 / Time.delta_time);

        if (frame_time_counter > FRAME_LOG_RATE) {
            Double low = frame_stats.get_1_percent_low();
            fps_counter.set_text("1% lows: " + (low != null ? low.intValue() : 0));
            frame_time_counter = 0.0;
        }
    }

    // ---- Input ----

    private void toggle_inventory() {
        // Not in a world, or the pause menu is open over the HUD
        if (ui_inventory == null || !is_interactive()) return;

        ui_inventory.toggle_inventory();
    }

    // Escape in-game opens the main (pause) menu
    @Override
    public void on_back_pressed() {
        game_ui.open(MenuType.MAIN);
    }
}