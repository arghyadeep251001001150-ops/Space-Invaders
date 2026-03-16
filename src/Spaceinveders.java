import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.Random;


public class Spaceinveders extends JPanel implements ActionListener, KeyListener {
    
    class Block {
        int x;
        int y;
        int height;
        int width;
        Image img;
        boolean alive = true; //used for aliens 
        boolean used = false; //used for bullets 

        Block(int x, int y, int width, int height, Image img) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;

        }
    }
    
    //board
    int tilesize = 32;
    int rows = 16;  
    int cols = 16;
    int boardwidth = tilesize * cols; //32*16 = 512px
    int boardheight = tilesize * rows;//32*16 = 512px

    Image shipImag;
    Image alienImg;
    Image alienCyanImg;
    Image alienMegentaImg;
    Image alienYellowImg;
    ArrayList<Image> alienImgArray;

    //ship
    int shipwidth = tilesize*2;
    int shipheight = tilesize;
    int shipX =  tilesize*cols/2 - tilesize;
    int shipY = boardheight - tilesize*2;
    int shipVelocityx = tilesize;
    Block ship;

    //aliens
    ArrayList<Block> alienArray;
    int aleinWidth = tilesize*2;
    int aleinHeight = tilesize;
    int alienX = tilesize;
    int alienY = tilesize;

    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0; //number of alien to defeat to win the game
    int alienVelocityX = 1;

    //bullets
    ArrayList<Block> bulletArray;
    int bulletWidth = tilesize/8;
    int bulletHeight = tilesize/2;
    int bulletVelocityY = -10;
    

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;

    Spaceinveders() {
        setPreferredSize(new Dimension(boardwidth, boardheight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        shipImag = loadImage("ship.png");
        alienImg = loadImage("alien.png");
        alienCyanImg = loadImage("alien-cyan.png");
        alienMegentaImg = loadImage("alien-magenta.png");
        alienYellowImg = loadImage("alien-yellow.png");

        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienImg);
        alienImgArray.add(alienCyanImg);
        alienImgArray.add(alienMegentaImg);
        alienImgArray.add(alienYellowImg);

        ship = new Block(shipX, shipY, shipwidth, shipheight, shipImag);
        alienArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();

        // game timer 
        gameLoop = new Timer(1000/60, this);
        createAliens();
        gameLoop.start();

    }

    private Image loadImage(String imageName) {
        URL imageUrl = getClass().getResource("/" + imageName);
        if (imageUrl != null) {
            return new ImageIcon(imageUrl).getImage();
        }

        // Fallback for local runs where images are in the project root.
        ImageIcon fallbackIcon = new ImageIcon(imageName);
        if (fallbackIcon.getIconWidth() > 0) {
            return fallbackIcon.getImage();
        }

        throw new IllegalStateException("Image not found: " + imageName);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        //ship
        g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);

        // aliens
        for (int i = 0;  i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.alive) {
                g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
            }
        }
        //bullets
        g.setColor(Color.WHITE);
        for (int i = 0; i < bulletArray.size(); i++) {
            Block bullet = bulletArray.get(i);
            if (!bullet.used) {
                g.drawRect(bullet.x, bullet.y, bullet.width, bullet.height);
               // g.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
            }
        }

        //score 
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if (gameOver) {
            g.drawString("Game Over:" + String.valueOf(score), 10, 35);
        } else {
            g.drawString(String.valueOf(score), 10, 35);
        }
    }


    public void move() {
        //aliens
        for (int i = 0; i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.alive) {
                alien.x += alienVelocityX;

                //if alien touches the board
                if (alien.x + alien.width >= boardwidth || alien.x <= 0) {
                    alienVelocityX *= -1; 
                    alien.x += alienVelocityX*2;

                    //move all aliens down by one row
                    for (int j = 0; j < alienArray.size(); j++) {
                        alienArray.get(j).y += aleinHeight;
                    }
                     
                }
                if (alien.y >= ship.y) {
                    gameOver = true;
                }
            }
        }
        //bullets
        for (int i = 0; i < bulletArray.size(); i++) {
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocityY;

            //bullet collision with aliens
            for (int j = 0; j < alienArray.size(); j++) {
                Block alien = alienArray.get(j);
                if (!bullet.used && alien.alive && detectCollision(bullet, alien)) {
                    bullet.used = true;
                    alien.alive = false;
                    alienCount--;
                    score += 100; // increase score by 10 for each alien defeated
                    
                }
            }
        }
        //clear bullets
        while (bulletArray.size() > 0 && (bulletArray.get(0).used || bulletArray.get(0).y + bulletHeight < 0)) {
            bulletArray.remove(0); // remove the first element of the arrayList
        }

        // next level
        if (alienCount == 0) {
            // increase the number of aliens in columns and rows by 1
            score += alienColumns * alienRows * 100; // bonus score for clearing the level
            alienColumns = Math.min(alienColumns + 1, cols / 2 - 2); // limit to half the board width
            alienRows = Math.min(alienRows + 1, rows - 6); // limit to half the board height
            alienArray.clear();
            bulletArray.clear();
            alienVelocityX = 1;
            createAliens();
        }
    }

    public void createAliens() {
        Random random = new Random();
        for (int r = 0; r < alienRows; r++) {
            for (int c = 0; c < alienColumns; c++) {
                int randomImgIndex = random.nextInt(alienImgArray.size());
                Block alien = new Block(
                    alienX + c * aleinWidth,
                    alienY + r * aleinHeight,
                    aleinWidth,
                    aleinHeight,
                    alienImgArray.get(randomImgIndex)

                );
                alienArray.add(alien);
            }
        }
        alienCount = alienArray.size();
    }

    public boolean detectCollision(Block a, Block b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       move();
       repaint();
       if (gameOver) {
        gameLoop.stop();
       }
    }

    @Override
    public void keyTyped(KeyEvent e) {}  

    @Override
    public void keyPressed(KeyEvent e) {}
    

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver) {
          ship.x = shipX;
          alienArray.clear();
            bulletArray.clear();
            score = 0;
            alienVelocityX = 1;
            alienColumns = 3;
            alienRows = 2;
            gameOver = false;
            createAliens();
            gameLoop.start();  
        }
        else if (e.getKeyCode() == KeyEvent.VK_LEFT && ship.x - shipVelocityx >= 0) {
            ship.x -= shipVelocityx;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && ship.x + shipwidth + shipVelocityx <= boardwidth) {
            ship.x += shipVelocityx;
        }
        else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            Block bullet = new Block(ship.x + shipwidth*15/32, ship.y, bulletWidth, bulletHeight, null);
            bulletArray.add(bullet);
        }
    }

}
