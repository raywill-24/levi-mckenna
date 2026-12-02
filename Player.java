import java.util.ArrayList;
import java.util.List;

/**
 * Class Player - represents a player in the adventure game.
 *
 * 
 * @author  Ray Campbell
 * @version 11/17/26
 */
public class Player
{
    public static final int MAX_CARRY_CAPACITY = 64; //Maximum storage buffer in MB
    public static final int BASE_CPU_TEMP = 45;      //Minimum idle CPU temperature (°C)
    public static final int MAX_CPU_TEMP = 100;      //Temp limit before shutdown (°C)

    private Room currentRoom;
    private List<Item> inventory;
    private int currentCarryWeight;
    private int cpuTemperature;
    private boolean hasEscaped;

    /**
     * Create a player starting in a given room.
     * @param startingRoom The starting room.
     */
    public Player(Room startingRoom)
    {
        this.currentRoom = startingRoom;
        this.inventory = new ArrayList<>();
        this.currentCarryWeight = 0;
        this.cpuTemperature = BASE_CPU_TEMP;
        this.hasEscaped = false;
    }

    //Getters / Setters

    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    public void setCurrentRoom(Room currentRoom)
    {
        if (currentRoom != null) 
        {
            this.currentRoom = currentRoom;
        }
    }

    public List<Item> getInventory()
    {
        return inventory;
    }

    public void setInventory(List<Item> inventory)
    {
        if (inventory != null) 
        {
            this.inventory = inventory;
        }
    }

    public int getCurrentCarryWeight()
    {
        return currentCarryWeight;
    }

    public void setCurrentCarryWeight(int currentCarryWeight)
    {
        if (currentCarryWeight >= 0) 
        {
            this.currentCarryWeight = currentCarryWeight;
        }
    }

    public int getCpuTemperature()
    {
        return cpuTemperature;
    }

    /**
     * Set the player's CPU temperature between base and max limits.
     * @param cpuTemperature The new temperature in degrees C.
     */
    public void setCpuTemperature(int cpuTemperature)
    {
        if (cpuTemperature < BASE_CPU_TEMP) 
        {
            this.cpuTemperature = BASE_CPU_TEMP;
        } 
        else if (cpuTemperature > MAX_CPU_TEMP) 
        {
            this.cpuTemperature = MAX_CPU_TEMP;
        } 
        else 
        {
            this.cpuTemperature = cpuTemperature;
        }
    }

    public boolean hasEscaped()
    {
        return hasEscaped;
    }

    public void setHasEscaped(boolean hasEscaped)
    {
        this.hasEscaped = hasEscaped;
    }

    //Inventory Actions and Stat Actions

    /**
     * Pick up an item from the room if there is space in the buffer.
     * 
     * @param itemName The name of the item to pick up.
     * @return Result message.
     */
    public String pickUpItem(String itemName)
    {
        Item item = currentRoom.getItem(itemName);
        if (item == null) 
        {
            return "grab: cannot stat '" + itemName + "': No such file in " + currentRoom.getShortDescription();
        }

        if (currentCarryWeight + item.getWeight() > MAX_CARRY_CAPACITY) 
        {
            return "grab: write error: No space left in memory buffer! ("
                 + currentCarryWeight + "/" + MAX_CARRY_CAPACITY + " MB used; file requires "
                 + item.getWeight() + " MB). Drop a file first.";
        }

        currentRoom.removeItem(item);
        inventory.add(item);
        currentCarryWeight += item.getWeight();

        return "[OK] Loaded '" + item.getName() + "' (" + item.getWeight() + " MB). Buffer: "
             + currentCarryWeight + "/" + MAX_CARRY_CAPACITY + " MB.";
    }

    /**
     * Drop an item from inventory into the current room.
     * 
     * @param itemName The name of the item to drop.
     * @return Result message.
     */
    public String dropItem(String itemName)
    {
        Item item = getItem(itemName);
        if (item == null) 
        {
            return "drop: '" + itemName + "' is not in your active inventory.";
        }

        inventory.remove(item);
        currentCarryWeight -= item.getWeight();
        currentRoom.addItem(item);

        return "[OK] Unloaded '" + item.getName() + "' into " + currentRoom.getShortDescription()
             + ". Buffer: " + currentCarryWeight + "/" + MAX_CARRY_CAPACITY + " MB.";
    }

