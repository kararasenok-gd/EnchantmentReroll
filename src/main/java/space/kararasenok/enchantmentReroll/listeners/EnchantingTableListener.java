package space.kararasenok.enchantmentReroll.listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import space.kararasenok.enchantmentReroll.EnchantSeedMachinations;
import space.kararasenok.enchantmentReroll.RerollMenuHolder;

public class EnchantingTableListener implements Listener {
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEnchantingTableInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (!event.getPlayer().isSneaking()) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (event.getClickedBlock() == null) {
            return;
        }

        if (event.getClickedBlock().getType() != Material.ENCHANTING_TABLE) {
            return;
        }

        if (event.getItem() != null && event.getItem().getType().isBlock()) {
            return;
        }

        EnchantSeedMachinations esm = new EnchantSeedMachinations(event.getPlayer());
        esm.openConfirmationMenu();
        event.setCancelled(true);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof RerollMenuHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getRawSlot() == 3) {
            new EnchantSeedMachinations(player).reroll();
            return;
        }

        if (event.getRawSlot() == 5) {
            player.closeInventory();
        }
    }
}
