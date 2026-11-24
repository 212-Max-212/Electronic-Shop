package org.example;

import sk.upjs.jpaz2.*;

import java.util.Stack;

public class SmartTurtle extends Turtle {

    private double d = 60;

    private static class State{
        private final double x, y, dir, l;
        public State(double x, double y, double dir, double l){
            this.x = x;
            this.y = y;
            this.dir = dir;
            this.l = l;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public double getDir() {
            return dir;
        }

        public double getL() {
            return l;
        }
    }

    private final Stack<State> stack = new Stack<>();

    public void drawGayShit(String s) {
        for (int i = 0; i < s.length(); i++) {
            move(s.charAt(i));
        }
    }

    public void move(char c) {
        switch (c) {
            case '[':
                stack.push(new State(
                        getX(), getY(), getDirection(), d
                ));
                d /= 2;
                break;
            case ']':
                State state = stack.pop();

                setPosition(state.getX(), state.getY());
                setDirection(state.getDir());
                d = state.getL();
                break;
            case '+':
                setDirection(getDirection() + 45);
                break;
            case '-':
                setDirection(getDirection() - 45);
                break;
            case 'U':
            case 'G':
                step(d);
                break;
        }
    }
}
