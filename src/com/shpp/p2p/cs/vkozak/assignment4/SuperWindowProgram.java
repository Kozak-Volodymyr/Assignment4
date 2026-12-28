package com.shpp.p2p.cs.vkozak.assignment4;

import acm.graphics.GOval;
import acm.graphics.GRect;
import com.shpp.cs.a.graphics.WindowProgram;

import java.awt.*;

public class SuperWindowProgram extends WindowProgram {

    /**
     * Method used to create rectangle
     *
     * @param x
     * @param y
     * @param width
     * @param height
     * @param color
     * @param fill
     */
    protected GRect createRectangle(double x, double y, double width, double height, Color color, boolean fill) {
        GRect rect = new GRect(x, y, width, height);
        rect.setColor(color);
        rect.setFilled(fill);
        return rect;
    }

    /**
     * Method used to create circle with just color or fill color
     */
    protected GOval createOvalWithColorOrFillColor(double x, double y, double width, double height, Color color, boolean fill) {
        GOval oval = new GOval(x, y, width, height);
        oval.setColor(color);
        oval.setFilled(fill);
        return oval;
    }

    /**
     * Method used to create circle with fill color and border
     */
    protected GOval createOvalWithBorderAndFillColor(double x, double y, double width, double height, Color color, Color fillColor) {
        GOval oval = new GOval(x, y, width, height);
        oval.setColor(color);
        oval.setFilled(true);
        oval.setFillColor(fillColor);
        return oval;
    }


}
