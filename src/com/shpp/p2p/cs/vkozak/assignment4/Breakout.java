package com.shpp.p2p.cs.vkozak.assignment4;

import acm.graphics.GLabel;
import acm.graphics.GObject;
import acm.graphics.GOval;
import acm.graphics.GRect;
import acm.util.RandomGenerator;

import java.awt.*;
import java.awt.event.MouseEvent;

public class Breakout extends SuperWindowProgram {

    /**
     * Width and height of application window in pixels
     */
    public static final int APPLICATION_WIDTH = 400;
    public static final int APPLICATION_HEIGHT = 600;

    private static final int NUMBER_OF_FPS = 50;
    /* The amount of time to pause between frames (48fps). */
    private static final double PAUSE_TIME = 1000.0 / NUMBER_OF_FPS;

    /**
     * Dimensions of the paddle
     */
    private static final int PADDLE_WIDTH = 60;
    private static final int PADDLE_HEIGHT = 10;

    /**
     * Offset of the paddle up from the bottom
     */
    private static final int PADDLE_Y_OFFSET = 30;

    /**
     * Number of bricks per row
     */
    private static final int NBRICKS_PER_ROW = 10;

    /**
     * Number of rows of bricks
     */
    private static final int NBRICK_ROWS = 10;

    /**
     * Separation between bricks
     */
    private static final int BRICK_SEP = 4;

    /**
     * Height of a brick
     */
    private static final int BRICK_HEIGHT = 8;

    /**
     * Offset of the top brick row from the top
     */
    private static final int BRICK_Y_OFFSET = 70;
    private static final int SIZE_OF_TEXT = 20;

    /**
     * Number of turns
     */
    private static int NTURNS = 3;

    /**
     * Paddle
     */
    public static GRect PADDLE;

    /**
     * Color of paddle
     */
    private static final Color COLOR_OF_PADDLE = Color.BLACK;

    /**
     * Selected object of mouse pressed
     */
    private static GObject MOUSE_PRESSED_SELECTED_OBJECT;

    /**
     * Offset between mouse pressed and paddle
     */
    private static double OFFSET_PADDLE_AND_MOUSE_PRESSED;

    /**
     * Ball
     */
    private static GOval BALL;

    /**
     * Ball color
     */
    private static final Color COLOR_OF_BALL = Color.BLACK;

    /**
     * Radius of the ball in pixels
     */
    private static final int BALL_RADIUS = 10;

    /**
     * Ball's component of movement X
     */
    private static double BALL_VX;

    /**
     * Ball's component of movement Y
     */
    private static double BALL_VY = +3.0;

    /**
     * Array of colors for bricks
     */
    private static final Color[] ARRAY_OF_COLORS = {Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN};

    /**
     * Number of blocks available at program
     */
    private static int NUMBER_OF_BLOCKS = NBRICKS_PER_ROW * NBRICK_ROWS;

    @Override
    public void run() {
        setTitle("BreakOut-" + NTURNS);
        createPaddle();
        addMouseListeners();
        createBall();
        createBlocks();
        animation();
    }

    /**
     * Method which creates arrays of blocks based on NBRICK_ROWS
     */
    private void createBlocks() {
        double brickWidth = (double) (getWidth() - (NBRICKS_PER_ROW - 1) * BRICK_SEP) / NBRICKS_PER_ROW;
        for (int column = 0; column < NBRICK_ROWS; column++) {
            for (int brickIndex = 0; brickIndex < NBRICKS_PER_ROW; brickIndex++) {
                double startPositionOfBrickX = brickIndex * BRICK_SEP + brickIndex * brickWidth;
                double startPositionOfBrickY = BRICK_Y_OFFSET + column * BRICK_SEP + column * BRICK_HEIGHT;
                add(createRectangle(startPositionOfBrickX, startPositionOfBrickY, brickWidth, BRICK_HEIGHT, ARRAY_OF_COLORS[column / 2], true));

            }
        }
    }

    /**
     * Method which creates ball and set basic direction of movement
     */
    private void createBall() {
        BALL = createOvalWithColorOrFillColor((getWidth() / 2.0 - BALL_RADIUS), (getHeight() / 2.0 - BALL_RADIUS), 2 * BALL_RADIUS, 2 * BALL_RADIUS, COLOR_OF_BALL, true);
        initVx();
        add(BALL);
    }

