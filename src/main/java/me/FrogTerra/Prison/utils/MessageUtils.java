package me.FrogTerra.Prison.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class MessageUtils {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN_SERIALIZER = PlainTextComponentSerializer.plainText();

    /**
     * Parse a MiniMessage string into a Component
     * @param message the message string with MiniMessage formatting
     * @return the parsed Component
     */
    public static Component parseMessage(final String message) {
        if (message == null || message.isEmpty()) {
            return Component.empty();
        }

        try {
            return MINI_MESSAGE.deserialize(message);
        } catch (final Exception exception) {
            // Fallback to plain text if parsing fails
            return Component.text(message);
        }
    }

    /**
     * Convert a Component to plain text (strip all formatting)
     * @param component the component to convert
     * @return the plain text string
     */
    public static String stripColors(final Component component) {
        return PLAIN_SERIALIZER.serialize(component);
    }

    /**
     * Convert a MiniMessage string to plain text (strip all formatting)
     * @param message the message string with MiniMessage formatting
     * @return the plain text string
     */
    public static String stripColors(final String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }

        try {
            final Component component = MINI_MESSAGE.deserialize(message);
            return PLAIN_SERIALIZER.serialize(component);
        } catch (final Exception exception) {
            // Fallback to original message if parsing fails
            return message;
        }
    }

    /**
     * Format time in seconds to a readable format
     * @param seconds the time in seconds
     * @return the formatted time string
     */
    public static String formatTime(final int seconds) {
        if (seconds < 60) {
            return seconds + "s";
        } else if (seconds < 3600) {
            final int minutes = seconds / 60;
            final int remainingSeconds = seconds % 60;
            return minutes + "m " + remainingSeconds + "s";
        } else {
            final int hours = seconds / 3600;
            final int minutes = (seconds % 3600) / 60;
            return hours + "h " + minutes + "m";
        }
    }
}
