package org.example;

import sk.upjs.jpaz2.*;

public class Launcher {

	public static void main(String[] args) {
		WinPane sandbox = new WinPane(1900, 1000);

		SmartTurtle franklin = new SmartTurtle();
		sandbox.add(franklin);

        franklin.setPosition(sandbox.getWidth()/2.0,sandbox.getHeight() - 10);
		franklin.drawGayShit("G");
        sandbox.remove(franklin);
	}
}
