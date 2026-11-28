package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.Time;
import org.game.globalStats.StatManager;
import org.game.player.common.inventory.Inventory;
import org.game.scheisseRenderer.UI.UI_Inventory;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.scheisseRenderer.UI.UI_TextLabel;
import org.game.server.client.Client;
import org.joml.Vector2f;

public class GameHUD extends GameMenu {
    private final UI_TextLabel fps_counter;

    private final double frame_log_rate = 0.5;
    private double frame_time_counter = 0.0;

    private final StatManager<Double> frame_stats = new StatManager<>();

    private Inventory inventory;
    private UI_Inventory ui_inventory;

    public GameHUD(GameUI game_ui) {
        super(game_ui);

        menu = new UI_Menu("HUD", new Vector2f(), false);
        fps_counter = new UI_TextLabel(
                "fps",
                new Vector2f(100, Constants.SCR_HEIGHT - 50),
                30,
                "fps: "
        );

        menu.add_element(fps_counter);
        game_ui.get_ui().add_menu(menu);
    }

    @Override
    public void upon_client_connection(Client client) {
        inventory = client.get_player().get_inventory();

        int slot_size = 70;

        menu = new UI_Menu(
                "hotbar",
                new Vector2f(Constants.SCR_WIDTH / 2f - inventory.hotbar_length * slot_size,
                        Constants.SCR_HEIGHT - slot_size),
                true
        );

        ui_inventory = new UI_Inventory(
                "inventory",
                inventory,
                new Vector2f(),
                slot_size
        );

        menu.add_element(ui_inventory);

        game_ui.get_ui().add_menu(menu);
    }

    @Override
    public void update() {
        frame_time_counter += Time.delta_time;
        frame_stats.update(1 / Time.delta_time);

        if (frame_time_counter > frame_log_rate) {
            Double low = frame_stats.get_1_percent_low();
            fps_counter.set_text("1% lows: " + (low != null ? low.intValue() : 0));
            frame_time_counter = 0.0;
        }
    }

    // Escape in-game opens the main (pause) menu
    @Override
    public void on_back_pressed() {
        game_ui.open(MenuType.MAIN);
    }
}