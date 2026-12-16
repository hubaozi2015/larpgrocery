import javax.swing.*;
import java.awt.*;


public class ShelfCard extends JPanel {
   private static final int ROWS = 15;
   private static final int COLS = 4;
   private final Color  spaces, fill;
   private final Shelf shelf;
   private final JButton[][] slotButtons = new JButton[ROWS][COLS];
   private final JLabel headerLabel;


   public ShelfCard(Shelf shelf, Color outline, Color spaces, Color fill, Color text) {
       this.shelf = shelf;
       this.spaces = spaces;
       this.fill = fill;


       this.setLayout(new BorderLayout(0, 10));
       this.setBackground(this.fill);
       this.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));


       headerLabel = new JLabel();
       headerLabel.setForeground(text);
       headerLabel.setFont(new Font("why", Font.BOLD, 14));
       add(headerLabel, BorderLayout.NORTH);


       JPanel gridPanel = new JPanel(new GridLayout(ROWS, COLS, 4, 4));
       gridPanel.setOpaque(false);


       for (int r = 0; r < ROWS; r++) {
           for (int c = 0; c < COLS; c++) {
               JButton btn = new JButton();
               btn.setPreferredSize(new Dimension(36, 36));


               btn.setFocusPainted(false);
               btn.setContentAreaFilled(false);
               btn.setOpaque(true);
               btn.setBorder(BorderFactory.createLineBorder(outline));
               btn.setBackground(this.spaces);
               final int row = r;
               final int col = c;


               slotButtons[r][c] = btn;
               gridPanel.add(btn);
           }
       }


       add(gridPanel, BorderLayout.CENTER);
       refreshCard();
   }


   public void refreshCard() {
       String[][] grid = shelf.getShelve();
       int filledCount = 0;


       for (int r = 0; r < ROWS; r++) {
           for (int c = 0; c < COLS; c++) {
               String symbol = grid[r][c];
               JButton btn = slotButtons[r][c];


               if (symbol != null) {
                   filledCount++;
                   btn.setText(symbol);
                   btn.setBackground(Color.WHITE);
               } else {
                   btn.setIcon(null);
                   btn.setBackground(spaces);
               }
           }
       }


       headerLabel.setText(shelf.getShelfName() + " (" + filledCount + " / 60)");
   }
}

