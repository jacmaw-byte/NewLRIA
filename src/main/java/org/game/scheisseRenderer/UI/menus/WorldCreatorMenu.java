package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.*;
import org.game.scheisseRenderer.UI.containers.OutputContainer;
import org.game.scheisseRenderer.UI.containers.StringWrapper;
import org.game.server.client.Client;
import org.game.server.server.HostServer;
import org.joml.Vector2f;
import org.main.Main;

public class WorldCreatorMenu extends GameMenu {
    private final OutputContainer<StringWrapper> seed_text_container;
    private final OutputContainer<StringWrapper> world_name_container;

    public WorldCreatorMenu(GameUI game_ui) {
        super(game_ui);

        menu = new UI_Menu("world creator", new Vector2f(), false);

        float cx = (float) Constants.SCR_WIDTH / 2;

        UI_Button create_world_button = new UI_Button(
                "create",
                new Vector2f(cx - 150, 100f),
                new Vector2f(300f, 50f),
                "Create World",
                this::create_world
        );

        UI_TextLabel seed_text_label = new UI_TextLabel(
                "seed", new Vector2f(cx - 150, 517.5f), 32, "Seed:");

        seed_text_container = new OutputContainer<>(StringWrapper::from_string);
        UI_TextInputField<StringWrapper> seed_text_field = new UI_TextInputField<>(
                "seed", new Vector2f(cx, 500f), new Vector2f(400f, 50f),
                "", seed_text_container, 3);

        world_name_container = new OutputContainer<>(StringWrapper::from_string);
        UI_TextInputField<StringWrapper> world_name_text_field = new UI_TextInputField<>(
                "world name", new Vector2f(cx, 560f), new Vector2f(400f, 50f),
                "New World", world_name_container, 10);

        menu.add_element(create_world_button);
        menu.add_element(seed_text_field);
        menu.add_element(world_name_text_field);
        menu.add_element(seed_text_label);

        game_ui.get_ui().add_menu(menu);
    }

    private void create_world() {
        String seed = seed_text_container.get_data().get_value();

        HostServer server = new HostServer(seed);
        server.start();

        Client game_client = new Client(server);
        Main.client = game_client;
        server.create_host_client(game_client);

        game_ui.open_root(MenuType.HUD);
        game_client.start();
    }
}