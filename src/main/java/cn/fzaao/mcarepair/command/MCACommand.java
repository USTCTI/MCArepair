package cn.fzaao.mcarepair.command;

import cn.fzaao.mcarepair.MCArepair;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

public class MCACommand implements CommandExecutor, TabCompleter {

    private final MCArepair plugin;

    public MCACommand() {
        this.plugin = MCArepair.getInstance();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mcarepair.use")) {
            sender.sendMessage("§cYou do not have permission to use this command!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "check":
            case "detect":
                handleCheck(sender, args);
                break;
            case "reload":
                handleReload(sender);
                break;
            case "help":
                sendHelp(sender);
                break;
            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleCheck(CommandSender sender, String[] args) {
        sender.sendMessage("§aStarting to detect MCA files...");
        
        new Thread(() -> {
            int total = 0;
            int missing = 0;
            int corrupted = 0;
            
            for (org.bukkit.World world : org.bukkit.Bukkit.getWorlds()) {
                File worldFolder = world.getWorldFolder();
                File regionFolder = new File(worldFolder, "region");
                
                if (!regionFolder.exists() || !regionFolder.isDirectory()) {
                    continue;
                }
                
                total += scanRegionFolder(regionFolder, missing, corrupted);
            }
            
            sender.sendMessage("§aMCA file detection completed - Total: " + total + ", Missing: " + missing + ", Corrupted: " + corrupted);
        }).start();
    }

    private int scanRegionFolder(File regionFolder, int missing, int corrupted) {
        int count = 0;
        File[] files = regionFolder.listFiles((dir, name) -> name.endsWith(".mca"));
        
        if (files != null) {
            for (File file : files) {
                count++;
                if (!file.exists()) {
                    missing++;
                    severe("MCA file lost: " + file.getName());
                } else {
                    if (isCorrupted(file)) {
                        corrupted++;
                        warning("MCA file possibly corrupted: " + file.getName());
                    }
                }
            }
        }
        return count;
    }

    private boolean isCorrupted(File file) {
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(file, "r")) {
            if (raf.length() < 4096) {
                return true;
            }
            
            byte[] header = new byte[4096];
            raf.readFully(header);
            
            for (int i = 0; i < 4096; i += 4) {
                int offset = (header[i] & 0xFF) << 16 | 
                            (header[i + 1] & 0xFF) << 8 | 
                            (header[i + 2] & 0xFF);
                
                if (offset != 0 && offset < 1) {
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    private void handleReload(CommandSender sender) {
        plugin.reloadConfig();
        sender.sendMessage("§aPlugin configuration has been reloaded!");
        info("Plugin configuration reloaded by: " + sender.getName());
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§9§l═══════ §b§lMCArepair §9§l═══════");
        sender.sendMessage("§b/mcarepair check §7- Detect all MCA files");
        sender.sendMessage("§b/mcarepair detect §7- Detect all MCA files");
        sender.sendMessage("§b/mcarepair reload §7- Reload plugin configuration");
        sender.sendMessage("§9§l═══════════════════════");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("check", "detect", "reload", "help");
            String input = args[0].toLowerCase();
            for (String sub : subCommands) {
                if (sub.startsWith(input)) {
                    completions.add(sub);
                }
            }
        }
        
        return completions;
    }

    private void info(String message) {
        String logMessage = formatMessage("[INFO]", message);
        Bukkit.getConsoleSender().sendMessage(logMessage);
        writeToFile(logMessage, Level.INFO);
    }

    private void warning(String message) {
        String logMessage = formatMessage("[WARNING]", message);
        Bukkit.getConsoleSender().sendMessage(logMessage);
        writeToFile(logMessage, Level.WARNING);
    }

    private void severe(String message) {
        String logMessage = formatMessage("[SEVERE]", message);
        Bukkit.getConsoleSender().sendMessage(logMessage);
        writeToFile(logMessage, Level.SEVERE);
    }

    private String formatMessage(String prefix, String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return "§7[" + timestamp + "] " + prefix + " §f" + message;
    }

    private void writeToFile(String message, Level level) {
        File logDirectory = new File(plugin.getDataFolder(), "logs");
        if (!logDirectory.exists()) {
            logDirectory.mkdirs();
        }
        
        String fileName = "mca-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".log";
        File mcaLogFile = new File(logDirectory, fileName);
        
        if (!mcaLogFile.exists()) {
            try {
                Files.createFile(mcaLogFile.toPath());
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create log file: " + e.getMessage());
            }
        }
        
        String logMessage = "[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] " 
                + message.replace("§[a-zA-Z]", "").replace("§", "") + System.lineSeparator();
        
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(mcaLogFile, true))) {
            writer.write(logMessage);
            writer.flush();
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to write to log file: " + e.getMessage());
        }
    }
}
