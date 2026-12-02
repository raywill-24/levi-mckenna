/**
 * Class Item - represents an item in the  game.
 *
 * @author Ray Campbell
 * @version 11/17/26
 */
public class Item
{
    private String name;
    private String description;
    private int weight;          //Size in MB
    private int statEffect;      //Effect on CPU temperature
    private String fileContents; //Text displayed when inspected with 'cat'

    /**
     * Constructor for an item that has a stat effect and file contents.
     * 
     * @param name The name of the item.
     * @param description A description of the item.
     * @param weight The size of the item in MB.
     * @param statEffect How much the item changes temperature when used.
     * @param fileContents What prints when you cat the item.
     */
    public Item(String name, String description, int weight, int statEffect, String fileContents)
    {
        this.name = name;
        this.description = description;
        this.weight = Math.max(0, weight);
        this.statEffect = statEffect;
        this.fileContents = fileContents;
    }

    /**
     * Constructor for a regular item with no stat effect.
     * 
     * @param name The name of the item.
     * @param description A description of the item.
     * @param weight The size of the item in MB.
     * @param fileContents What prints when you cat the item.
     */
    public Item(String name, String description, int weight, String fileContents)
    {
        this(name, description, weight, 0, fileContents);
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        if (name != null && !name.isEmpty()) 
        {
            this.name = name;
        }
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public int getWeight()
    {
        return weight;
    }

    /**
     * Set the weight of the item in MB
     * @param weight The new weight in MB.
     */
    public void setWeight(int weight)
    {
        if (weight >= 0) 
        {
            this.weight = weight;
        }
    }

    public int getStatEffect()
    {
        return statEffect;
    }

    public void setStatEffect(int statEffect)
    {
        this.statEffect = statEffect;
    }

    public String getFileContents()
    {
        return fileContents;
    }

    public void setFileContents(String fileContents)
    {
        this.fileContents = fileContents;
    }
}