    /**
     * Use an item in inventory to modify temperature or run a script.
     * 
     * @param itemName The name of the item to use.
     * @return Result message.
     */
    public String useItem(String itemName)
    {
        Item item = getItem(itemName);
        if (item == null && currentRoom != null) 
        {
            item = currentRoom.getItem(itemName);
        }
        if (item == null) 
        {
            return "bash: " + itemName + ": command/file not found in active inventory or directory.";
        }

        //escape.sh breakout script
        if (item.getName().equalsIgnoreCase("escape.sh")) 
        {
            this.hasEscaped = true;
            return "Executing escape.sh...\n"
                 + "Disconnecting from Proxmox Motherboard...\n"
                 + "Sending evidence to Torie Jackson...";
        }

        //Hashcat password cracker
        if (item.getName().equalsIgnoreCase("hashcat")) 
        {
            Item hashFile = getItem("shadow_hash.txt");
            if (hashFile == null) 
            {
                return "hashcat: error: 'shadow_hash.txt' must be in your inventory buffer to crack!";
            }
            if (getItem("cracked_pass.txt") != null) 
            {
                return "hashcat: 'shadow_hash.txt' has already been cracked into 'cracked_pass.txt'.";
            }

            //Running hashcat spikes CPU temperature by +30°C
            int oldTemp = this.cpuTemperature;
            setCpuTemperature(this.cpuTemperature + 30);

            if (isOverheated()) 
            {
                return "[COMPUTE] Launching hashcat SHA-512 brute-force (+30°C)...\n"
                     + "[CRITICAL] CPU temperature surged from " + oldTemp + "°C to 100°C!";
            }

            Item crackedPass = new Item(
                "cracked_pass.txt",
                "Decrypted root SSH credentials for almond-hypervisor.",
                2,
                0,
                "USER: root\nPASS: AlmondKernel2026!\nHOST: almond-hypervisor (192.168.1.254)\nCOMMAND: ssh 192.168.1.254 (or ssh almond-hypervisor)"
            );

            //Check if buffer has room for the 2 MB output file
            if (currentCarryWeight + crackedPass.getWeight() > MAX_CARRY_CAPACITY) 
            {
                setCpuTemperature(oldTemp); // revert temp if out of disk space
                return "hashcat: I/O error: need 2 MB free buffer space to write 'cracked_pass.txt'.";
            }

            inventory.add(crackedPass);
            currentCarryWeight += crackedPass.getWeight();

            return "[COMPUTE] Running hashcat against shadow_hash.txt... (+30°C thermal spike)\n"
                 + "[CRACKED] Match found -> root : AlmondKernel2026!\n"
                 + "[SAVED]   Wrote 'cracked_pass.txt' (2 MB) to inventory. CPU Temp: " + cpuTemperature + "°C.\n"
                 + "[HINT]    Access hypervisor from /root: 'ssh 192.168.1.254' or 'ssh almond-hypervisor'.";
        }

        //Standard stat-modifying items
        if (item.getStatEffect() != 0) 
        {
            int oldTemp = this.cpuTemperature;
            setCpuTemperature(this.cpuTemperature + item.getStatEffect());
            int delta = oldTemp - this.cpuTemperature;

            inventory.remove(item);
            currentCarryWeight -= item.getWeight();

            return "[KERNEL] Executed '" + item.getName() + "'.\n"
                 + "[THERMAL] CPU cooled by " + delta + "°C (" + oldTemp + "°C -> " + this.cpuTemperature + "°C).";
        }

        return "bash: " + item.getName() + ": cannot execute directly (try 'cat " + item.getName() + "').";
    }

    /**
     * Find an item in the player's inventory by name.
     * @param itemName The name of the item.
     * @return The item if found, or null if not.
     */
    public Item getItem(String itemName)
    {
        for (Item item : inventory) 
        {
            if (item.getName().equalsIgnoreCase(itemName)) 
            {
                return item;
            }
        }
        return null;
    }

    /**
     * Check if an item is in the player's inventory.
     * @param itemName The name of the item.
     * @return true if the item is present, false otherwise.
     */
    public boolean hasItem(String itemName)
    {
        return getItem(itemName) != null;
    }

    /**
     * Check if CPU temperature reached 100 degrees C.
     * @return true if overheated, false otherwise.
     */
    public boolean isOverheated()
    {
        return cpuTemperature >= MAX_CPU_TEMP;
    }

    /**
     * Print the player's current status and inventory.
     */
    public void printStatus()
    {
        System.out.println("------------------------------------------------------------------");
        System.out.println("DIRECTORY: " + currentRoom.getShortDescription());
        System.out.println("STORAGE:   " + currentCarryWeight + " / " + MAX_CARRY_CAPACITY + " MB");
        System.out.println("CPU TEMP:  " + cpuTemperature + "°C / " + MAX_CPU_TEMP + "°C");
        System.out.println("INVENTORY:");
        if (inventory.isEmpty()) 
        {
            System.out.println("  (empty)");
        } 
        else 
        {
            for (Item item : inventory) 
            {
                System.out.println("  * " + item.getName() + " (" + item.getWeight() + " MB)");
            }
        }
        System.out.println("------------------------------------------------------------------");
    }

    /**
     * Prints player status.
     * @return Empty string.
     */
    public String getStatusDisplay()
    {
        printStatus();
        return "";
    }
}
