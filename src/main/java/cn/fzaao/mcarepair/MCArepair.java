package cn.fzaao.mcarepair;

import cn.fzaao.mcarepair.command.MCACommand;
import cn.fzaao.mcarepair.listener.WorldLoadListener;
import cn.fzaao.mcarepair.task.MCADetectorTask;
import org.bukkit.plugin.java.JavaPlugin;

public final class MCArepair extends JavaPlugin {

    private static MCArepair instance;

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        getCommand("mcarepair").setExecutor(new MCACommand());
        
        getServer().getPluginManager().registerEvents(new WorldLoadListener(), this);
        
        getServer().getScheduler().runTaskTimerAsynchronously(this, new MCADetectorTask(), 20L * 60, 20L * 60);
        
        getLogger().info("MCArepair plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("MCArepair plugin has been disabled!");
    }

    public static MCArepair getInstance() {
        return instance;
    }
}
