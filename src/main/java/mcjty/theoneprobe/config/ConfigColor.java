package mcjty.theoneprobe.config;

import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;

import java.util.regex.Pattern;

final class ConfigColor {
    private static final Pattern HEX = Pattern.compile("(?:#|0[xX])?(?:[a-fA-F0-9]{6}|[a-fA-F0-9]{8})");
    private static final Pattern OPTIONAL = Pattern.compile("(?i:DEFAULT)|" + HEX.pattern());

    private ConfigColor() {}

    static int read(Configuration cfg, String category, String key, String initial, String comment) {
        return read(cfg, category, key, initial, comment, null);
    }

    static int read(Configuration cfg, String category, String key, String initial, String comment, Integer inherited) {
        Pattern pattern = inherited == null ? HEX : OPTIONAL;
        String raw = cfg.getString(key, category, initial, comment, pattern);
        if (!pattern.matcher(raw).matches()) {
            LogManager.getLogger().error("Invalid {}.{} color {}. Resetting to {}.", category, key, raw, initial);
            cfg.getCategory(category).get(key).set(initial);
            raw = initial;
        }
        if (inherited != null && "DEFAULT".equalsIgnoreCase(raw)) {
            return inherited;
        }
        String hex = raw.replaceFirst("^(#|0[xX])", "");
        return (int) Long.parseLong(hex, 16) | (hex.length() == 6 ? 0xff000000 : 0);
    }
}
