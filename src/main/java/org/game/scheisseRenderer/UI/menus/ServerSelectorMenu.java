package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.*;
import org.game.scheisseRenderer.UI.containers.OutputContainer;
import org.game.scheisseRenderer.UI.containers.StringWrapper;
import org.game.server.client.Client;
import org.game.server.client.RemoteServerConnection;
import org.joml.Vector2f;
import org.main.Main;
import org.types.Pair;

import java.io.IOException;

public class ServerSelectorMenu extends GameMenu {
    private final OutputContainer<StringWrapper> ip_container;

    public ServerSelectorMenu(GameUI game_ui) {
        super(game_ui, MenuType.SERVER_SELECTOR, Layer.MODAL);

        menu = new UI_Menu("Server Selector", new Vector2f(), false);

        float cx = (float) Constants.SCR_WIDTH / 2;

        UI_TextLabel ip_address_label = new UI_TextLabel(
                "ip address label", new Vector2f(cx - 50, 517.5f), 32, "ip:");

        add_button(
                "Join Server",
                new Vector2f(cx - 150, 100f),
                new Vector2f(300f, 50f),
                this::join_server
        );

        ip_container = add_text_input(
                "",
                new Vector2f(cx, 500f),
                new Vector2f(400f, 50f),
                3,
                StringWrapper::from_string
        ).get_second();


        menu.add_element(ip_address_label);

        game_ui.get_ui().add_menu(menu);
    }

    private void join_server() {
        RemoteServerConnection server = new RemoteServerConnection();
        Client client = new Client(server);

        try {
            server.connect(ip_container.get_data().get_value(), 25565, client);
        } catch (IOException e) {
            // Stay on this menu instead of crashing the game
            System.out.println("Could not connect: " + e.getMessage());
            return;
        }

        Main.client = client;
        game_ui.open_root(MenuType.HUD);
        client.start();
    }
}