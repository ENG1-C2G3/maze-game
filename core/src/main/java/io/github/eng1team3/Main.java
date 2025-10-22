package io.github.eng1team3;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.screens.GameScreen;

public class Main extends Game {

    private SpriteBatch batch;

    @Override
    public void create(){
        batch = new SpriteBatch();
        this.setScreen(new GameScreen(this));
    }

    @Override
    public void render(){
        super.render();
    }

    public SpriteBatch getBatch(){
        return this.batch;
    }

    public void setBatch(SpriteBatch batch) {
        this.batch = batch;
    }

}
