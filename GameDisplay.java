import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import javax.swing.*;

/**
 * GameDisplay
 * -----------
 * A simple graphical window for a dungeon-crawler game. It is PURE DISPLAY:
 * it draws whatever you hand it and reports clicks/keys back. It holds NO game
 * logic and tracks NO player position. The student owns all of that and simply
 * re-feeds the display each turn with up-to-date values.
 *
 * The STUDENT never needs to look inside this file. Everything passed in is a
 * plain value (String[][], List<String>, int, ...), so this class never has to
 * know anything about the student's own Player / Room / Item classes.
 *
 * Typical use, once per turn:
 *
 *   GameDisplay display = new GameDisplay("My Dungeon Crawler");
 *
 *   // 1) DRAW the current state
 *   display.setMap(textGrid, colorGrid);     // two String[][] of equal size
 *   display.setPlayer("Aria", 80, 100);      // name, health, maxHealth
 *   display.setStamina(40, 50);              // optional bar
 *   display.clearStats();
 *   display.setStat("Armor", 5);
 *   display.setStat("Attack", 12);
 *   display.setEquipment(equippedList);      // List<String>, up to 6 shown
 *   display.setInventory(itemList);          // List<String>, unlimited
 *   display.showBigMessage("A goblin blocks the way!");
 *   display.showMessage("You moved north.");  // adds a line to the event log
 *
 *   // 2) ASK for input (each one pauses until the player acts)
 *   int[] cell = display.getClick();          // player clicked map cell {row, col}
 *   int choice = display.askChoice("Fight", "Run");   // returns 0, 1, ...
 *
 * The map is just two grids the same size:
 *   - textGrid[r][c]  : any text/emoji to show in that cell ("", "@", "B", a symbol)
 *   - colorGrid[r][c] : the cell color, as "#RRGGBB" or a name ("red","gold","gray"...)
 *                       (null or "" uses a default floor color)
 */
public class GameDisplay {

    // ----- theme colors -----
    private static final Color BG       = new Color(0x14, 0x13, 0x1A);
    private static final Color PANEL    = new Color(0x1F, 0x1D, 0x29);
    private static final Color PANEL_HI = new Color(0x2A, 0x27, 0x38);
    private static final Color GOLD     = new Color(0xC9, 0xA2, 0x4B);
    private static final Color TEXT     = new Color(0xE8, 0xE6, 0xF0);
    private static final Color MUTED    = new Color(0x8A, 0x87, 0x9B);
    private static final Color C_FLOOR  = new Color(0x2E, 0x2B, 0x3D);
    private static final Color C_HP_OK  = new Color(0x4F, 0xA0, 0x6A);
    private static final Color C_HP_MID = new Color(0xD7, 0xA9, 0x3E);
    private static final Color C_HP_LOW = new Color(0xB5, 0x45, 0x3B);
    private static final Color C_STAM   = new Color(0x4A, 0x9C, 0xC9);
    private static final Color C_CHOICE = new Color(0x4A, 0x7C, 0xB5);

    private static final int MAX_EQUIP = 6;

    /**
     * Font for map cells. We prefer broad monochrome/symbol fonts because
     * Java2D renders those reliably. (Full-COLOR emoji are not drawn by Java2D
     * on most systems, so letters and Unicode symbols are the safe choice.)
     */
    private static final String CELL_FONT = pickFont(
            "Symbola", "Segoe UI Symbol", "Apple Symbols",
            "Noto Sans Symbols2", "DejaVu Sans", "SansSerif");

    // ----- shared display state (guarded by 'lock') -----
    private final Object lock = new Object();
    private String title;
    private String[][] mapText = new String[0][0];
    private String[][] mapColors = new String[0][0];

    private String playerName = "";
    private int playerHp = 0, playerMaxHp = 1;
    private int playerStamina = -1, playerMaxStamina = 1;   // -1 = stamina hidden
    private final List<String[]> stats = new ArrayList<>();  // {label, value}
    private List<String> equipment = new ArrayList<>();
    private List<String> inventory = new ArrayList<>();

