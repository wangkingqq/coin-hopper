package io.github.arnabmaji19.coinman;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

public class CoinMan extends ApplicationAdapter {

	private static final float TIP_BUTTON_WIDTH_RATIO = 0.66f;
	private static final float TIP_BUTTON_HEIGHT_RATIO = 0.1f;
	private static final float TIP_BUTTON_BOTTOM_MARGIN_RATIO = 0.18f;
	private static final String CONNECT_BUTTON_TEXT = "Connect Wallet";
	private static final String TIP_BUTTON_TEXT = "Tip Author 0.1 SOL";

	private GameSate gameSate;
	private final TipHandler tipHandler;

	private SpriteBatch batch;
	private Texture backgroundTexture;
	private BitmapFont scoreBitmap;
	private BitmapFont tipButtonBitmap;
	private BitmapFont tipStatusBitmap;
	private Music backgroundMusic;
	private final GlyphLayout glyphLayout = new GlyphLayout();

	private int screenHeight;
	private int screenWidth;
	private Rectangle tipButtonBounds;
	private String tipStatusMessage = "";
	private String connectStatusMessage = "";

	private Man man;
	private CoinMaker coinMaker;
	private BombMaker bombMaker;
	private ScoreBoard scoreBoard;

	public CoinMan() {
		this(null);
	}

	public CoinMan(TipHandler tipHandler) {
		this.tipHandler = tipHandler;
	}

	@Override
	public void create () {
		batch = new SpriteBatch();
        // get screen screenHeight and screenWidth
        screenHeight = Gdx.graphics.getHeight();
        screenWidth = Gdx.graphics.getWidth();
		backgroundTexture = new Texture("bg.png"); // create background image to display on screen
		if (Gdx.files.internal("music.mp3").exists()) {
			backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
			backgroundMusic.setLooping(true);
			backgroundMusic.setVolume(0.4f);
			backgroundMusic.play();
		}

			// create score bitmap for displaying score on screen
			scoreBitmap = new BitmapFont();
			scoreBitmap.setColor(Color.WHITE);
			scoreBitmap.getData().scale(5);
			tipButtonBitmap = new BitmapFont();
			tipButtonBitmap.setColor(Color.WHITE);
			tipButtonBitmap.getData().scale(2.2f);
			tipStatusBitmap = new BitmapFont();
			tipStatusBitmap.setColor(Color.WHITE);
			tipStatusBitmap.getData().scale(1.6f);

			float buttonWidth = screenWidth * TIP_BUTTON_WIDTH_RATIO;
			float buttonHeight = screenHeight * TIP_BUTTON_HEIGHT_RATIO;
			float buttonX = (screenWidth - buttonWidth) / 2.0f;
			float buttonY = screenHeight * TIP_BUTTON_BOTTOM_MARGIN_RATIO;
			tipButtonBounds = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);

