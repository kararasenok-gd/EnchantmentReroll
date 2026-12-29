package space.kararasenok.enchantmentReroll;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.plugin.java.JavaPlugin;

public class EnchantmentRerollCommand implements BasicCommand {
    private final JavaPlugin plugin;

    public EnchantmentRerollCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(Component.text("Usage: /enchantreroll reload")
                    .color(NamedTextColor.RED));
            return;
        }

        plugin.reloadConfig();
        sender.sendMessage(Component.text("EnchantmentReroll configuration reloaded.")
                .color(NamedTextColor.GREEN));
    }

    @Override
    public String permission() {
        return "enchantreroll.reload";
    }
}