    private String bigMessage = "";
    private final List<String> log = new ArrayList<>();
    private String inputHint = "";

    // ----- swing pieces -----
    private JFrame frame;
    private GamePanel panel;
    private JPanel buttonPanel;
    private final LinkedBlockingQueue<Object> inputQueue = new LinkedBlockingQueue<>();
    private volatile String inputMode = null;   // "CLICK", "KEY", "CHOICE", or null

    public GameDisplay() { this("Dungeon Crawler"); }

    public GameDisplay(String windowTitle) {
        this.title = windowTitle;
        onEdt(this::buildUI);
    }

    // ====================================================================
    //  PUBLIC API  (the only methods the student needs)
    // ====================================================================

    /**
     * Draw the map. Both grids must be the same size.
     * text[r][c]   = the text/emoji to show in that cell ("" for nothing).
     * colors[r][c] = the cell color as "#RRGGBB" or a name; null/"" = default floor.
     * Pass null for colors to make every cell the default floor color.
     */
    public void setMap(String[][] text, String[][] colors) {
        synchronized (lock) {
            this.mapText = text == null ? new String[0][0] : text;
            this.mapColors = colors == null ? new String[0][0] : colors;
        }
        refresh();
    }

    /** Set the player's name and health bar. Call again whenever health changes. */
    public void setPlayer(String name, int health, int maxHealth) {
        synchronized (lock) {
            this.playerName = name == null ? "" : name;
            this.playerHp = health;
            this.playerMaxHp = Math.max(1, maxHealth);
        }
        refresh();
    }

    /** Show a stamina bar. Call again when stamina changes. */
    public void setStamina(int stamina, int maxStamina) {
        synchronized (lock) {
            this.playerStamina = stamina;
            this.playerMaxStamina = Math.max(1, maxStamina);
        }
        refresh();
    }

    /** Remove all numeric stats. Call before re-adding them. */
    public void clearStats() {
        synchronized (lock) { stats.clear(); }
        refresh();
    }

    /** Add or update a numeric stat chip (e.g. "Armor", "Attack", "Gold"). */
    public void setStat(String label, int value) {
        synchronized (lock) {
            for (String[] s : stats)
                if (s[0].equalsIgnoreCase(label)) { s[1] = String.valueOf(value); refresh(); return; }
            stats.add(new String[]{ label, String.valueOf(value) });
        }
        refresh();
    }

    /** Set the equipped items (first 6 are shown). */
    public void setEquipment(List<String> equipped) {
        synchronized (lock) { equipment = equipped == null ? new ArrayList<>() : new ArrayList<>(equipped); }
        refresh();
    }

    /** Set the equipped items (first 6 are shown). */
    public void setEquipment(String... equipped) { setEquipment(Arrays.asList(equipped)); }

    /** Set the carried inventory items. */
    public void setInventory(List<String> items) {
        synchronized (lock) { inventory = items == null ? new ArrayList<>() : new ArrayList<>(items); }
        refresh();
    }

    /** Set the carried inventory items. */
    public void setInventory(String... items) { setInventory(Arrays.asList(items)); }

    /** Set the big highlighted message above the event log. */
    public void showBigMessage(String text) {
        synchronized (lock) { this.bigMessage = text == null ? "" : text; }
        refresh();
    }

    /** Add one line to the scrolling event log. */
    public void showMessage(String line) {
        synchronized (lock) {
            log.add(line == null ? "" : line);
            while (log.size() > 200) log.remove(0);
        }
        refresh();
    }

    /** Clear the event log. */
    public void clearLog() {
        synchronized (lock) { log.clear(); }
        refresh();
    }

    /** Force a redraw (rarely needed — every setter redraws automatically). */
    public void update() { refresh(); }

