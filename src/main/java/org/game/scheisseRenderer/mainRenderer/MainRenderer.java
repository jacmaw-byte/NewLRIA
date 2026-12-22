package org.game.scheisseRenderer.mainRenderer;

import org.Constants;
import org.game.Time;
import org.game.input.Input;
import org.game.scheisseRenderer.image.Sprite;
import org.joml.Matrix3f;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.main.Main;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.*;

public class MainRenderer {
    private static MainRenderer instance;

    private long window;
    public String window_name;

    private PracticalScreen practical_screen;
    private LightingHandler lighting_handler;

    //private Callback debugProc;
    private GameLoop loop;

    public void start(String window_name){
        this.window_name = window_name;
        // Setup an error callback. The default implementation
        // will print the error message in System.err.
        GLFWErrorCallback.createPrint(System.err).set();

        if (!glfwInit()){
            throw new IllegalStateException("Unable to initiate GLFW");
        }

        System.out.println(GLFW.glfwGetVersionString());
        System.out.println(GLFW.glfwGetPlatform());

        // Configure GLFW
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);

        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);

        // Create glfw window
        window = glfwCreateWindow(Constants.SCR_WIDTH, Constants.SCR_HEIGHT, window_name, NULL, NULL);

        Input.set_callbacks(window);

        // Make the OpenGl context current
        glfwMakeContextCurrent(window);
        // Disable v-sync
        glfwSwapInterval(0);

        //Make the window visible
        glfwShowWindow(window);

        // Start context
        GL.createCapabilities();

        //debugProc = GLUtil.setupDebugMessageCallback();

        glClearColor(0.0f, 0.0f, 0.0f, 0.0f);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        practical_screen = new PracticalScreen();
        lighting_handler = new LightingHandler();

        Sprite.init_shader();
    }

    public void start_render_loop(){
        Time.last_time = 0.0f;

        while (!glfwWindowShouldClose(window)){

            // Poll for window events
            Input.pre_polling();
            glfwPollEvents();
            Input.execute_inputs(window);

            Time.elapsed_time = glfwGetTime();
            Time.update_delta_time();

            // Clears the framebuffer
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            loop.loop();

            glfwSwapBuffers(window);

            lighting_handler.occlusion_map.clear();
        }

        // Free the window callbacks and destroy the window
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);

        practical_screen.get_texture().destroy();

        // Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();

        // Terminate the Server
        if (Main.client != null)
            Main.client.enqueue_disconnect();
    }

    public void quit_game() {
        glfwSetWindowShouldClose(window, true);
    }

    public static MainRenderer get_instance(){
        if (instance == null){
            instance = new MainRenderer();
        }

        return instance;
    }

    public long get_window(){
        return window;
    }
    public PracticalScreen get_screen(){
        return practical_screen;
    }
    public LightingHandler get_lighting_handler(){
        return lighting_handler;
    }

    public void set_render_loop(GameLoop loop) {
        this.loop = loop;
    }
}