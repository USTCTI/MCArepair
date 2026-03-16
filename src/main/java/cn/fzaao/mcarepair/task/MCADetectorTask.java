package cn.fzaao.mcarepair.task;

import cn.fzaao.mcarepair.MCArepair;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;

public class MCADetectorTask implements Runnable {

    private final MCArepair plugin;

    public MCADetectorTask() {
        this.plugin = MCArepair.getInstance();
    }

    @Override
    public void run() {
        info("Starting to detect MCA files...");
        
        AtomicInteger totalFiles = new AtomicInteger();
        AtomicInteger missingFiles = new AtomicInteger();
        AtomicInteger corruptedFiles = new AtomicInteger();
        
        for (World world : Bukkit.getWorlds()) {
            File worldFolder = world.getWorldFolder();
            File regionFolder = new File(worldFolder, "region");
            
            if (!regionFolder.exists() || !regionFolder.isDirectory()) {
                continue;
            }
            
            info("Detecting MCA files for world: " + world.getName());
            
            try {
                Files.walkFileTree(regionFolder.toPath(), new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                        if (file.toString().endsWith(".mca")) {
                            totalFiles.incrementAndGet();
                            String fileName = file.getFileName().toString();
                            
                            if (!Files.exists(file)) {
                                missingFiles.incrementAndGet();
                                severe("MCA file lost: " + fileName + " (world: " + world.getName() + ")");
                                return FileVisitResult.CONTINUE;
                            }
                            
                            try {
                                if (isCorrupted(file)) {
                                    corruptedFiles.incrementAndGet();
                                    warning("MCA file possibly corrupted: " + fileName + " (world: " + world.getName() + ")");
                                }
                            } catch (IOException e) {
                                corruptedFiles.incrementAndGet();
                                error("Failed to read MCA file: " + fileName + " - " + e.getMessage());
                            }
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException e) {
                error("Error traversing region file: " + e.getMessage());
            }
        }
        
        info("MCA file detection completed - Total: " + totalFiles.get() + 
                   ", Missing: " + missingFiles.get() + ", Corrupted: " + corruptedFiles.get());
    }

    private boolean isCorrupted(Path filePath) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(filePath.toFile(), "r")) {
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

    private void error(String message) {
        String logMessage = formatMessage("[ERROR]", message);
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