    /**
     * Wait until the player clicks a map cell, then return {row, col}.
     * Clicks outside the grid are ignored.
     */
    public int[] getClick() {
        setHint("Click a room");
        inputQueue.clear();
        inputMode = "CLICK";
        Object o = takeInput();
        inputMode = null;
        setHint("");
        return (o instanceof int[]) ? (int[]) o : new int[]{0, 0};
    }

    /**
     * Show clickable buttons and wait until one is picked. Returns its index
     * (0-based). Set the question yourself with showBigMessage if you want one.
     */
    public int askChoice(String... options) {
        inputQueue.clear();
        inputMode = "CHOICE";
        onEdt(() -> {
            buttonPanel.removeAll();
            for (int i = 0; i < options.length; i++) {
                final int idx = i;
                JButton b = makeButton(options[i]);
                b.addActionListener(e -> inputQueue.offer(Integer.valueOf(idx)));
                buttonPanel.add(b);
            }
            buttonPanel.revalidate();
            buttonPanel.repaint();
        });
        Object o = takeInput();
        inputMode = null;
        onEdt(() -> { buttonPanel.removeAll(); buttonPanel.revalidate(); buttonPanel.repaint(); });
        return (o instanceof Integer) ? (Integer) o : 0;
    }

    /** Show clickable buttons from a list and wait until one is picked. */
    public int askChoice(List<String> options) {
        return askChoice(options.toArray(new String[0]));
    }

    /** Pop up a small box asking the player to type some text (e.g. a name). */
    public String askText(String prompt) {
        final String[] out = new String[1];
        onEdt(() -> out[0] = JOptionPane.showInputDialog(frame, prompt));
        return out[0] == null ? "" : out[0];
    }

    /** Close the window. */
    public void close() { onEdt(() -> frame.dispose()); }

    // ====================================================================
    //  Internal plumbing (student never touches this)
    // ====================================================================

    private void buildUI() {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());

