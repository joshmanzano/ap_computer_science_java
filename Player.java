import java.util.ArrayList;
import java.util.Scanner;

public class Player{
    protected int health;
    protected int attack;
    protected int armor;
    protected int stamina;
    protected Equipment[] inventory;
    protected String name;
    protected int curRow;
    protected int curCol;
    protected boolean traveledThroughPortal = false;

    public Player(String name){
        this.health = 100;
        this.attack = 10;
        this.armor = 0;
        this.stamina = 100;
        this.name = name;
        this.curCol = 0;
        this.curRow = 0;
        this.inventory = new Equipment[6];
    }

    public boolean hasTraveled() {
        return this.traveledThroughPortal;
    }

    public void resetPortalFlag() {
        this.traveledThroughPortal = false;
    }

    public void addToInv(Equipment item){
        Scanner scanner = new Scanner(System.in);
        int targetSlot = getNextSlot();
        if (targetSlot != -1){
            this.inventory[targetSlot] = item;
            System.out.println(item.getName() + " has been added to your inventory.");
        } else {
            System.out.println("Inventory Full! Discard an item (1) or abandon current item (2) ?");
            int choice = scanner.nextInt();
            if (choice == 1){
                discardFromInv();
                addToInv(item);
                System.out.println("New Inventory: ");
                printInventory();
            } 
        }
    }

    public boolean hasPotion(){
        for (int i = 0; i < this.inventory.length; i++){
            if (this.inventory[i] != null) { 
                if (this.inventory[i].getName().equals("Health Potion")){    
                    return true;
                }
            }
        }

        return false;
    }

    public Equipment[] getInventory(){
        return this.inventory;
    }

    public int getNextSlot(){
        for (int i = 0; i < this.inventory.length; i++){
            if (inventory[i] == null){
                return i;
            }
        }

        return -1;
    }

    public boolean isInvFull(){
        boolean full = true;
        for (int i = 0; i < this.inventory.length; i++){
            if (inventory[i] == null){
                full = false;
            }
        }
        return full;
    }

    public boolean isAlive(){
        return this.health > 0;
    }

    public void setHealth(int health){
        this.health = health;
    }

    public int getHealth(){
        return this.health;
    }

    public int getAttack(){
        return this.attack;
    }

    public int getStamina(){
        return this.stamina;
    }

    public int getArmor(){
        return this.armor;
    }

    public String getName(){
        return this.name;
    }

    public int getCurRow(){
        return this.curRow;
    }

    public int getCurCol(){
        return this.curCol;
    }

    public void setLocation(int col, int row){
        this.curCol = col;
        this.curRow = row;
    }

    public int plusArmor(){
        this.armor += 5;
        return 5;
    }

    public int plusArmor(int armorPlus){
        this.armor += armorPlus;
        return armorPlus;
    }

    public int plusAttack(){
        this.attack += 5;
        return 5;
    }

    public int plusAttack(int attackPlus){
        this.attack += attackPlus;
        return attackPlus;
    }

    public boolean onGoal(Dungeon dungeon){
        if ((this.curRow == dungeon.getGoalRow()) && (this.curCol == dungeon.getGoalCol())){
            return true;
        } else {
            return false;
        }
    }

    public boolean onGoingGame(Dungeon dungeon){
        boolean alive = false;
        boolean reachGoal = false;

        if (this.health > 0){
            alive = true;
        }

        if (onGoal(dungeon)){
            reachGoal = true;
        }
        
        return alive && !reachGoal;
    }

    public int takeDamage(int damage){ // returns the amount of damage taken
        int damage1 = 0;
        int damage2 = 0;
        int overATK = 0;
        if (this.armor > 0){
            damage1 = damage / 2;
            damage2 = damage - damage1;

            this.armor -= damage2;
            overATK = 0;
            if (this.armor < 0){
                overATK = Math.abs(this.armor);
                this.armor = 0;
            }

            this.health -= damage1 + overATK;
            return damage1 + overATK;
        } else {
            this.health -= damage;
        }

        return damage;
    }

    public void removeItem(int index){
        this.inventory[index] = null;
    }
    public void printInventory(){
        System.out.print("Player Inventory: ");
        for (int i = 0; i < this.inventory.length; i++){
            System.out.print("|");
            if (this.inventory[i]!= null){
                System.out.print(" ");
                System.out.print(this.inventory[i].getName());
            } else {
                System.out.print(" ");
                System.out.print("Empty Slot");
            }
            System.out.print(" ");
        }
        System.out.print("|");
        System.out.println("");
    }

