package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class ButtonView extends View {

    Texture texture;
    BitmapFont bitmapFont;

    String text;

    float textX;
    float textY;

    public ButtonView(float x, float y, float width, float height, BitmapFont font, String texturePath, String text) {
        super(x, y, width, height);

        this.text = text;
        this.bitmapFont = font;
        texture = new Texture(texturePath);
        layoutText();
    }

    public ButtonView(float x, float y, float width, float height, String texturePath) {
        super(x, y, width, height);
        texture = new Texture(texturePath);
    }

    private void layoutText() {
        if (bitmapFont == null || text == null) {
            return;
        }
        GlyphLayout glyphLayout = new GlyphLayout(bitmapFont, text);
        textX = x + (width - glyphLayout.width) / 2;
        textY = y + (height + glyphLayout.height) / 2;
    }

    public void setText(String text) {
        this.text = text;
        layoutText();
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
        if (bitmapFont != null) {
            bitmapFont.draw(batch, text, textX, textY);
        }
    }

    @Override
    public void dispose() {
        texture.dispose();
        if (bitmapFont != null) {
            bitmapFont.dispose();
        }
    }
}
