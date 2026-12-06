package gui;

import java.awt.Window;

//IAG (herramienta: ChatGPT)
//Hemos usado ChatGPT para crear esta clase y organizar la navegación entre el menú principal y la carrera, reutilizando las ventanas abiertas.

public class Navegacion {

	private static JFrameUniversoNBA ventanaUniverso;

	public static void abrirUniversoNBA() {
		if (ventanaUniverso == null || !ventanaUniverso.isDisplayable()) {
			ventanaUniverso = new JFrameUniversoNBA();
		}

		ventanaUniverso.setVisible(true);
		ventanaUniverso.toFront();
	}

	public static void mostrarMenuPrincipal() {
		for (Window ventana : Window.getWindows()) {
			if (ventana instanceof JFramePrincipal && ventana.isDisplayable()) {
				ventana.setVisible(true);
				ventana.toFront();
				return;
			}
		}

		JFramePrincipal ventanaPrincipal = new JFramePrincipal();
		ventanaPrincipal.setVisible(true);
	}

	public static void cerrarAplicacion() {
		for (Window ventana : Window.getWindows()) {
			ventana.dispose();
		}
	}
}