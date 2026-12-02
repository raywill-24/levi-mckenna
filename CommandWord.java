/**
 * Representations for all the valid command words for the game
 * along with a string in a particular language.
 * 
 * @author  Michael Kölling and David J. Barnes
 * @version 2016.02.29
 */
public enum CommandWord
{
    // Terminal commands mapped to enum constants
    CD("cd"),
    GRAB("grab"),
    DROP("drop"),
    LOOK("look"),
    USE("use"),
    CAT("cat"),
    STATUS("status"),
    SSH("ssh"),
    HELP("help"),
    QUIT("quit"),
    UNKNOWN("?");
    
    private String commandString;
    
    /**
     * Initialise with the corresponding command string.
     * @param commandString The command string.
     */
    CommandWord(String commandString)
    {
        this.commandString = commandString;
    }
    
    /**
     * @return The command word as a string.
     */
    public String toString()
    {
        return commandString;
    }
}
