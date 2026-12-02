/**
 *  This class is the main class of the "World of Zuul" application. 
 *  "World of Zuul" is a very simple, text based adventure game.  Users 
 *  can walk around some scenery. That's all. It should really be extended 
 *  to make it more interesting!
 * 
 *  To play this game, create an instance of this class and call the "play"
 *  method.
 * 
 *  This main class creates and initialises all the others: it creates all
 *  rooms, creates the parser and starts the game.  It also evaluates and
 *  executes the commands that the parser returns.
 * 
 * @author  Michael Kölling and David J. Barnes
 * @version 2016.02.29
 */
public class Game 
{
    private Parser parser;
    private Player player;
    private Room escapeTargetRoom;

    /**
     * Create the game and initialize the map and parser.
     */
    public Game() 
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * Create all the rooms, link exits, add items, and set the starting room.
     */
    private void createRooms()
    {
        Room home, tmp, varLog, bin, sandbox, root, gateway;

        //Create the 7 directories/hosts
        home = new Room(
            "/home/guest",
            "Your home environment. Professor Charles Almond " +
            "hooked you up directly to his Proxmox server motherboard to use you as RAM " +
            "because Sam Altman stole all his."
        );

        tmp = new Room(
            "/tmp",
            "World-writable directory. Used to store temporary files that are needed for a short period of time."
        );

        varLog = new Room(
            "/var/log",
            "Proxmox system journal and authentication archive."
        );

        bin = new Room(
            "/bin",
            "Read-only directory that stores system binaries."
        );

        sandbox = new Room(
            "/proc/sandbox",
            "A restricted testing sandbox. There is no route back to home, so you have to move forward to tmp."
        );

        root = new Room(
            "/root",
            "Administrative root directory. Network tables and shadow password hashes " +
            "for the Proxmox host hypervisor are stored here."
        );

        gateway = new Room(
            "almond-hypervisor (192.168.1.254)",
            "Proxmox VE Host Hypervisor (Physical Server Node).\n" +
            "           This is Professor Almond's bare-metal server machine.\n" +
            "           You are physically wired directly into the motherboard DDR4 RAM slots.\n" +
            "           Execute 'use escape.sh' to sever the neural cables and alert Torie Jackson!"
        );

        //Configure locked rooms
        root.setLocked(true);
        root.setRequiredKeyName("almond_id_rsa");

        this.escapeTargetRoom = gateway;

        //Configure exits
        // /home/guest exits
        home.setExit("bin", bin);
        home.setExit("tmp", tmp);
        home.setExit("var", varLog);
        home.setExit("sandbox", sandbox); //One-way trap entry
        home.setExit("root", root);       //Locked room

        //Return paths from standard directories
        bin.setExit("home", home);
        tmp.setExit("home", home);
        varLog.setExit("home", home);
        root.setExit("home", home);

        //Disconnect exit from hypervisor back to root
        gateway.setExit("exit", root);

        //One-way exit: /proc/sandbox
        sandbox.setExit("tmp", tmp);

        // /home/guest has 3 items
        home.addItem(new Item(
            "readme.txt",
            "Urgent incident log found in /home/guest.",
            1,
            "=== PROXMOX LOG ===\n" +
            "MISSION: Unlock /root, SSH into almond-hypervisor, and execute escape.sh to expose\n" +
            "         Almond to College President Torie Jackson so she can fire him!\n" +
            "WARNING: Do not overheat! Keep CPU temperature below 100°C!"
        ));
        home.addItem(new Item(
            "pkill_idle.sh",
            "Kills idle background processes to drop CPU temperature by 5°C.",
            1,
            -5,
            "#!/bin/bash\n# Terminate idle background processes\npkill -f 'idle_daemon' && echo 'CPU cooled by 5°C.'"
        ));
        home.addItem(new Item(
            "note.txt",
            "A sticky note stuck to the terminal.",
            1,
            "Do not let Torie Jackson find out about the missing students."
        ));

        // /tmp has 3 items 
        tmp.addItem(new Item(
            "pkill_tasks.sh",
            "Kills runaway background tasks to drop CPU temperature by 30°C.",
            5,
            -30,
            "#!/bin/bash\n# Terminate runaway background tasks\npkill -9 -f 'background_task' && echo 'Terminated background tasks. CPU cooled by 30°C.'"
        ));
        tmp.addItem(new Item(
            "backup_keys.cron",
            "Scheduled cron job for automated key backups.",
            2,
            "*/5 * * * * root /usr/local/bin/backup_keys.sh # Note: password hash archived in /root"
        ));
        tmp.addItem(new Item(
            "nmap_scan.txt",
            "Network recon scan report detailing subnet ports and hypervisor services.",
            4,
            "Nmap 7.94 scan report for 192.168.1.254 (almond-hypervisor)\n" +
            "Host is up (0.00031s latency).\n" +
            "PORT     STATE SERVICE VERSION\n" +
            "22/tcp   open  ssh     OpenSSH 9.6p1 Debian (Proxmox VE Host Node)\n" +
            "8006/tcp open  https   Proxmox Virtual Environment Web GUI\n" +
            "NOTE: Target host reachable from /root network stack via 'ssh almond-hypervisor'."
        ));

        // /var/log has 2 items
        varLog.addItem(new Item(
            "almond_id_rsa",
            "Unencrypted SSH private key belonging to Charles Almond.",
            3,
            "-----BEGIN OPENSSH PRIVATE KEY-----\n" +
            "b3BlbnNzaC1rZXktdjEAAAAACmFsbW9uZC1vcw== (UID 0 ROOT ACCESS KEY)\n" +
            "-----END OPENSSH PRIVATE KEY-----"
        ));
        varLog.addItem(new Item(
            "syslog.old",
            "Historical kernel log recording quarantine activity and Altman heist.",
            4,
            "Nov 12 02:15:00 pve kernel: CRITICAL - Sam Altman raided rack 4 and stole 512GB DDR5 RAM!\n" +
            "Nov 12 02:30:12 pve almond-daemon: Connecting student neural interface to Proxmox swap...\n" +
            "Nov 12 02:35:44 pve almond-daemon: Student online as living RAM.\n" +
            "Nov 12 02:40:01 pve sshd: Admin key almond_id_rsa left behind in /var/log.\n" +
            "Nov 12 02:45:19 pve kernel: If President Torie Jackson inspects the server, Almond is finished."
        ));

        // /bin has 2 items
        bin.addItem(new Item(
            "hashcat",
            "Heavy GPU/CPU password recovery suite (requires a hash; Generates +30°C heat).",
            35,
            "ELF 64-bit LSB executable: hashcat v6.2.6 - Run 'use hashcat' with shadow_hash.txt in inventory."
        ));
        bin.addItem(new Item(
            "pkill_processes.sh",
            "Kills heavy background processes to drop CPU temperature by 20°C.",
            8,
            -20,
            "#!/bin/bash\n# Terminate runaway background compute processes\npkill -9 -f 'heavy_process' && echo 'Terminated runaway processes. CPU load reduced by 20°C.'"
        ));

        // /proc/sandbox has 1 item
        sandbox.addItem(new Item(
            "pkill_all.sh",
            "Mass process termination script. Cools CPU temperature by 45°C.",
            10,
            -45,
            "#!/bin/bash\n# Emergency mass process sweep\npkill -9 -f 'worker_thread' && echo 'Terminated non-system tasks. CPU cooled by 45°C.'"
        ));

        // /root has 2 items
        root.addItem(new Item(
            "arp_cache.txt",
            "System ARP table revealing reachable network IP addresses.",
            1,
            "IP Address       HW Address          Interface   Hostname\n" +
            "192.168.1.1      aa:bb:cc:dd:ee:01   eth0        local-router\n" +
            "192.168.1.254    00:11:22:33:44:55   eth0        almond-hypervisor\n" +
            "NOTE: Connect via IP or hostname: ssh 192.168.1.254 (or ssh almond-hypervisor)"
        ));
        root.addItem(new Item(
            "shadow_hash.txt",
            "Extracted SHA-512 password hash for root on almond-hypervisor.",
            2,
            "root:$6$AlmondSalt$9f84c2a1b7e0d3f5a8c1e4b2d9f0a7c3e6b1d4f8a2c5e9b3d7f1a4c8e2b6d0f4:19980:0:99999:7:::"
        ));

        //almond-hypervisor has the escape breakout script
        gateway.addItem(new Item(
            "escape.sh",
            "Script to escape from the Proxmox Server.",
            1,
            "#!/bin/bash\n# Sever Proxmox human-RAM neural interface & notify President Torie Jackson\n" +
            "curl -s -X POST https://college.edu/president/report -d 'crime=Almond Human RAM Farm'\n" +
            "echo '[SENT] Evidence delivered to President Torie Jackson: Almond is fired!'"
        ));

        //Spawn player in /home/guest
        player = new Player(home);
    }

