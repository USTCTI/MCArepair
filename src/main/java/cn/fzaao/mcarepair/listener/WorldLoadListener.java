package cn.fzaao.mcarepair.listener;

import cn.fzaao.mcarepair.MCArepair;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;

public class WorldLoadListener implements Listener {

    private final MCArepair plugin;

    public WorldLoadListener() {
        this.plugin = MCArepair.getInstance();
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        info("World loaded: " + event.getWorld().getName());
        checkWorldMCAFiles(event.getWorld());
    }

    @EventHandler
    public void onWorldUnload(WorldUnloadEvent event) {
        info("World unloaded: " + event.getWorld().getName());
    }

    private void checkWorldMCAFiles(org.bukkit.World world) {
        info("Enabled MCA monitoring for world: " + world.getName());
    }

    private void info(String message) {
        String logMessage = formatMessage("[INFO]", message);
        Bukkit.getConsoleSender().sendMessage(logMessage);
        writeToFile(logMessage, Level.INFO);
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
