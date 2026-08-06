import java.util.Arrays;

public class SampleGame {
    public static void main(String[] args) {
        GameDisplay display = new GameDisplay("My Dungeon Crawler");

        // --- 1. The map: one grid of text, one grid of colors (same size) ---
        String[][] text = {
            {"👣", "",  "",  "🪙"},
            {"",  "👺", "",  "" },
            {"🪤", "",  "",  "🚪"},
        };
        String[][] colors = {
            {"#FFD86B", "#2E2B3D", "#2E2B3D", "#D7A93E"},
            {"#2E2B3D", "#B5453B", "#2E2B3D", "#2E2B3D"},
            {"#0C0B12", "#2E2B3D", "#2E2B3D", "#7A5CB5"},
        };
        display.setMap(text, colors);

        // --- 2. The player's stats ---
        display.setPlayer("Hero", 75, 100);   // name, health, max health
        display.setStamina(40, 50);           // optional stamina bar
        display.setStat("Armor", 5);          // any number stats you like
        display.setStat("Attack", 12);
        display.setStat("Gold", 30);

        // --- 3. Equipment (max 6 shown) and inventory (unlimited) ---
        display.setEquipment("Iron Helm", "Steel Sword");
        display.setInventory(Arrays.asList("Health Potion", "Torch", "Old Key"));

        // --- 4. Messages ---
        display.showBigMessage("Welcome to the dungeon!");   // the big gold line
        display.showMessage("Your adventure begins.");        // a line in the log

        // --- 5. Getting input (each one waits for the player) ---
        int[] cell = display.getClick();                      // returns {row, col}
        display.showMessage("You clicked row " + cell[0] + ", col " + cell[1] + ".");

        int choice = display.askChoice("Fight", "Run");       // returns 0 or 1
        display.showMessage("You picked option " + choice + ".");

        display.askChoice("Close");
        display.close();
    }
}