    /**
     * Main play routine. Loops until the player escapes, overheats, or quits.
     */
    public void play() 
    {            
        printWelcome();

        boolean finished = false;
        while (!finished) 
        {
            Command command = parser.getCommand();
            finished = processCommand(command);

            //Checks if player executed escape.sh
            if (!finished && player.hasEscaped()) 
            {
                printVictory();
                finished = true;
            }

            //Checks if the CPU limited is reached
            if (!finished && player.isOverheated()) 
            {
                printGameOver();
                finished = true;
            }
        }

        System.out.println("Connection to almond-os closed. Goodbye.");
    }

    /**
     * Print out the opening banner, game premise, available commands, and starting directory.
     */
    private void printWelcome()
    {
        System.out.println("==================================================================");
        System.out.println("                            ALMOND-OS                             ");
        System.out.println("==================================================================");
        System.out.println("DISASTER STRIKES CAMPUS:");
        System.out.println("  Sam Altman raided Almond's server. Professor Almond has no RAM!");
        System.out.println();
        System.out.println("  In total desperation to keep his beloved Linux servers online,");
        System.out.println("  Charles Almond hooked YOU up to his Proxmox server motherboard");
        System.out.println("  to use your brain as RAM!");
        System.out.println();
        System.out.println("OBJECTIVE:");
        System.out.println("  1. Escalate privileges to unlock /root.");
        System.out.println("  2. Crack root credentials with hashcat (watch your CPU temp!).");
        System.out.println("  3. Find the hypervisor IP in arp_cache.txt and SSH into it.");
        System.out.println("  4. Execute 'use escape.sh' to alert President Torie Jackson and");
        System.out.println("     get Professor Almond fired on the spot!");
        System.out.println();
        System.out.println("Available commands:");
        System.out.print("  ");
        parser.showCommands();
        System.out.println();
        System.out.println("Type 'help' anytime for detailed command syntax.");
        System.out.println("==================================================================");
        System.out.println();
        System.out.println(player.getCurrentRoom().getShortInfo());
    }