    /**
     * Event Listener for moving paddle
     */
    public void mousePressed(MouseEvent e) {
        MOUSE_PRESSED_SELECTED_OBJECT = getElementAt(e.getX(), e.getY());
        if (MOUSE_PRESSED_SELECTED_OBJECT == PADDLE) {
            OFFSET_PADDLE_AND_MOUSE_PRESSED = PADDLE.getX() - e.getX();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (MOUSE_PRESSED_SELECTED_OBJECT == PADDLE) {
            PADDLE.setLocation(e.getX() + OFFSET_PADDLE_AND_MOUSE_PRESSED, PADDLE.getY());
            if (PADDLE.getX() + PADDLE.getWidth() >= getWidth()) {
                PADDLE.setLocation(getWidth() - PADDLE.getWidth(), PADDLE.getY());
            }
            if (PADDLE.getX() <= 0) {
                PADDLE.setLocation(0, PADDLE.getY());
            }
        }
    }

    /**
     * Method, which creates paddle and add it to canvas
     */
    private void createPaddle() {
        double startPositionX = (getWidth() / 2.0) - (PADDLE_WIDTH / 2.0);
        double startPositionY = getHeight() - (PADDLE_Y_OFFSET) - (PADDLE_HEIGHT);
        PADDLE = createRectangle(startPositionX, startPositionY, PADDLE_WIDTH, PADDLE_HEIGHT, COLOR_OF_PADDLE, true);
        add(PADDLE);
    }

    /**
     * Animation logic of game
     */
    private void animation() {
        waitForClick();
        while ((NTURNS > 0) && NUMBER_OF_BLOCKS > 0) {
            BALL.move(BALL_VX, BALL_VY);
            checkIfFail();
            collisionBorders();
            checkObject();
            pause(PAUSE_TIME);
        }
        returnResultOfGame();
    }

    /**
     * Return result of game
     */
    private void returnResultOfGame() {
        if (NTURNS == 0) {
            removeAll();
            printResultOfGame("You lose!");
        } else if (NUMBER_OF_BLOCKS == 0) {
            removeAll();
            printResultOfGame("You win!");
        }
    }

    /**
     * Checks if ball is fall out of screen
     */
    private void checkIfFail() {
        if ((BALL.getY() + BALL.getHeight()) >= getHeight()) {
            remove(BALL);
            createBall();
            NTURNS--;
            setTitle("BreakOut-" + NTURNS);
            if (NTURNS > 0) {
                waitForClick();
            }


        }
    }

    /**
     * Check object of collision and apply logic to ball
     */
    private void checkObject() {
        GObject collider = getCollidingObject();
        if (collider == PADDLE) {
            if (BALL_VY > 0) {
                BALL_VY = -BALL_VY;
            }
            BALL.move(BALL_VX, BALL_VY);
        } else if (collider != null) {
            remove(collider);
            NUMBER_OF_BLOCKS--;
            BALL_VY = -BALL_VY;
            BALL.move(BALL_VX, BALL_VY);
        }
    }

    /**
     * Change movement of ball based on border
     */
    private void collisionBorders() {
        if (BALL.getX() <= 0 || (BALL.getX() + BALL.getWidth()) >= getWidth()) {
            BALL_VX = -BALL_VX;
            BALL.move(BALL_VX, BALL_VY);
        }
        if (BALL.getY() <= 0 || (BALL.getY() + BALL.getHeight()) >= getHeight()) {
            BALL_VY = -BALL_VY;
            BALL.move(BALL_VX, BALL_VY);
        }
    }

    /**
     * Init initial movement coordinates of ball
     */
    private static void initVx() {
        RandomGenerator rgen = RandomGenerator.getInstance();
        BALL_VX = rgen.nextDouble(1.0, 3.0);
        if (rgen.nextBoolean(0.5)) BALL_VX = -BALL_VX;
    }

    /**
     * Return object which collides with ball
     */
    private GObject getCollidingObject() {
        if (getElementAt(BALL.getX(), BALL.getY()) != null) {
            return getElementAt(BALL.getX(), BALL.getY());
        }

        if (getElementAt(BALL.getX(), BALL.getY() + 2 * BALL_RADIUS) != null) {
            return getElementAt(BALL.getX(), BALL.getY() + 2 * BALL_RADIUS);
        }

        if (getElementAt(BALL.getX() + 2 * BALL_RADIUS, BALL.getY()) != null) {
            return getElementAt(BALL.getX() + 2 * BALL_RADIUS, BALL.getY());
        }

        if (getElementAt(BALL.getX() + 2 * BALL_RADIUS, BALL.getY() + 2 * BALL_RADIUS) != null) {
            return getElementAt(BALL.getX() + 2 * BALL_RADIUS, BALL.getY() + 2 * BALL_RADIUS);
        }

        return null;
    }

    /**
     * Print result of game on canvas
     */
    private void printResultOfGame(String resultString) {
        GLabel result = new GLabel(resultString);
        Font DEFAULT_FONT = new Font("Arial", Font.BOLD, SIZE_OF_TEXT);
        result.setFont(DEFAULT_FONT);
        result.setLocation(((getWidth() / 2.0) - result.getWidth() / 2), getHeight() / 2.0 - result.getHeight() / 2 - result.getDescent());
        add(result);

    }
}