    public void discardFromInv(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Select which item to discard.");
        int itemCount = 1;

        for (int i = 0; i < this.inventory.length; i++){
            System.out.print("|");
            if (this.inventory[i] != null){
                System.out.print(" " + this.inventory[i].getName() + " (" + itemCount + ") ");
                itemCount++;
            }
        }

        System.out.println("|");

        int slotChoice = scanner.nextInt();
        int currentItemNumber = 1;
        
        for (int i = 0; i < this.inventory.length; i++){
            if (this.inventory[i] != null) {
                if (slotChoice == currentItemNumber) {
                    System.out.println("Discarded: " + this.inventory[i].getName());
                    this.inventory[i] = null;
                    break;
                }
                currentItemNumber++;
            }
        }
    }


    public void move(Dungeon dungeon){
        Scanner scanner = new Scanner(System.in);
        boolean canGoUp = curRow > 0;
        boolean canGoDown = curRow < dungeon.getDungeon().length - 1;
        boolean canGoRight = curCol < dungeon.getDungeon()[0].length - 1;
        boolean canGoLeft = curCol > 0;

        System.out.print("Available moves: ");
        if (canGoUp)    System.out.print("Up (U) ");
        if (canGoDown)  System.out.print("Down (D) ");
        if (canGoLeft)  System.out.print("Left (L) ");
        if (canGoRight) System.out.print("Right (R)");
        System.out.println("\nEnter your choice:");
        String direction = scanner.nextLine().toUpperCase();
        boolean valid = true;

        if (direction.equals("U") && canGoUp) {
            this.curRow--; 
        } else if (direction.equals("D") && canGoDown) {
            this.curRow++; 
        } else if (direction.equals("L") && canGoLeft) {
            this.curCol--;
        } else if (direction.equals("R") && canGoRight) {
            this.curCol++;
        } else {
            System.out.println("Invalid move! You hit a wall or entered a bad input.");
            valid = false;
        }
        
        if (valid){
            if (dungeon.getDungeon()[curRow][curCol].discover()) dungeon.getDungeon()[this.getCurRow()][this.getCurCol()].interact(this, dungeon);
        }

        if ((this.health > 0) && (this.health < 100) && hasPotion()){
            System.out.println("Would you like to use your potions? Current Health: " + this.health + ", yes (1), no (2)");
            int decision = scanner.nextInt();

            

            if (decision == 1){
                System.out.println("Select Potion: ");
                System.out.print("|");

                boolean hasPotion = false;
                int potionCount = 0;
                ArrayList<Integer> potionIndex = new ArrayList<Integer>();
                for (int i = 0; i < this.inventory.length; i++) {
                    if (this.inventory[i] != null) { 
                        String itemName = this.inventory[i].getName();
                        if (("Health Potion".equals(itemName))) {
                            hasPotion = true;
                            potionCount++;
                            potionIndex.add(i); 
                        }
                    }
                }

                for (int i = 0; i < potionCount; i++) {
                    int actualInventoryIndex = potionIndex.get(i);
                    String potionName = this.inventory[actualInventoryIndex].getName();
                    System.out.print(" " + potionName + " (" + (i + 1) + ") |");
                }

                System.out.println();
                int potionChoice = scanner.nextInt();
                
                if (potionChoice >= 1 && potionChoice <= potionCount) {
                    int chosenInventoryIndex = potionIndex.get(potionChoice - 1);
                    
                    this.inventory[chosenInventoryIndex].use(this);
                    this.removeItem(chosenInventoryIndex);
                } else {
                    System.out.println("Invalid selection.");
                }
            }
        }
    }
        
    public Equipment getRandomEquipment(){
        int random = (int) (Math.random() * 2);
        if (random == 0){
            Equipment equipment = new HealthPotion();
            this.addToInv(equipment);
            return equipment;
        } 

        if (random == 1){
            Equipment equipment = new FrostedSword();
            this.addToInv(equipment);
            return equipment;
        }

        return null;
    }

    public void printStats(){
        System.out.println("Player Stats: | Health: " + this.health + " | Armor: " + this.armor + " | Attack: " + this.attack + " | Stamina: " + this.stamina + " |");
    }

    public boolean hasGodlyPowers() {
        for (int i = 0; i < this.inventory.length; i++) {
            if (this.inventory[i] != null) { 
                if ("Godly Powers".equals(this.inventory[i].getName())) {    
                    return true;
                }
            }
        }
        return false;
    }


}