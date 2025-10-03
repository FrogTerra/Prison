package me.FrogTerra.Prison.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.FrogTerra.Prison.Prison;
import me.FrogTerra.Prison.player.PlayerProfile;
import me.FrogTerra.Prison.utils.MessageUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.Nullable;

public class PlayerListener implements Listener {

    private final Prison plugin;
    private int playerCount;

    public PlayerListener(int playerCount) {
        this.plugin = Prison.getInstance();
        this.playerCount = playerCount;
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        e.renderer((source, sourceDisplayName, message, viewer) -> {
            if (!(viewer instanceof Player recipient)) return message;

            // Get the player profile synchronously from the PlayerManager's cache
            // This assumes the profile has been loaded previously (e.g., on join)
            PlayerProfile profile = this.plugin.getPlayerManager().getPlayerProfile(source.getUniqueId());

            Component displayName = MessageUtils.parseMessage(profile.getPlayerName());


            Component hoverText = Component.text("Name: ").color(NamedTextColor.WHITE).append(displayName)
                    .append(Component.text("Money: $").color(NamedTextColor.GRAY))
                    .append(Component.text(profile.getPrestige()).color(NamedTextColor.WHITE))
                    .append(Component.text("Level: ").color(NamedTextColor.GRAY))
                    .append(Component.text(profile.getPrestige()).color(NamedTextColor.WHITE))
                    .append(Component.text("Prestige: ").color(NamedTextColor.GRAY))
                    .append(Component.text(profile.getPrestige()).color(NamedTextColor.WHITE));

            // Combine the formatted player name with the message
            Component formattedMessage = displayName.hoverEvent(HoverEvent.showText(hoverText))
                    .clickEvent(ClickEvent.suggestCommand("/msg " + source.getName()))
                    .append(Component.text(" » ").color(NamedTextColor.GRAY)) // Separator
                    .append(message); // The original message component from the event

            return formattedMessage;
        });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        this.plugin.getPlayerManager().loadPlayerProfile(player).thenAccept(profile -> {
            if (profile != null) {
                // Show custom join message after profile is loaded
                Bukkit.getScheduler().runTask(this.plugin, () -> {
                    String message = "<gray>[<green><bold>+</bold><gray>] <white>" + player.getName();
                    if (!player.hasPlayedBefore()) {
                        playerCount++;
                        message += " <bold><gradient:#DC7D09:#FC7B32>#" + playerCount + "</gradient></bold>";
                    }
                    event.joinMessage(MessageUtils.parseMessage(message));
                });
            }
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        event.quitMessage(MessageUtils.parseMessage("<gray>[<red><bold>-</bold><gray>] <white>" + player.getName()));
    }

    public static @Nullable Object getPlayerCount() {
        return getPlayerCount();
    }

}
