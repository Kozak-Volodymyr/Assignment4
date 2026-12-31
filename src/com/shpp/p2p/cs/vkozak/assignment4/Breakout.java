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
    private final int NBRICKS_PER_ROW = 10;

    /**
     * Number of rows of bricks
     */
    private final int NBRICK_ROWS = 11;

    /**
     * Separation between bricks
     */
    private final int BRICK_SEP = 4;

    /**
     * Height of a brick
     */
    private final int BRICK_HEIGHT = 8;

    /**
     * Offset of the top brick row from the top
     */
    private static final int BRICK_Y_OFFSET = 70;
    private static final int SIZE_OF_TEXT = 20;

    /**
     * Number of turns
     */
    private int NTURNS = 3;

    public GRect PADDLE;

    /**
     * Color of paddle
     */
    private final Color PADDLE_COLOR = Color.BLACK;

    /**
     * Selected object of mouse pressed
     */
    private GObject MOUSE_PRESSED_SELECTED_OBJECT;

    /**
     * Offset between mouse pressed and paddle
     */
    private double OFFSET_PADDLE_AND_MOUSE_PRESSED;


    private final Color BALL_COLOR = Color.BLACK;

    /**
     * Radius of the ball in pixels
     */
    private final int BALL_RADIUS = 10;


    /**
     * Array of colors for bricks
     */
    private static final Color[] ARRAY_OF_COLORS = {Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN};

    /**
     * Number of blocks available at program
     */
    private int NUMBER_OF_BLOCKS = NBRICKS_PER_ROW * NBRICK_ROWS;

    private static final Font FONT=new Font("Arial", Font.BOLD, SIZE_OF_TEXT);
    private static final String NAME_GAME="BreakOut";

    @Override
    public void run() {
        int lifesLeft=NTURNS;
        setTitle(NAME_GAME+"-" + lifesLeft); //used to indicate number of lifes left at upper side of window

        GRect paddle=createPaddle();
        add(paddle);
        PADDLE=paddle;

        addMouseListeners();

        GOval ball=createBall();
        add(ball);

        double velocityY=3.0;
        double velocityX=initVx();

        drawBricks();
        animation(paddle,ball,velocityX,velocityY);
    }

    /**
     * Method which draw arrays of blocks based on NBRICK_ROWS
     */
    private void drawBricks() {
        double brickWidth = (double) (getWidth() - (NBRICKS_PER_ROW - 1) * BRICK_SEP) / NBRICKS_PER_ROW;
        for (int row = 0; row < NBRICK_ROWS; row++) {
            for (int brickIndex = 0; brickIndex < NBRICKS_PER_ROW; brickIndex++) {
                double startPositionOfBrickX = brickIndex * (BRICK_SEP + brickWidth);
                double startPositionOfBrickY = BRICK_Y_OFFSET + row * (BRICK_SEP + BRICK_HEIGHT);

                int indexOfColor=row/2;
                if(indexOfColor>ARRAY_OF_COLORS.length-1){
                    indexOfColor=0;
                }
                add(createRectangle(startPositionOfBrickX, startPositionOfBrickY, brickWidth, BRICK_HEIGHT, ARRAY_OF_COLORS[indexOfColor], true));

            }
        }
    }

    /**
     * Method which creates ball and set basic direction of movement
     */
    private GOval createBall() {
        return createOvalWithColorOrFillColor((getWidth() / 2.0 - BALL_RADIUS), (getHeight() / 2.0 - BALL_RADIUS), 2 * BALL_RADIUS, 2 * BALL_RADIUS, BALL_COLOR, true);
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
    private GRect createPaddle() {
        double startPositionX = (getWidth() - PADDLE_WIDTH)/2.0;
        double startPositionY = getHeight() - (PADDLE_Y_OFFSET) - (PADDLE_HEIGHT);
        return createRectangle(startPositionX, startPositionY, PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_COLOR, true);
    }

    /**
     * Animation logic of game
     */
    private void animation(GRect paddle, GOval ball,double ballVx, double ballVy) {
        waitForClick();
        while ((NTURNS > 0) && NUMBER_OF_BLOCKS > 0) {
            ball.move(ballVx, ballVy);
            ball=resetStage(ball);

            double[] velocities=collisionBorders(ball,ballVx,ballVy);
            ballVx=velocities[0];
            ballVy=velocities[1];


            ballVy=checkObject(ball,ballVy);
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
    private GOval resetStage(GOval ball) {
        GOval newBall=ball;
        if ((ball.getY() + ball.getHeight()) >= getHeight()) {
            remove(ball);
            newBall=createBall();
            add(newBall);
            NTURNS--;
            setTitle("BreakOut-" + NTURNS);
            if (NTURNS > 0) {
                waitForClick();
            }
        }
        return newBall;
    }

    /**
     * Check object of collision and apply logic to ball
     */
    private double checkObject(GOval ball,double ballVy) {
        GObject collider = getCollidingObject(ball);
        if (collider == PADDLE) {
            if (ballVy > 0) {
                ballVy = -ballVy;
            }
        } else if (collider != null) {
            remove(collider);
            NUMBER_OF_BLOCKS--;
            ballVy = -ballVy;
        }
        return ballVy;
    }

    /**
     * Change movement of ball based on border
     */
    private double[] collisionBorders(GOval ball,double ballVx, double ballVy) {
        if (ball.getX() <= 0 || (ball.getX() + ball.getWidth()) >= getWidth()) {
            ballVx = -ballVx;
        }
        if (ball.getY() <= 0) {
            ballVy = -ballVy;
        }
        return new double[]{ballVx, ballVy};
    }

    /**
     * Init initial movement coordinates of ball's velocity by X coordinate
     *
     * @return
     */
    private double initVx() {
        double velocityX;
        RandomGenerator rgen = RandomGenerator.getInstance();

        velocityX = rgen.nextDouble(1.0, 3.0);
        if (rgen.nextBoolean(0.5)) velocityX = -velocityX;
        return velocityX;
    }

    /**
     * Return object which collides with ball otherwise null
     */
    private GObject getCollidingObject(GOval ball) {
        for(int column=0;column<2;column++) {
            for(int row=0;row<2;row++) {
                GObject collider=getElementAt(ball.getX()+row*ball.getWidth(), ball.getY()+column*ball.getHeight());
                if(collider!=null) {
                    return collider;
                }
            }
        }
        return null;
    }

    /**
     * Print result of game on canvas
     */
    private void printResultOfGame(String resultString) {
        GLabel result = new GLabel(resultString);
        result.setFont(FONT);
        result.setLocation(((getWidth() / 2.0) - result.getWidth() / 2), getHeight() / 2.0 - result.getDescent());
        add(result);

    }
}
