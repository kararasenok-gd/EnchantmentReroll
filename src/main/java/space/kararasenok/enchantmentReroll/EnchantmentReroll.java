package space.kararasenok.enchantmentReroll;

import org.bukkit.plugin.java.JavaPlugin;
import space.kararasenok.enchantmentReroll.listeners.EnchantingTableListener;

public final class EnchantmentReroll extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        registerCommand(
                "enchantreroll",
                "Reloads the EnchantmentReroll configuration",
                new EnchantmentRerollCommand(this)
        );

        getServer().getPluginManager().registerEvents(
                new EnchantingTableListener(),
                this
        );
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}