				if (tipHandler != null && !tipHandler.isWalletConnected()) {
					gameSate = GameSate.CONNECT_WALLET;
				} else {
					createNewGame(); // create new instance of the game
				}
			}

	@Override
	public void render () {
		batch.begin();

		batch.draw(backgroundTexture, 0, 0, screenWidth, screenHeight); // draw background image to the screen

				if (gameSate.equals(GameSate.CONNECT_WALLET)) {
					if (tipHandler == null || tipHandler.isWalletConnected()) {
						createNewGame();
						batch.end();
						return;
					}

					drawConnectWalletScreen();

					if (Gdx.input.justTouched()) {
						float touchX = Gdx.input.getX();
						float touchY = screenHeight - Gdx.input.getY();

						if (tipButtonBounds.contains(touchX, touchY)) {
							connectStatusMessage = "Open your wallet, then return to start.";
							tipHandler.onWalletConnectRequested();
						}
					}

					batch.end();
					return;
				}

				if (gameSate.equals(GameSate.GAME_OVER)){
					drawMan(man.getGameOverTexture()); // draw game over texture for man
					displayScoreBoard(); // display final score board
					drawTipButton();

				if (Gdx.input.justTouched()) {
					float touchX = Gdx.input.getX();
					float touchY = screenHeight - Gdx.input.getY();

					if (tipButtonBounds.contains(touchX, touchY)) {
						if (tipHandler != null) {
							tipStatusMessage = "Opening wallet to tip 0.1 SOL...";
							tipHandler.onTipRequested();
						} else {
							tipStatusMessage = "Wallet tip is unavailable on this device.";
						}
					} else {
						createNewGame(); // tap outside button starts a new game
					}
				}

				batch.end();
				return;
			}

		coinMaker.createObjectInInterval(); // create coins in a certain interval
		bombMaker.createObjectInInterval(); // create bombs in a certain interval

		drawMovingObjects(coinMaker); // draw coins on screen
		drawMovingObjects(bombMaker); // draw bombs on screen


		man.animateCharacter(); // change man character in every interval

		if (Gdx.input.justTouched()) man.jump(); // move man upwards upon touch

		man.move(); // let the man jump or fall off the gravity

		//draw man on the screen
		drawMan(man.getTexture());

		// look for object collision
        checkForCollision(coinMaker); // look for collision with coin
        checkForCollision(bombMaker); // look for collision with bomb

		displayScoreBoard(); // display score on screen

		batch.end();
	}

	private void displayScoreBoard(){
		scoreBitmap.draw(batch, scoreBoard.getScore() + "", 30.0f, 100.0f);
	}

	private void drawTipButton() {
		drawActionButton(TIP_BUTTON_TEXT, tipStatusMessage);
	}

	private void drawConnectWalletScreen() {
		glyphLayout.setText(scoreBitmap, "Connect wallet to start");
		float titleX = (screenWidth - glyphLayout.width) / 2.0f;
		float titleY = tipButtonBounds.y + tipButtonBounds.height + 130.0f;
		scoreBitmap.draw(batch, glyphLayout, titleX, titleY);

		glyphLayout.setText(tipStatusBitmap, "Gameplay stays locked until a wallet is connected.");
		float subtitleX = (screenWidth - glyphLayout.width) / 2.0f;
		float subtitleY = titleY - 48.0f;
		tipStatusBitmap.draw(batch, glyphLayout, subtitleX, subtitleY);

		drawActionButton(CONNECT_BUTTON_TEXT, connectStatusMessage);
	}

	private void drawActionButton(String buttonText, String statusMessage) {
		batch.setColor(0f, 0f, 0f, 0.72f);
		batch.draw(backgroundTexture, tipButtonBounds.x, tipButtonBounds.y, tipButtonBounds.width, tipButtonBounds.height);
		batch.setColor(Color.WHITE);
		float border = 4.0f;
		batch.draw(backgroundTexture, tipButtonBounds.x, tipButtonBounds.y + tipButtonBounds.height - border, tipButtonBounds.width, border);
		batch.draw(backgroundTexture, tipButtonBounds.x, tipButtonBounds.y, tipButtonBounds.width, border);
		batch.draw(backgroundTexture, tipButtonBounds.x, tipButtonBounds.y, border, tipButtonBounds.height);
		batch.draw(backgroundTexture, tipButtonBounds.x + tipButtonBounds.width - border, tipButtonBounds.y, border, tipButtonBounds.height);

		glyphLayout.setText(tipButtonBitmap, buttonText);
		float labelX = tipButtonBounds.x + (tipButtonBounds.width - glyphLayout.width) / 2.0f;
		float labelY = tipButtonBounds.y + (tipButtonBounds.height + glyphLayout.height) / 2.0f;
		tipButtonBitmap.draw(batch, glyphLayout, labelX, labelY);

		if (!statusMessage.isEmpty()) {
			glyphLayout.setText(tipStatusBitmap, statusMessage);
			float statusX = (screenWidth - glyphLayout.width) / 2.0f;
			float statusY = tipButtonBounds.y + tipButtonBounds.height + 45.0f;
			tipStatusBitmap.draw(batch, glyphLayout, statusX, statusY);
		}
	}

	private void drawMan(Texture texture){
		if (texture == null) return;
		batch.draw(texture, man.getXPosition(), man.getYPosition());
	}

	private void createNewGame(){
		man = new Man(screenHeight, screenWidth); // create man object
		coinMaker = new CoinMaker(screenHeight, screenWidth); // create CoinMaker for creating coins
		bombMaker = new BombMaker(screenHeight, screenWidth); // create BombMake for creating bombs
		scoreBoard = new ScoreBoard(); // create scoreboard to track scores
		gameSate = GameSate.RUNNING; // initial game state
		tipStatusMessage = "";
		connectStatusMessage = "";
	}

	private void checkForCollision(MovingObjectMaker movingObjectMaker){
	    // create rectangle for man's current position
        Rectangle manRectangle = new Rectangle(
                man.getXPosition(),
                man.getYPosition(),
                man.getManWidth(),
                man.getManHeight());

        // look for collision
		List<MovingObject> movingObjectList = movingObjectMaker.getMovingObjects();
        for (MovingObject object : movingObjectList){
            // create rectangle for current object
            Rectangle movingObjectRectangle = new Rectangle(
                    object.getXPosition(),
                    object.getYPosition(),
                    object.getObjectWidth(),
                    object.getObjectWidth()
            );

            // if current object collides with man
            if (Intersector.overlaps(manRectangle, movingObjectRectangle)){
            	if (object instanceof Coin){ // if its a coin
					scoreBoard.increaseScore(); // increase score
				} else { // if it is a bomb
					gameSate = GameSate.GAME_OVER; // change game state to Game Over
				}
            	movingObjectList.remove(object); // remove collided object from screen
            }
        }

    }
	
	@Override
	public void dispose () {
		batch.dispose();
		backgroundTexture.dispose();
		if (backgroundMusic != null) {
			backgroundMusic.dispose();
		}
		scoreBitmap.dispose();
		tipButtonBitmap.dispose();
		tipStatusBitmap.dispose();
	}

	@Override
	public void pause() {
		if (backgroundMusic != null && backgroundMusic.isPlaying()) {
			backgroundMusic.pause();
		}
	}

	@Override
	public void resume() {
		if (backgroundMusic != null && !backgroundMusic.isPlaying()) {
			backgroundMusic.play();
		}
	}

	private void drawMovingObjects(MovingObjectMaker objectMaker){
		// move all existing objects along negative x axis
		for (MovingObject object : objectMaker.getMovingObjects()){
			batch.draw(object.getTexture(), object.getXPosition(), object.getYPosition()); //display object texture
			object.moveAlongXAxis(); // move coin position for next iteration
			objectMaker.removeLaterIfNecessary(object); // mark coin to be removed later
		}
		objectMaker.removeUnnecessaryObjects();
	}

	private enum GameSate { CONNECT_WALLET, RUNNING, GAME_OVER}

}
