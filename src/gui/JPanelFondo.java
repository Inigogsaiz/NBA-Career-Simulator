package gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

//IAG (herramienta: ChatGPT)
public final class JPanelFondo extends JPanel {

	private static final long serialVersionUID = 1L;

	// Imagen de fondo generada con IA mediante ChatGPT. 
	private transient Image imagenFondo;
	
	public JPanelFondo() {
	}

	public void setImagenFondo(Image imagenFondo) {
		this.imagenFondo = imagenFondo;
		repaint();
	}

	public JPanelFondo(String rutaImagen) {
		ImageIcon icono = new ImageIcon(rutaImagen);

		if (icono.getIconWidth() > 0 && icono.getIconHeight() > 0) {
			imagenFondo = icono.getImage();
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		if (imagenFondo == null) {
			return;
		}

		Graphics gFondo = g.create();

		int anchoImagen = imagenFondo.getWidth(this);
		int altoImagen = imagenFondo.getHeight(this);

		double escala = Math.max((double) getWidth() / anchoImagen, (double) getHeight() / altoImagen);

		int ancho = (int) Math.ceil(anchoImagen * escala);
		int alto = (int) Math.ceil(altoImagen * escala);

		int x = (getWidth() - ancho) / 2;
		int y = (getHeight() - alto) / 2;

		gFondo.drawImage(imagenFondo, x, y, ancho, alto, this);

		gFondo.setColor(new Color(0, 0, 0, 100));
		gFondo.fillRect(0, 0, getWidth(), getHeight());

		gFondo.dispose();
	}
}