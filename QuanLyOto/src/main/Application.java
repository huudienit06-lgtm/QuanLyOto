package main;

import gui.FrmMain;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
public class Application {
	public static void main(String[] args) {
		Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> SwingUtilities.invokeLater(() -> {
			System.err.println("Lỗi không mong muốn trên luồng " + thread.getName());
			System.err.println(throwable);
			for (StackTraceElement frame : throwable.getStackTrace()) {
				System.err.println("\t" + frame);
			}
			Throwable nguyenNhan = throwable.getCause();
			while (nguyenNhan != null) {
				System.err.println("Nguyên nhân: " + nguyenNhan);
				for (StackTraceElement frame : nguyenNhan.getStackTrace()) {
					System.err.println("\t" + frame);
				}
				nguyenNhan = nguyenNhan.getCause();
			}
			JOptionPane.showMessageDialog(null,
					"Lỗi ứng dụng: " + throwable.getMessage(),
					"Lỗi không mong muốn",
					JOptionPane.ERROR_MESSAGE);
		}));
		SwingUtilities.invokeLater(() -> new FrmMain().setVisible(true));
	}
}