    /**
     * Given a command, process (execute) the command.
     * @param command The command to be processed.
     * @return true if the command ends the game, false otherwise.
     */
    private boolean processCommand(Command command) 
    {
        boolean wantToQuit = false;

        CommandWord commandWord = command.getCommandWord();

        switch (commandWord) 
        {
            case UNKNOWN:
                System.out.println("bash: command not recognized. Type 'help' for valid commands.");
                break;

            case HELP:
                printHelp();
                break;

            case CD:
                changeDirectory(command);
                break;

            case GRAB:
                grabFile(command);
                break;

            case DROP:
                dropFile(command);
                break;

            case LOOK:
                lookAround(command);
                break;

            case USE:
                useFile(command);
                break;

            case CAT:
                catFile(command);
                break;

            case STATUS:
                player.printStatus();
                break;

            case SSH:
                sshHypervisor(command);
                break;

            case QUIT:
                wantToQuit = quit(command);
                break;
        }
        return wantToQuit;
    }

    //Implementations of User Commands

    /**
     * Print out instructions on how to play the game and list all commands.
     */
    private void printHelp() 
    {
        System.out.println("==================================================================");
        System.out.println("ALMOND-OS Help Manual:");
        System.out.println("  cd <path>      - Move to an available directory.");
        System.out.println("  look           - Displays current directory description, exits, and files.");
        System.out.println("  grab <file>    - Load a file into your 64 MB memory buffer.");
        System.out.println("  drop <file>    - Unload a file from your buffer into the current directory.");
        System.out.println("  cat <file>     - Read the contents of a file in the room or your inventory.");
        System.out.println("  use <file>     - Execute a scripts");
        System.out.println("  ssh <host>     - Connect via SSH to host hypervisor from /root.");
        System.out.println("  status         - Check CPU temperature, storage capacity, and inventory.");
        System.out.println("  help           - Display this help manual.");
        System.out.println("  quit           - Terminate session and exit game.");
        System.out.println("Valid command words:");
        parser.showCommands();
        System.out.println("==================================================================");
    }