        panel = new GamePanel();
        panel.setPreferredSize(new Dimension(1000, 720));
        panel.setBackground(BG);
        panel.setFocusable(true);
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                if ("CLICK".equals(inputMode)) {
                    int[] cell = panel.cellAt(e.getX(), e.getY());
                    if (cell != null) inputQueue.offer(cell);
                }
            }
        });
        frame.add(panel, BorderLayout.CENTER);

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttonPanel.setBackground(BG);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
    }

    private JButton makeButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(PANEL_HI);
        b.setForeground(TEXT);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 1, true),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }


    private Object takeInput() {
        try { return inputQueue.take(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return Integer.valueOf(0); }
    }

    private void setHint(String h) { synchronized (lock) { this.inputHint = h; } refresh(); }

    private void refresh() { if (panel != null) panel.repaint(); }

    private static void onEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else try { SwingUtilities.invokeAndWait(r); } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String pickFont(String... candidates) {
        try {
            String[] have = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            for (String c : candidates)
                for (String h : have) if (h.equalsIgnoreCase(c)) return c;
        } catch (Exception ignored) {}
        return "SansSerif";
    }

    private static Color parseColor(String s) {
        if (s == null || s.trim().isEmpty()) return C_FLOOR;
        s = s.trim();
        if (s.startsWith("#")) {
            try {
                String h = s.substring(1);
                if (h.length() == 3) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
                return new Color(Integer.parseInt(h, 16));
            } catch (Exception e) { return C_FLOOR; }
        }
        switch (s.toLowerCase()) {
            case "black":   return new Color(0x0C0B12);
            case "white":   return new Color(0xE8E6F0);
            case "gray": case "grey": return new Color(0x4A4758);
            case "red":     return new Color(0xB5453B);
            case "green":   return new Color(0x4FA06A);
            case "blue":    return new Color(0x4A7CB5);
            case "yellow":  return new Color(0xD7C13E);
            case "gold":    return new Color(0xD7A93E);
            case "orange":  return new Color(0xC9803E);
            case "purple":  return new Color(0x7A5CB5);
            case "violet":  return new Color(0x6E4A9E);
            case "brown":   return new Color(0x7A5A3A);
            case "pink":    return new Color(0xC97AA0);
            case "cyan":    return new Color(0x4AC9C0);
            case "darkred": return new Color(0x8E2F4A);
            case "floor": case "empty": return C_FLOOR;
            default: return C_FLOOR;
        }
    }

    private static Color contrastText(Color bg) {
        double lum = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255.0;
        return lum > 0.55 ? new Color(0x14131A) : TEXT;
    }

    // --------------------------------------------------------------------
    //  The panel that paints everything
    // --------------------------------------------------------------------
    private class GamePanel extends JPanel {
        // grid geometry, written and read only on the EDT
        private int gridOx, gridOy, gridCell, gridRows, gridCols;

        int[] cellAt(int px, int py) {
            if (gridCell <= 0 || px < gridOx || py < gridOy) return null;
            int c = (px - gridOx) / gridCell;
            int r = (py - gridOy) / gridCell;
            if (r < 0 || c < 0 || r >= gridRows || c >= gridCols) return null;
            return new int[]{ r, c };
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();
            int titleH = 54, logH = 150, sideW = 300, pad = 14;

            synchronized (lock) {
                drawTitle(g, W, titleH);
                int contentY = titleH + pad;
                int contentH = H - titleH - logH - pad * 2;
                drawMap(g, pad, contentY, W - sideW - pad * 3, contentH);
                drawSidePanel(g, W - sideW - pad, contentY, sideW, contentH);
                drawLog(g, pad, H - logH - pad / 2, W - pad * 2, logH);
            }
        }

        private void drawTitle(Graphics2D g, int W, int h) {
            g.setColor(PANEL); g.fillRect(0, 0, W, h);
            g.setColor(GOLD);  g.fillRect(0, h - 2, W, 2);
            g.setFont(new Font("Serif", Font.BOLD, 26));
            g.setColor(GOLD);  g.drawString(title, 18, h - 16);
        }

        private void drawMap(Graphics2D g, int x, int y, int w, int h) {
            drawPanelBox(g, x, y, w, h, "DUNGEON");
            int rows = mapText.length;
            int cols = rows > 0 ? mapText[0].length : 0;
            gridRows = rows; gridCols = cols; gridCell = 0;
            if (rows == 0 || cols == 0) {
                g.setColor(MUTED);
                g.setFont(new Font("SansSerif", Font.PLAIN, 15));
                g.drawString("(no map yet - call setMap)", x + 16, y + 50);
                return;
            }
            int innerX = x + 14, innerY = y + 40, innerW = w - 28, innerH = h - 54;
            int cell = Math.min(innerW / cols, innerH / rows);
            int ox = innerX + (innerW - cell * cols) / 2;
            int oy = innerY + (innerH - cell * rows) / 2;
            int gap = Math.max(2, cell / 14);
            gridOx = ox; gridOy = oy; gridCell = cell;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int cx = ox + c * cell, cy = oy + r * cell;
                    String colStr = (mapColors.length > r && mapColors[r] != null
                            && mapColors[r].length > c) ? mapColors[r][c] : null;
                    Color bg = parseColor(colStr);
                    g.setColor(bg);
                    g.fillRoundRect(cx + gap, cy + gap, cell - gap * 2, cell - gap * 2, 8, 8);

                    String txt = (mapText[r] != null && c < mapText[r].length) ? mapText[r][c] : null;
                    if (txt != null && !txt.isEmpty()) {
                        g.setColor(contrastText(bg));
                        int fs = Math.max(12, (int) (cell * 0.5));
                        g.setFont(new Font(CELL_FONT, Font.PLAIN, fs));
                        // shrink to fit if needed
                        FontMetrics fm = g.getFontMetrics();
                        while (fs > 9 && fm.stringWidth(txt) > cell - gap * 3) {
                            fs--; g.setFont(new Font(CELL_FONT, Font.PLAIN, fs)); fm = g.getFontMetrics();
                        }
                        drawCentered(g, txt, cx + cell / 2, cy + cell / 2);
                    }
                }
            }
        }

        private void drawSidePanel(Graphics2D g, int x, int y, int w, int h) {
            int playerH = 150, equipH = 116, gap = 12;

            drawPanelBox(g, x, y, w, playerH, "PLAYER");
            int yy = y + 50;
            g.setColor(TEXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString(playerName.isEmpty() ? "(no player set)" : playerName, x + 16, yy);
            yy += 14;
            drawBar(g, x + 16, yy, w - 32, "HP", playerHp + " / " + playerMaxHp,
                    playerHp / (double) playerMaxHp, hpColor(playerHp / (double) playerMaxHp));
            yy += 30;
            if (playerStamina >= 0) {
                drawBar(g, x + 16, yy, w - 32, "STA", playerStamina + " / " + playerMaxStamina,
                        playerStamina / (double) playerMaxStamina, C_STAM);
                yy += 30;
            }
            int chipX = x + 16, chipY = yy + 4;
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            for (String[] s : stats) {
                String t = s[0] + " " + s[1];
                int cw = fm.stringWidth(t) + 18;
                if (chipX + cw > x + w - 16) { chipX = x + 16; chipY += 26; }
                g.setColor(PANEL_HI); g.fillRoundRect(chipX, chipY - 14, cw, 20, 10, 10);
                g.setColor(GOLD);     g.drawString(t, chipX + 9, chipY);
                chipX += cw + 8;
            }

            int eqY = y + playerH + gap;
            drawPanelBox(g, x, eqY, w, equipH, "EQUIPMENT  (max 6)");
            int cols = 3, slotGap = 8;
            int slotW = (w - 28 - (cols - 1) * slotGap) / cols, slotH = 30;
            int gx = x + 14, gyTop = eqY + 42;
            for (int i = 0; i < MAX_EQUIP; i++) {
                int r = i / cols, c = i % cols;
                int sx = gx + c * (slotW + slotGap), sy = gyTop + r * (slotH + slotGap);
                boolean filled = i < equipment.size();
                g.setColor(filled ? PANEL_HI : PANEL);
                g.fillRoundRect(sx, sy, slotW, slotH, 6, 6);
                g.setColor(filled ? GOLD : new Color(0x3A, 0x37, 0x4A));
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(sx, sy, slotW, slotH, 6, 6);
                g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g.setColor(filled ? TEXT : MUTED);
                drawCentered(g, filled ? truncate(g, equipment.get(i), slotW - 12) : "-",
                        sx + slotW / 2, sy + slotH / 2);
            }

            int invY = eqY + equipH + gap, invH = (y + h) - invY;
            drawPanelBox(g, x, invY, w, invH, "INVENTORY");
            int iy = invY + 48;
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            if (inventory.isEmpty()) { g.setColor(MUTED); g.drawString("(empty)", x + 16, iy); }
            for (String item : inventory) {
                if (iy > invY + invH - 10) break;
                g.setColor(GOLD); g.fillOval(x + 16, iy - 9, 6, 6);
                g.setColor(TEXT); g.drawString(truncate(g, item, w - 60), x + 30, iy);
                iy += 24;
            }
        }

        private void drawBar(Graphics2D g, int x, int y, int w, String tag, String valueText,
                             double ratio, Color fill) {
            ratio = Math.max(0, Math.min(1.0, ratio));
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.setColor(MUTED); g.drawString(tag, x, y);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(valueText, x + w - fm.stringWidth(valueText), y);
            int barY = y + 5, barH = 11;
            g.setColor(PANEL_HI); g.fillRoundRect(x, barY, w, barH, 6, 6);
            g.setColor(fill);     g.fillRoundRect(x, barY, (int) (w * ratio), barH, 6, 6);
        }

        private void drawLog(Graphics2D g, int x, int y, int w, int h) {
            drawPanelBox(g, x, y, w, h, null);
            int yy = y + 16;
            if (!bigMessage.isEmpty()) {
                g.setColor(GOLD); g.setFont(new Font("Serif", Font.BOLD, 18));
                g.drawString(bigMessage, x + 16, yy + 8); yy += 30;
            }
            g.setFont(new Font("Monospaced", Font.PLAIN, 13));
            FontMetrics fm = g.getFontMetrics();
            int lineH = fm.getHeight();
            int hintSpace = inputHint.isEmpty() ? 6 : 26;
            int maxLines = Math.max(0, (y + h - hintSpace - yy) / lineH);
            int start = Math.max(0, log.size() - maxLines);
            for (int i = start; i < log.size(); i++) {
                yy += lineH;
                g.setColor(i == log.size() - 1 ? TEXT : MUTED);
                g.drawString("> " + log.get(i), x + 16, yy);
            }
            if (!inputHint.isEmpty()) {
                g.setColor(C_CHOICE); g.setFont(new Font("SansSerif", Font.BOLD, 14));
                drawCentered(g, inputHint, x + w / 2, y + h - 14);
            }
        }

        private void drawPanelBox(Graphics2D g, int x, int y, int w, int h, String label) {
            g.setColor(PANEL);    g.fillRoundRect(x, y, w, h, 12, 12);
            g.setColor(PANEL_HI); g.setStroke(new BasicStroke(1f)); g.drawRoundRect(x, y, w, h, 12, 12);
            if (label != null) {
                g.setColor(GOLD); g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.drawString(label, x + 14, y + 22);
                g.setColor(PANEL_HI); g.drawLine(x + 14, y + 30, x + w - 14, y + 30);
            }
        }

        private void drawCentered(Graphics2D g, String s, int cx, int cy) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(s, cx - fm.stringWidth(s) / 2, cy + fm.getAscent() / 2 - 2);
        }

        private String truncate(Graphics2D g, String s, int maxW) {
            FontMetrics fm = g.getFontMetrics();
            if (fm.stringWidth(s) <= maxW) return s;
            while (s.length() > 1 && fm.stringWidth(s + "...") > maxW) s = s.substring(0, s.length() - 1);
            return s + "...";
        }

        private Color hpColor(double ratio) {
            if (ratio > 0.5) return C_HP_OK;
            if (ratio > 0.25) return C_HP_MID;
            return C_HP_LOW;
        }
    }

    // --------------------------------------------------------------------
    //  Quick self-test:  java GameDisplay
    // --------------------------------------------------------------------
    public static void main(String[] args) {
        GameDisplay d = new GameDisplay("Demo Dungeon");
        String[][] text = {
            {"S",  "",   "",   "$"},
            {"",   "E",  "",   "!"},
            {"#",  "",   "?",  "#"},
            {"@",  "",   "B",  "X"},
        };
        String[][] colors = {
            {"green",  "floor", "black", "gold"},
            {"floor",  "red",   "floor", "violet"},
            {"black",  "floor", "blue",  "black"},
            {"#FFD86B","floor", "darkred","purple"},
        };
        d.setMap(text, colors);
        d.setPlayer("Aria", 70, 100);
        d.setStamina(35, 50);
        d.setStat("Armor", 5); d.setStat("Attack", 12); d.setStat("Gold", 40);
        d.setEquipment("Iron Helm", "Steel Sword", "Lantern");
        d.setInventory("Health Potion", "Antidote", "Old Map");
        d.showBigMessage("You step into the dungeon...");
        d.showMessage("The torch flickers.");
        d.showMessage("Click a room to move.");
        int[] cell = d.getClick();
        d.showMessage("You clicked row " + cell[0] + ", col " + cell[1] + ".");
        int c = d.askChoice("Fight", "Sneak past", "Run");
        d.showMessage("You chose option " + c + ".");
        d.askChoice("Finish");
        d.close();
    }
}
