package space.kararasenok.enchantmentReroll;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EnchantSeedMachinations {
    private final Player player;
    private final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(EnchantSeedMachinations.class);
    private final int COST = plugin.getConfig()
            .getInt("cost", 1);
    private final int DAILY_LIMIT = plugin.getConfig().getInt("limitPerDay", 3);
    private final NamespacedKey REROLLS_TODAY_KEY = new NamespacedKey(plugin, "rerollsToday");
    private final NamespacedKey REROLL_DAY_KEY = new NamespacedKey(plugin, "rerollDay");

    public EnchantSeedMachinations(Player player) {
        this.player = player;
    }

    public void openConfirmationMenu() {
        RerollMenuHolder hld = new RerollMenuHolder();

        Inventory inv = Bukkit.createInventory(
                hld, 9,
                Component.text("Reroll enchantments")
        );

        ItemStack cnf = new ItemStack(Material.LIME_WOOL); // Confirm button
        ItemStack cnl = new ItemStack(Material.RED_WOOL); // Cancel button

        ItemMeta ym = cnf.getItemMeta(); // Confirm button meta (ym = "yes" meta)
        ItemMeta nm = cnl.getItemMeta(); // Cancel button meta (nm = "no" meta)

        // Confirm button
        ym.displayName(Component.text("Confirm")
                .color(NamedTextColor.GREEN)
                .decorate(TextDecoration.BOLD));
        ym.lore(List.of(
                Component.text("Cost: " + this.COST + " level(-s)")
        ));

        cnf.setItemMeta(ym);

        // Cancel button
        nm.displayName(Component.text("Cancel")
                .color(NamedTextColor.RED)
                .decorate(TextDecoration.BOLD));

        cnl.setItemMeta(nm);

        inv.setItem(3, cnf);
        inv.setItem(5, cnl);

        this.player.openInventory(inv);
    }

    private float pitchForReroll(int usedToday, int dailyLimit) {
        if (dailyLimit <= 1) {
            return 1.0f;
        }

        float highestPitch = 1.5f;
        float lowestPitch = 0.7f;
        float progress = (float) usedToday / (dailyLimit - 1);

        return highestPitch - progress * (highestPitch - lowestPitch);
    }

    public void reroll() {
        Sound SUCC = Sound.BLOCK_RESPAWN_ANCHOR_CHARGE;
        Sound NOTENOUGHLEVELS = Sound.ENTITY_VILLAGER_NO;
        Sound LIMIT = Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE;

        if (this.COST < 0 || this.DAILY_LIMIT < 1) {
            this.player.closeInventory();
            this.player.sendMessage(Component.text("Reroll configuration is invalid.")
                    .color(NamedTextColor.RED));
            return;
        }

        long currentDay = this.player.getWorld().getFullTime() / 24000L;
        long savedDay = this.player.getPersistentDataContainer().getOrDefault(
                this.REROLL_DAY_KEY, PersistentDataType.LONG, currentDay);
        if (savedDay != currentDay) {
            this.player.getPersistentDataContainer().set(
                    this.REROLLS_TODAY_KEY, PersistentDataType.INTEGER, 0);
            this.player.getPersistentDataContainer().set(
                    this.REROLL_DAY_KEY, PersistentDataType.LONG, currentDay);
        }

        int usedToday = this.player.getPersistentDataContainer().getOrDefault(
                this.REROLLS_TODAY_KEY, PersistentDataType.INTEGER, 0);
        if (usedToday < 0) {
            usedToday = 0;
            this.player.getPersistentDataContainer().set(
                    this.REROLLS_TODAY_KEY, PersistentDataType.INTEGER, 0);
        }
        if (usedToday >= this.DAILY_LIMIT) {
            this.player.closeInventory();
            this.player.playSound(this.player.getLocation(), LIMIT, 1.0f, 1.0f);
            this.player.sendMessage(Component.text(
                    "You've already used up your daily limit! Wait until tomorrow.")
                    .color(NamedTextColor.RED));
            return;
        }

        int lvl = this.player.getLevel();
        if (lvl < this.COST) {
            this.player.closeInventory();
            this.player.playSound(
                    this.player.getLocation(),
                    NOTENOUGHLEVELS,
                    1.0f, 1.0f
            );

            this.player.sendMessage(
                    Component.text(
                            "Not enough levels!"
                    ).color(NamedTextColor.RED)
            );

            return;
        }

        this.player.setEnchantmentSeed(ThreadLocalRandom.current().nextInt());
        this.player.setLevel(lvl - this.COST);
        this.player.getPersistentDataContainer().set(
                this.REROLLS_TODAY_KEY, PersistentDataType.INTEGER, usedToday + 1);
        this.player.getPersistentDataContainer().set(
                this.REROLL_DAY_KEY, PersistentDataType.LONG, currentDay);
        this.player.playSound(this.player.getLocation(), SUCC, 1.0f, 1.0f);
        this.player.closeInventory();
        this.player.sendMessage(Component.text("Enchantments rerolled.")
                .color(NamedTextColor.GREEN));
    }
}