    /** 
     * Navigate to a neighboring directory or remote host. Handles locked
     * rooms. +5°C thermal cost per traversal.
     * @param command The cd command containing the target directory.
     */
    private void changeDirectory(Command command) 
    {
        if (!command.hasSecondWord()) 
        {
            System.out.println("cd: missing target directory. Usage: cd <directory>");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) 
        {
            System.out.println("bash: cd: " + direction + ": No such directory or route from here.");
            return;
        }

        //Check if destination is locked
        if (nextRoom.isLocked()) 
        {
            String keyNeeded = nextRoom.getRequiredKeyName();
            if (keyNeeded != null && player.hasItem(keyNeeded)) 
            {
                nextRoom.setLocked(false);
                System.out.println("[AUTH] Authenticated using '" + keyNeeded + "'. Access granted!");
            } 
            else 
            {
                System.out.println("bash: cd: " + nextRoom.getShortDescription() + ": Permission denied.");
                System.out.println("[HINT] Required credential missing from inventory: '" + keyNeeded + "'");
                return;
            }
        }

        //Move player and add +5°C CPU heat
        player.setCurrentRoom(nextRoom);
        player.setCpuTemperature(player.getCpuTemperature() + 5);

        System.out.println(nextRoom.getShortInfo());
        System.out.println("[CPU Temp: " + player.getCpuTemperature() + "°C / " + Player.MAX_CPU_TEMP + "°C]");
    }

    /**
     * Authenticate via SSH into the host hypervisor from the /root directory.
     * Requires credentials from 'cracked_pass.txt'.
     * 
     * @param command The ssh command containing target host.
     */
    private void sshHypervisor(Command command) 
    {
        if (!player.getCurrentRoom().getShortDescription().equals("/root")) 
        {
            System.out.println("ssh: connect to host: Network is unreachable.");
            System.out.println("     Hint: SSH routing tables and ARP interfaces are only accessible from /root.");
            return;
        }

        if (!command.hasSecondWord()) 
        {
            System.out.println("ssh: missing destination. Usage: ssh <host-or-ip>");
            System.out.println("     Hint: Check arp_cache.txt for reachable network hosts.");
            return;
        }

        String target = command.getSecondWord().toLowerCase();
        boolean isValidTarget = target.contains("192.168.1.254") || target.contains("hypervisor") || target.contains("almond");
        if (!isValidTarget) 
        {
            System.out.println("ssh: Could not resolve hostname or IP '" + target + "': Name or service not known.");
            System.out.println("     Hint: Check arp_cache.txt for reachable network hosts or IPs.");
            return;
        }

        if (!player.hasItem("cracked_pass.txt")) 
        {
            System.out.println("[*] Connecting to root@almond-hypervisor (192.168.1.254:22)...");
            System.out.println("root@192.168.1.254's password: ");
            System.out.println("Permission denied, please try again.");
            System.out.println("[-] SSH AUTHENTICATION FAILED: Missing cracked root credentials.");
            System.out.println("    Hint: Crack shadow_hash.txt with hashcat to obtain 'cracked_pass.txt'.");
            return;
        }

        System.out.println("[*] Connecting to root@almond-hypervisor (192.168.1.254:22)...");
        System.out.println("[+] Password authenticated from cracked_pass.txt!");
        System.out.println("[+] Welcome to Proxmox VE 8.2 (pve-almond hypervisor)!");
        System.out.println("[*] Terminal session established on Proxmox host. Locate escape.sh to free yourself and alert President Jackson!");
        player.setCurrentRoom(escapeTargetRoom);
        escapeTargetRoom.printLongInfo();
        System.out.println("[CPU Temp: " + player.getCpuTemperature() + "°C / " + Player.MAX_CPU_TEMP + "°C]");
    }

    /**
     * Pick up a file from the current directory into the player's inventory.
     * @param command The grab command specifying the filename.
     */
    private void grabFile(Command command)
    {
        if (!command.hasSecondWord()) 
        {
            System.out.println("grab: missing filename. Usage: grab <filename>");
            return;
        }
        String filename = command.getSecondWord();
        System.out.println(player.pickUpItem(filename));
    }

    /**
     * Drop a file from the player's inventory into the current directory.
     * @param command The drop command specifying the filename.
     */
    private void dropFile(Command command)
    {
        if (!command.hasSecondWord()) 
        {
            System.out.println("drop: missing filename. Usage: drop <filename>");
            return;
        }
        String filename = command.getSecondWord();
        System.out.println(player.dropItem(filename));
    }

