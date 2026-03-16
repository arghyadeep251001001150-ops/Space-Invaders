import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {
        //window variables
        int tilesize = 32;
        int rows = 16;
        int cols = 16;
        int boardwidth = tilesize * cols; //32*16 = 512px
        int boardheight = tilesize * rows;//32*16 = 512px

        JFrame frame = new JFrame("Space Invaders");
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(boardwidth, boardheight);
        frame.setLocation(500,180);
        

        Spaceinveders spaceinveders = new Spaceinveders();
        frame.add(spaceinveders);
        frame.pack();
        spaceinveders.requestFocus();
        frame.setVisible(true);
    }
}
