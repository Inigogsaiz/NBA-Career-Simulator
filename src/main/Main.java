package main;

import javax.swing.SwingUtilities;
import gui.JFramePrincipal;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new JFramePrincipal());
	}
}