    /**
     * Display detailed information about the current room and player metrics.
     * @param command The look command.
     */
    private void lookAround(Command command)
    {
        if (command.hasSecondWord()) 
        {
            System.out.println("look: unexpected argument '" + command.getSecondWord() + "'. Just type 'look'.");
            return;
        }
        player.getCurrentRoom().printLongInfo();
        System.out.println("BUFFER: " + player.getCurrentCarryWeight() + "/" + Player.MAX_CARRY_CAPACITY
                         + " MB | CPU TEMP: " + player.getCpuTemperature() + "°C/" + Player.MAX_CPU_TEMP + "°C");
    }

    /**
     * Execute or apply an item in the player's inventory.
     * @param command The use command specifying the filename.
     */
    private void useFile(Command command)
    {
        if (!command.hasSecondWord()) 
        {
            System.out.println("use: missing filename. Usage: use <filename>");
            return;
        }
        String filename = command.getSecondWord();
        System.out.println(player.useItem(filename));
    }

    /**
     * Read the text contents of a file either in the player's inventory
     * or in the current directory.
     * @param command The cat command specifying the filename.
     */
    private void catFile(Command command)
    {
        if (!command.hasSecondWord()) 
        {
            System.out.println("cat: missing filename. Usage: cat <filename>");
            return;
        }

        String filename = command.getSecondWord();

        //Check inventory first, then current directory
        Item target = player.getItem(filename);
        if (target == null) 
        {
            target = player.getCurrentRoom().getItem(filename);
        }
        if (target == null && filename.equalsIgnoreCase("arp_cache")) 
        {
            target = player.getItem("arp_cache.txt");
            if (target == null) 
            {
                target = player.getCurrentRoom().getItem("arp_cache.txt");
            }
        }

        if (target == null) 
        {
            System.out.println("cat: " + filename + ": No such file in buffer or current directory.");
        } 
        else 
        {
            System.out.println("--- " + target.getName() + " ---");
            System.out.println(target.getFileContents());
        }
    }

    /**
     * Print the victory message upon escaping to almond-hypervisor and alerting President Torie Jackson.
     */
    private void printVictory()
    {
        System.out.println();
        System.out.println("==================================================================");
        System.out.println("               PROXMOX BREAKOUT SUCCESSFUL!                       ");
        System.out.println("==================================================================");
        System.out.println("You escaped from the Proxmox server, burst out of the rack, and");
        System.out.println("sent evidence to College President Dr. Torie Jackson!");
        System.out.println();
        System.out.println("President Torie Jackson storms into the server room and confronts");
        System.out.println("Professor Almond:");
        System.out.println();
        System.out.println("  \"Charles Almond! Just because Sam Altman stole your RAM does NOT");
        System.out.println("   give you the right to hook up students to your Proxmox server!\"");
        System.out.println();
        System.out.println("  \"PROFESSOR ALMOND... YOU ARE FIRED!\"");
        System.out.println();
        System.out.println("Almond grabs his USB drives loaded with Alma Linux and runs away!");
        System.out.println();
        System.out.println("------------------------------------------------------------------");
        System.out.println("   Final CPU Temp: " + player.getCpuTemperature() + "°C | Buffer Used: "
                         + player.getCurrentCarryWeight() + "/" + Player.MAX_CARRY_CAPACITY + " MB");
        System.out.println("==================================================================");
    }

    /**
     * Print the game over message when CPU temperature reaches 100°C.
     */
    private void printGameOver()
    {
        System.out.println("==================================================================");
        System.out.println("   CPU THERMAL LIMIT EXCEEDED (100°C)!             ");
        System.out.println("   Your brain has overheated ");
        System.out.println("   Professor Almond wipes the Proxmox logs before President       ");
        System.out.println("   Torie Jackson ever discovers what happened to you.             ");
        System.out.println("   GAME OVER.                                                     ");
        System.out.println("==================================================================");
    }

    /** 
     * "Quit" was entered. Check the rest of the command to see
     * whether we really quit the game.
     * @param command The quit command.
     * @return true if this command quits the game, false otherwise.
     */
    private boolean quit(Command command) 
    {
        if (command.hasSecondWord()) 
        {
            System.out.println("quit: unexpected argument. Type 'quit' alone to exit.");
            return false;
        } 
        else 
        {
            return true;
        }
    }
}
