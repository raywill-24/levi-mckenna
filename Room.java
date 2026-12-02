import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Class Room - a room in an adventure game.
 *
 * This class is part of the "World of Zuul" application. 
 * "World of Zuul" is a very simple, text based adventure game.  
 *
 * A "Room" represents one location in the scenery of the game.  It is 
 * connected to other rooms via exits.  For each existing exit, the room 
 * stores a reference to the neighboring room.
 * 
 * @author  Michael Kölling and David J. Barnes
 * @version 2016.02.29
 */
public class Room 
{
    private String shortDescription;
    private String longDescription;
    private HashMap<String, Room> exits;
    private List<Item> inventory;
    private boolean isLocked;
    private String requiredKeyName;

    /**
     * Create a room with a short and long description.
     * 
     * @param shortDescription The short name/path of the room.
     * @param longDescription The detailed description of the room.
     */
    public Room(String shortDescription, String longDescription) 
    {
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.exits = new HashMap<>();
        this.inventory = new ArrayList<>();
        this.isLocked = false;
        this.requiredKeyName = null;
    }

    //Getters

    public String getShortDescription()
    {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription)
    {
        this.shortDescription = shortDescription;
    }

    public String getLongDescription()
    {
        return longDescription;
    }

    public void setLongDescription(String longDescription)
    {
        this.longDescription = longDescription;
    }

    public List<Item> getInventory()
    {
        return inventory;
    }

    //Setters
    
    public void setInventory(List<Item> inventory)
    {
        if (inventory != null) 
        {
            this.inventory = inventory;
        }
    }

    public boolean isLocked()
    {
        return isLocked;
    }

    public void setLocked(boolean locked)
    {
        this.isLocked = locked;
    }

    public String getRequiredKeyName()
    {
        return requiredKeyName;
    }

    public void setRequiredKeyName(String requiredKeyName)
    {
        this.requiredKeyName = requiredKeyName;
    }

    //Exits

    /**
     * Define an exit from this directory.
     * @param direction The target directory/route label.
     * @param neighbor The room to which the exit leads.
     */
    public void setExit(String direction, Room neighbor) 
    {
        exits.put(direction, neighbor);
    }

    /**
     * Return the room reached via the given exit direction.
     * @param direction The exit label.
     * @return The neighboring Room, or null if none exists.
     */
    public Room getExit(String direction) 
    {
        return exits.get(direction);
    }

    /**
     * Return a string describing the room's available exits.
     * @return Details of the room's exits.
     */
    public String getExitString()
    {
        String returnString = "Available paths:";
        Set<String> keys = exits.keySet();
        if (keys.isEmpty()) 
        {
            returnString += " (none)";
        } 
        else 
        {
            for (String exit : keys) 
            {
                returnString += " " + exit;
            }
        }
        return returnString;
    }

    //Inventory Management

    /**
     * Add a file item to this directory's inventory.
     * @param item The Item to place in the directory.
     */
    public void addItem(Item item)
    {
        if (item != null) 
        {
            inventory.add(item);
        }
    }

    /**
     * Remove a file item from this directory's inventory.
     * @param item The Item to remove.
     * @return true if removed, false otherwise.
     */
    public boolean removeItem(Item item)
    {
        return inventory.remove(item);
    }

    /**
     * Find an item in this room by name.
     * @param itemName The name of the file to find.
     * @return The matching Item, or null if not found.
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
     * Return a concise summary used when entering a directory.
     * @return Short description and available exits.
     */
    public String getShortInfo()
    {
        return "PWD: " + shortDescription + "\n" + getExitString();
    }

    /**
     * Print the directory details, exits, and items in the room.
     */
    public void printLongInfo()
    {
        System.out.println("==================================================================");
        System.out.println("DIRECTORY: " + shortDescription);
        System.out.println("OVERVIEW:  " + longDescription);
        System.out.println(getExitString());
        System.out.println("FILES PRESENT:");
        if (inventory.isEmpty()) 
        {
            System.out.println("  (directory empty)");
        } 
        else 
        {
            for (Item item : inventory) 
            {
                System.out.println("  - " + item.getName() + " [" + item.getWeight() + " MB] : " + item.getDescription());
            }
        }
        System.out.println("==================================================================");
    }

    /**
     * Prints directory details and returns an empty string.
     * @return Empty string.
     */
    public String getLongInfo()
    {
        printLongInfo();
        return "";
    }
}
