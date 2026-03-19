import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class PuzzleUnlockGame extends JFrame {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    
    private JPanel mainPanel;
    private JPanel puzzlePanel;
    private JPanel controlPanel;
    private JLabel statusLabel;
    private JLabel movesLabel;
    private JButton resetButton;
    private JButton hintButton;
    
    private ArrayList<PuzzleTile> tiles;
    private int emptyTileIndex;
    private int moves;
    private boolean isGameWon;
    private Random random;
    private BufferedImage puzzleImage;
    private ArrayList<BufferedImage> imagePieces;
    
    // Puzzle configuration
    private static final int GRID_SIZE = 4;
    private static final int TILE_COUNT = 12; // 3x4 grid (12 tiles)
    
    public PuzzleUnlockGame() {
        super("Picture Puzzle Unlock Game");
        random = new Random();
        moves = 0;
        isGameWon = false;
        
        loadPuzzleImage();
        initializeUI();
        initializePuzzle();
        shufflePuzzle();
        updateDisplay();
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setResizable(false);
        
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(30, 30, 40));
        
        // Title
        JLabel titleLabel = new JLabel("�️ PICTURE PUZZLE CHALLENGE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        statusLabel = new JLabel("Arrange the picture pieces to solve the puzzle!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(new Color(255, 255, 255));
        
        // Puzzle panel
        puzzlePanel = new JPanel(new GridLayout(3, 4, 2, 2));
        puzzlePanel.setBackground(new Color(20, 20, 30));
        puzzlePanel.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 2));
        puzzlePanel.setPreferredSize(new Dimension(512, 384)); // Larger tiles to match image size
        
        movesLabel = new JLabel("Moves: 0", SwingConstants.CENTER);
        movesLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        movesLabel.setForeground(new Color(200, 200, 200));
        
        resetButton = new JButton("🔄 Reset");
        resetButton.setFont(new Font("Arial", Font.BOLD, 12));
        resetButton.setBackground(new Color(70, 130, 180));
        resetButton.setForeground(Color.BLACK);
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> resetGame());
        
        hintButton = new JButton("💡 Hint");
        hintButton.setFont(new Font("Arial", Font.BOLD, 12));
        hintButton.setBackground(new Color(255, 165, 0));
        hintButton.setForeground(Color.BLACK);
        hintButton.setFocusPainted(false);
        hintButton.addActionListener(e -> showHint());
        
        // Control panel
        controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(30, 30, 40));
        
        controlPanel.add(resetButton);
        controlPanel.add(hintButton);
        
        // Layout assembly
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(new Color(30, 30, 40));
        infoPanel.add(statusLabel);
        infoPanel.add(movesLabel);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(30, 30, 40));
        centerPanel.add(puzzlePanel, BorderLayout.CENTER);
        centerPanel.add(infoPanel, BorderLayout.SOUTH);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadPuzzleImage() {
        try {
            // Load your specific image file
            File imageFile = new File("src/images/i need help uncover the truth.png");
            
            if (imageFile.exists()) {
                puzzleImage = ImageIO.read(imageFile);
                splitImageIntoPieces();
            } else {
                // Try absolute path as fallback
                imageFile = new File("C:/Users/PC/Downloads/js-20251118T220435Z-1-001/java-game/src/images/i need help uncover the truth.png");
                
                if (imageFile.exists()) {
                    puzzleImage = ImageIO.read(imageFile);
                    splitImageIntoPieces();
                } else {
                    System.err.println("ERROR: Image file 'i need help uncover the truth.png' not found!");
                    System.err.println("Please make sure the file is in java-game/src/images/ directory");
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR loading image: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private void splitImageIntoPieces() {
        imagePieces = new ArrayList<>();
        
        // Define the target piece size to match the new tile dimensions
        int pieceWidth = 128;  // 512 / 4 columns
        int pieceHeight = 128; // 384 / 3 rows
        
        // First, resize the entire image to match the grid dimensions (3x4)
        BufferedImage resizedImage = new BufferedImage(
            pieceWidth * 4,   // 4 columns = 512
            pieceHeight * 3,   // 3 rows = 384
            BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(puzzleImage, 0, 0, pieceWidth * 4, pieceHeight * 3, null);
        g.dispose();
        
        // Create 12 pieces (3 rows x 4 columns)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                if (row == 2 && col == 3) {
                    // Empty space (last position)
                    imagePieces.add(new BufferedImage(pieceWidth, pieceHeight, BufferedImage.TYPE_INT_RGB));
                } else {
                    BufferedImage piece = resizedImage.getSubimage(
                        col * pieceWidth, row * pieceHeight, 
                        pieceWidth, pieceHeight);
                    imagePieces.add(piece);
                }
            }
        }
    }
    
    private void initializePuzzle() {
        tiles = new ArrayList<>();
        
        for (int i = 0; i < TILE_COUNT - 1; i++) {
            tiles.add(new PuzzleTile(i + 1));
        }
        tiles.add(new PuzzleTile(0)); // Empty tile
        emptyTileIndex = TILE_COUNT - 1;
    }
    
    private void shufflePuzzle() {
        // Perform valid moves to shuffle (ensures solvability)
        int shuffleMoves = 100;
        for (int i = 0; i < shuffleMoves; i++) {
            ArrayList<Integer> validMoves = getValidMoves();
            if (!validMoves.isEmpty()) {
                int randomMove = validMoves.get(random.nextInt(validMoves.size()));
                swapTiles(emptyTileIndex, randomMove);
            }
        }
        moves = 0; // Reset move counter after shuffling
    }
    
    private ArrayList<Integer> getValidMoves() {
        ArrayList<Integer> validMoves = new ArrayList<>();
        int row = emptyTileIndex / 4;  // 4 columns
        int col = emptyTileIndex % 4;  // 4 columns
        
        // Up
        if (row > 0) validMoves.add(emptyTileIndex - 4);
        // Down  
        if (row < 2) validMoves.add(emptyTileIndex + 4);  // 3 rows max (0,1,2)
        // Left
        if (col > 0) validMoves.add(emptyTileIndex - 1);
        // Right
        if (col < 3) validMoves.add(emptyTileIndex + 1);  // 4 columns max (0,1,2,3)
        
        return validMoves;
    }
    
    private void swapTiles(int index1, int index2) {
        Collections.swap(tiles, index1, index2);
        if (tiles.get(index1).getValue() == 0) {
            emptyTileIndex = index1;
        } else if (tiles.get(index2).getValue() == 0) {
            emptyTileIndex = index2;
        }
    }
    
    private void updateDisplay() {
        puzzlePanel.removeAll();
        
        for (int i = 0; i < tiles.size(); i++) {
            PuzzleTile tile = tiles.get(i);
            JButton tileButton = createTileButton(tile, i);
            puzzlePanel.add(tileButton);
        }
        
        movesLabel.setText("Moves: " + moves);
        puzzlePanel.revalidate();
        puzzlePanel.repaint();
        
        if (checkWin()) {
            handleWin();
        }
    }
    
    private JButton createTileButton(PuzzleTile tile, int index) {
        JButton button = new JButton();
        
        if (tile.getValue() == 0) {
            // Empty tile
            button.setBackground(new Color(10, 10, 20));
            button.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            button.setEnabled(false);
        } else {
            // Picture tile
            final int tileValue = tile.getValue();
            final int tileIndex = index;
            
            // Initially show the image piece instead of question mark
            showImageOnTile(button, tileValue - 1);
            button.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            button.addActionListener(e -> handleTileClick(tileIndex));
        }
        
        return button;
    }
    
    private void showImageOnTile(JButton button, int imageIndex) {
        if (imageIndex >= 0 && imageIndex < imagePieces.size()) {
            BufferedImage imagePiece = imagePieces.get(imageIndex);
            
            // Scale the image to fill the larger tile completely
            ImageIcon icon = new ImageIcon(imagePiece.getScaledInstance(200, 128, Image.SCALE_SMOOTH));
            button.setIcon(icon);
            button.setText("");
        }
    }
    
    private void handleTileClick(int tileIndex) {
        if (isGameWon) return;
        
        if (isValidMove(tileIndex)) {
            swapTiles(emptyTileIndex, tileIndex);
            moves++;
            updateDisplay();
        }
    }
    
    private boolean isValidMove(int tileIndex) {
        int row1 = emptyTileIndex / 4;  // 4 columns
        int col1 = emptyTileIndex % 4;
        int row2 = tileIndex / 4;      // 4 columns
        int col2 = tileIndex % 4;      // 4 columns
        
        return (Math.abs(row1 - row2) == 1 && col1 == col2) ||
               (Math.abs(col1 - col2) == 1 && row1 == row2);
    }
    
    private boolean checkWin() {
        for (int i = 0; i < tiles.size() - 1; i++) {
            if (tiles.get(i).getValue() != i + 1) {
                return false;
            }
        }
        return tiles.get(tiles.size() - 1).getValue() == 0;
    }
    
    private void handleWin() {
        isGameWon = true;
        statusLabel.setText("🎉 CONGRATULATIONS! You've revealed the complete picture! 🎉");
        statusLabel.setForeground(new Color(255, 215, 0));
        
        // Reveal the complete picture
        revealCompletePicture();
        
        // Create victory dialog
        JOptionPane.showMessageDialog(this,
            "🏆 VICTORY! 🏆\n\n" +
            "You solved the puzzle in " + moves + " moves!\n" +
            "The complete picture has been revealed!\n\n" +
            "�️ ✨ 🎨",
            "Picture Puzzle Solved!",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void revealCompletePicture() {
        puzzlePanel.removeAll();
        
        // Create a single label showing the complete image
        JLabel completeImage = new JLabel();
        if (puzzleImage != null) {
            ImageIcon icon = new ImageIcon(puzzleImage.getScaledInstance(800, 500, Image.SCALE_SMOOTH));
            completeImage.setIcon(icon);
        }
        completeImage.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 1));
        
        puzzlePanel.setLayout(new BorderLayout());
        puzzlePanel.add(completeImage, BorderLayout.CENTER);
        puzzlePanel.revalidate();
        puzzlePanel.repaint();
    }
    
    private void resetGame() {
        moves = 0;
        isGameWon = false;
        statusLabel.setText("Arrange the picture pieces to solve the puzzle!");
        statusLabel.setForeground(Color.WHITE);
        
        // Reset the puzzle panel layout
        puzzlePanel.setLayout(new GridLayout(3, 4, 2, 2));
        
        shufflePuzzle();
        updateDisplay();
    }
    
    private void showHint() {
        if (isGameWon) return;
        
        // Find a tile that's not in correct position
        for (int i = 0; i < tiles.size(); i++) {
            if (tiles.get(i).getValue() != 0 && tiles.get(i).getValue() != i + 1) {
                int correctValue = i + 1;
                statusLabel.setText("💡 Hint: Tile " + tiles.get(i).getValue() + " should be in position " + correctValue);
                statusLabel.setForeground(new Color(255, 255, 100));
                
                // Reset hint text after 1 minute
                Timer hintTimer = new Timer(60000, e -> {
                    statusLabel.setText("Arrange the picture pieces to solve the puzzle!");
                    statusLabel.setForeground(Color.WHITE);
                });
                hintTimer.setRepeats(false);
                hintTimer.start();
                break;
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            PuzzleUnlockGame game = new PuzzleUnlockGame();
            game.setVisible(true);
        });
    }
}

class PuzzleTile {
    private int value;
    
    public PuzzleTile(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
    
    public void setValue(int value) {
        this.value = value;
    }
}
