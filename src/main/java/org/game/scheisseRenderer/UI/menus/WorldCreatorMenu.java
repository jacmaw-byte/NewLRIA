package org.game.scheisseRenderer.UI.menus;

import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.scheisseRenderer.UI.UI_TextInputField;
import org.game.scheisseRenderer.UI.containers.OutputContainer;
import org.game.scheisseRenderer.UI.containers.StringWrapper;
import org.game.server.client.Client;
import org.game.server.server.HostServer;
import org.joml.Vector2f;
import org.main.Main;

import static org.Constants.SCR_WIDTH;

public class WorldCreatorMenu extends GameMenu {
    private final OutputContainer<StringWrapper> seed_container;
    private final OutputContainer<StringWrapper> world_name_container;

    public WorldCreatorMenu(GameUI game_ui) {
        super(game_ui, MenuType.WORLD_CREATOR, Layer.SCREEN);

        menu = new UI_Menu("world creator", new Vector2f(), false);

        float cx = SCR_WIDTH / 2f;

        add_label("Seed:", new Vector2f(cx - 150, 517.5f), 32);

        seed_container = add_text_input_centre_x("", 500, new Vector2f(400f, 50f),
                3, StringWrapper::from_string).get_second();

        world_name_container = add_text_input_centre_x("New World", 560, new Vector2f(400f, 50f),
                3, StringWrapper::from_string).get_second();

        add_button_centre_x("Create World", 100f, new Vector2f(300f, 50f), this::create_world);
    }

    private void create_world() {
        String seed = seed_container.get_data().get_value();

        HostServer server = new HostServer(seed);
        server.start();

        Client game_client = new Client(server);
        Main.client = game_client;
        server.create_host_client(game_client);

        game_ui.open_root(MenuType.HUD);
        game_client.start();
    }
}