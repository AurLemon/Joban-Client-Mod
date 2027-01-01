package com.lx862.jcm.mod.scripting.pids;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lx862.jcm.mod.client.render.PidsDestinationOptions;
import com.lx862.mtrscripting.mod.impl.mtr.pids.ArrivalWrapper;
import com.lx862.mtrscripting.mod.impl.mtr.util.TextUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** JSON components use the same frame snapshot and drawing API as script-created widgets. */
public final class PIDSComponent {
    private final JsonObject data;
    private final String type;
    private final List<PIDSComponent> children = new ArrayList<>();

    static PIDSComponent parse(String json) {
        return new PIDSComponent(JsonParser.parseString(json).getAsJsonObject(), 0);
    }

    private PIDSComponent(JsonObject data, int depth) {
        if (depth > 32) throw new IllegalArgumentException("PIDS component nesting too deep");
        this.data = data;
        type = data.get("component").getAsString();
        if ("cycle".equals(type) && data.has("components")) {
            for (var child : data.getAsJsonArray("components")) children.add(new PIDSComponent(child.getAsJsonObject(), depth + 1));
        }
    }

    private String string(String key, String fallback) {
        return data.has(key) ? data.get(key).getAsString() : fallback;
    }

    private boolean flag(String key, boolean fallback) {
        return data.has(key) ? data.get(key).getAsBoolean() : fallback;
    }

    private double number(String key, double fallback) {
        return data.has(key) ? data.get(key).getAsDouble() : fallback;
    }

    private int color(String key, int fallback) {
        if (!data.has(key)) return fallback;
        var value = data.getAsJsonPrimitive(key);
        return value.isNumber() ? value.getAsInt() : Integer.parseUnsignedInt(value.getAsString().replace("#", ""), 16);
    }

    public void draw(PIDSScriptContext context) {
        context.draw(this);
    }

    PIDSDrawCall<?> resolve(PIDSWrapper panel) {
        if (type.equals("cycle")) {
            int period = (int) number("cycleTime", 20);
            List<PIDSDrawCall<?>> visible = new ArrayList<>();
            for (var child : children) {
                var call = child.resolve(panel);
                if (call != null) visible.add(call);
            }
            if (visible.isEmpty()) return null;
            return visible.get(period <= 0 ? 0 : Math.floorMod(panel.tick / period, visible.size()));
        }
        double x = number("x", 0), y = number("y", 0), width = number("width", panel.width), height = number("height", panel.height);
        if (type.equals("custom_texture") || type.equals("weather_icon")) {
            String texture = type.equals("custom_texture") ? string("textureId", "") : string("weatherIcon" + panel.weather, "");
            if (texture.isEmpty()) return null;
            int tint = color("tint", -1);
            return TextureWrapper.create().texture(texture).pos(x, y).size(width, height).color(tint | 0xFF000000);
        }
        var arrival = panel.arrivals().get((int) number("arrivalIndex", 0));
        String text = switch (type) {
            case "arrival_destination" -> destination(arrival);
            case "arrival_eta" -> eta(arrival);
            case "arrival_car" -> arrival == null ? "" : arrival.carCount() + "卡|" + arrival.carCount()
                    + (arrival.carCount() > 1 ? "-cars" : "-car");
            case "custom_text" -> string("text", "");
            case "platform_text" -> arrival == null ? "" : arrival.platformName();
            case "station_name" -> org.mtr.data.IGui.textOrUntitled(panel.station() == null ? "" : panel.station().getName());
            case "clock" -> formatClock(panel.dayTime, flag("use24h", true), flag("showHour", true),
                    flag("showMin", true), flag("showAMPM", false));
            case "weather_text" -> switch (panel.weather) {
                case "Thunder" -> string("thunderstormText", "Thunderstorm");
                case "Rainy" -> string("rainyText", "Rainy");
                default -> string("sunnyText", "Sunny");
            };
            default -> throw new IllegalArgumentException("Unknown PIDS component " + type);
        };
        if (text == null || text.isEmpty()) return null;
        double scale = number("scale", 1);
        if (!Double.isFinite(scale) || scale <= 0) return null;
        if (!type.equals("arrival_eta")) text = translate(text);
        if (text.isEmpty()) return null;
        if (type.equals("arrival_destination") && arrival != null) {
            String key = switch (arrival.circularState()) {
                case CLOCKWISE -> "gui.mtr.clockwise_via";
                case ANTICLOCKWISE -> "gui.mtr.anticlockwise_via";
                default -> null;
            };
            if (key != null) text = Component.translatable(TextUtil.isCjk(text) ? key + "_cjk" : key, text).getString();
        }
        var label = TextWrapper.create().text(text).scale(scale).size(width / scale, height / scale).color(color("color", 0));
        String font = string("font", "");
        if (font.isBlank()) label.fontMC();
        else label.font(font);
        switch (string("textAlignment", type.equals("platform_text") ? "CENTER" : "LEFT")) {
            case "CENTER" -> { label.centerAlign(); x += width / 2; }
            case "RIGHT" -> { label.rightAlign(); x += width; }
            default -> label.leftAlign();
        }
        switch (string("textOverflowMode", "STRETCH")) {
            case "SCALE" -> label.scaleXY();
            case "MARQUEE" -> label.marquee();
            default -> label.stretchXY();
        }
        return label.pos(x, y);
    }

    private String translate(String text) {
        return switch (string("textTranslationMode", "CYCLE")) {
            case "CJK" -> TextUtil.getCjkParts(text);
            case "NON_CJK" -> TextUtil.getNonCjkParts(text);
            case "MERGE" -> text.replace('|', ' ');
            case "NONE" -> text;
            default -> TextUtil.cycleString(text);
        };
    }

    private String destination(ArrivalWrapper arrival) {
        String override = string("customMessageOverride", "");
        if (arrival == null) return override;
        String destinations = String.join("|", PidsDestinationOptions.getStandardDestinationOptions(
                arrival.routeNumber(), arrival.destination(), true, false));
        return override.isEmpty() ? destinations : destinations + "|" + override;
    }

    private String eta(ArrivalWrapper arrival) {
        if (arrival == null) return "";
        long time = flag("showDeparture", false) ? arrival.departureTime() : arrival.arrivalTime();
        long seconds = (time - System.currentTimeMillis()) / 1000;
        if (seconds <= 0) return "";
        if (flag("useAbsTime", false)) return DateTimeFormatter.ofPattern("HH:mm")
                .withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(time));
        String key = seconds >= 60 ? "gui.mtr.arrival_min" : "gui.mtr.arrival_sec";
        String translation = switch (string("textTranslationMode", "CYCLE")) {
            case "CJK" -> key + "_cjk";
            case "NON_CJK" -> key;
            default -> TextUtil.cycleString(key + "_cjk|" + key);
        };
        return Component.translatable(translation, seconds >= 60 ? seconds / 60 : seconds).getString();
    }

    public static String formatClock(long time, boolean fullDay, boolean hour, boolean minute, boolean amPm) {
        long ticks = Math.floorMod(time + 6000, 24000);
        int hours = (int) (ticks / 1000);
        int minutes = (int) ((ticks % 1000) / 16.8);
        return (hour ? fullDay ? String.format(Locale.ROOT, "%02d", hours) : Integer.toString(hours % 12) : "")
                + (hour && minute ? ":" : "") + (minute ? String.format(Locale.ROOT, "%02d", minutes) : "")
                + (amPm ? (minute ? " " : "") + (hours >= 12 ? "PM" : "AM") : "");
    }
}
