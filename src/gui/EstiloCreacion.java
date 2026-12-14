package gui;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

final class EstiloCreacion {
    static final Color FONDO = new Color(18,30,48), TARJETA = new Color(26,42,65), DORADO = new Color(220,170,75);
    static void aplicar(Component c) {
        c.setForeground(Color.WHITE);
        if(c instanceof JPanel) c.setBackground(TARJETA);
        if(c instanceof JLabel l) { if(l.getFont().getSize() >= 24) l.setForeground(DORADO); else l.setFont(new Font("Arial",Font.PLAIN,16)); }
        if(c instanceof JButton b && !(b.getParent() instanceof JSpinner)) { b.setUI(new BasicButtonUI()); b.setBackground(DORADO); b.setForeground(FONDO); b.setFont(new Font("Arial",Font.BOLD,14)); b.setBorder(BorderFactory.createEmptyBorder(12,16,12,16)); b.setOpaque(true); }
        if(c instanceof JTextArea || c instanceof JTextField || c instanceof JComboBox || c instanceof JRadioButton) { c.setBackground(FONDO); c.setForeground(Color.WHITE); }
        if (c instanceof JComboBox<?> combo) {
            combo.setUI(new BasicComboBoxUI());
            combo.setBackground(FONDO);
            combo.setForeground(Color.WHITE);
            combo.setFont(new Font("Arial", Font.PLAIN, 16));
            combo.setBorder(BorderFactory.createLineBorder(DORADO, 1));
            combo.setOpaque(true);
        }
        if(c instanceof JTextField t) t.setCaretColor(Color.WHITE);
        if(c instanceof JProgressBar b) { b.setForeground(DORADO); b.setBackground(FONDO); }
        if(c instanceof JScrollPane s && s.getBorder() instanceof javax.swing.border.TitledBorder t) t.setTitleColor(DORADO);
        if(c instanceof Container p) for(Component child:p.getComponents()) aplicar(child);
    }
    static void panel(JPanel p) { aplicar(p); p.setBackground(FONDO); }
}
