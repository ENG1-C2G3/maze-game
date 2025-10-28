package io.maze.screens;

import com.badlogic.gdx.maps.MapObjects;
import io.maze.core.CollisionChecker;
import io.maze.entities.Guard;
import io.maze.entities.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.maze.core.Main;
import io.maze.objects.Exam;

public class GameScreen implements Screen {
    final Main game;

    private final FitViewport viewport;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final OrthographicCamera camera;

    private final Player player;
    private final Exam exam;

    private final MapObjects collisionObjects;
    private final MapObjects objectObjects;
    private final MapObjects checkpointObjects;

    private final Guard evilnpc;

    private boolean npcMovingOnXAxis;

    public GameScreen(final Main game){
        this.game = game;

        String mapFilePath = "map/testTileMap.tmx";
        this.map = new TmxMapLoader().load(mapFilePath);
        this.mapRenderer = new OrthogonalTiledMapRenderer(map, 1 / 16f);
        this.collisionObjects = map.getLayers().get("Collision").getObjects();
        this.objectObjects = map.getLayers().get("Objects").getObjects();
        this.checkpointObjects = map.getLayers().get("Checkpoints").getObjects();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, 16, 9);

        viewport = new FitViewport(16,9,camera);

        player = new Player();
        exam = new Exam("test1");
        exam.setPosition(objectObjects);

        player.setX(viewport.getWorldWidth() / 2f - 1 / 2f);
        player.setY(viewport.getWorldHeight() / 2f - 1 / 2f);

        player.updateSpritePositions();

        evilnpc = new Guard();

        evilnpc.setX(viewport.getWorldWidth() / 2f - 1 / 2f);
        evilnpc.setY(viewport.getWorldHeight() / 2f - 1 / 2f);

        evilnpc.updateSpritePositions();

        npcMovingOnXAxis = true;
    }

    @Override
    public void show(){

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);

        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void render(float delta) {
        input();
        logic();
        draw();
    }

    private void input() {
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            // Set the player's velocity
            // Set the sprite corresponding to the direction of key press down
            player.setActiveSprite(player.getBackSprite());
            player.setDeltaY(player.getSpeed() * delta);
            player.setDeltaX(0);

            if (!CollisionChecker.isColliding(player, collisionObjects)) {
                player.getActiveSprite().translateY(player.getDeltaY());
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            player.setActiveSprite(player.getFrontSprite());
            player.setDeltaY(-player.getSpeed() * delta);
            player.setDeltaX(0);

            if (!CollisionChecker.isColliding(player, collisionObjects)) {
                player.getActiveSprite().translateY(player.getDeltaY());
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            player.setActiveSprite(player.getLeftSprite());
            player.setDeltaX(-player.getSpeed() * delta);
            player.setDeltaY(0);

            if (!CollisionChecker.isColliding(player, collisionObjects)) {
                player.getActiveSprite().translateX(player.getDeltaX());
            }

        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            player.setActiveSprite(player.getRightSprite());
            player.setDeltaX(player.getSpeed() * delta);
            player.setDeltaY(0);

            if (!CollisionChecker.isColliding(player, collisionObjects)) {
                player.getActiveSprite().translateX(player.getDeltaX());
            }
        }

        // Temporary: Return to main menu on interaction
        if (Gdx.input.isKeyPressed(Input.Keys.E)) {
            if (CollisionChecker.isColliding(player, objectObjects)) {
                game.setScreen(new MainMenu(game));
            }
        }
    }

    private void logic() {
        float delta = Gdx.graphics.getDeltaTime();

        if (CollisionChecker.isColliding(player, checkpointObjects)) {
            player.setSpawnPoint(player.getX(), player.getY());
        }
        // NPC movement

        // true if moving right, false if moving left
        if (npcMovingOnXAxis){
            evilnpc.setActiveSprite(evilnpc.getRightSprite());
            evilnpc.setDeltaX(evilnpc.getSpeed() * delta);
            evilnpc.setDeltaY(0);
            evilnpc.getActiveSprite().translateX(evilnpc.getDeltaX());

            if (CollisionChecker.isColliding(evilnpc, collisionObjects)){
                npcMovingOnXAxis = false;
            }
        } else{
            evilnpc.setActiveSprite(evilnpc.getLeftSprite());
            evilnpc.setDeltaX(-evilnpc.getSpeed() * delta);
            evilnpc.setDeltaY(0);
            evilnpc.getActiveSprite().translateX(evilnpc.getDeltaX());

            if (CollisionChecker.isColliding(evilnpc, collisionObjects)){
                npcMovingOnXAxis = true;
            }
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);

        mapRenderer.setView(camera);
        mapRenderer.render();

        viewport.getCamera().position.set(player.getCenterX(), player.getCenterY(), 0);
        viewport.getCamera().update();

        viewport.apply();
        game.getBatch().setProjectionMatrix(viewport.getCamera().combined);

        player.setX(player.getActiveSprite().getX());
        player.setY(player.getActiveSprite().getY());

        evilnpc.setX(evilnpc.getActiveSprite().getX());
        evilnpc.setY(evilnpc.getActiveSprite().getY());

        game.getBatch().begin();

        player.updateSpritePositions();
        evilnpc.updateSpritePositions();

        player.getActiveSprite().draw(game.getBatch());
        evilnpc.getActiveSprite().draw(game.getBatch());
        exam.getSprite().draw(game.getBatch());

        game.getBatch().end();
    }

    @Override
    public void dispose() {
        game.getBatch().dispose();
        player.dispose();

        map.dispose();
        mapRenderer.dispose();
    }
}
