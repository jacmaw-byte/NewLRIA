package org.main;

import org.Constants;
import org.game.input.Input;
import org.game.scheisseRenderer.UI.UI_Button;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.scheisseRenderer.UI.menus.GameUI;
import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.game.scheisseRenderer.UI.UI;
import org.game.server.client.Client;
import org.game.server.server.HostServer;
import org.game.server.server.Server;
import org.joml.Vector2f;

import java.awt.*;

public class Main {

    public static GameUI ui;
    public static Client client;

    public static void main(String[] args){
        Input.start();

        MainRenderer.get_instance().start("LRIA");

        ui = new GameUI();

        MainRenderer.get_instance().set_render_loop(Main::ui_render_loop);

        MainRenderer.get_instance().start_render_loop();
    }

    public static void ui_render_loop() {
        ui.update();
        ui.get_ui().draw_ui();
    }
}
