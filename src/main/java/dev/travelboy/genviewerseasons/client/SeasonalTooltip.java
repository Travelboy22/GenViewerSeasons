package dev.travelboy.genviewerseasons.client;

import java.util.List;
import java.util.Locale;

import dev.travelboy.genviewerseasons.SeasonalClimate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The text of the third click step: a spot's temperature over the year at sea level. */
public final class SeasonalTooltip {
    private static final Component TITLE = Component.translatable("genviewerseasons.tooltip.title");
    private static final Component WORKING = Component.translatable("genviewerseasons.tooltip.working").withStyle(ChatFormatting.GRAY);
    private static final Component FAILED = Component.translatable("genviewerseasons.tooltip.failed").withStyle(ChatFormatting.RED);
    private static final Component DAILY = Component.translatable("genviewerseasons.tooltip.daily").withStyle(ChatFormatting.GRAY);
    private static final Component JAN = Component.translatable("genviewerseasons.month.jan");
    private static final Component JUL = Component.translatable("genviewerseasons.month.jul");

    private SeasonalTooltip() {}

    public static List<Component> lines(SeaLevelLookup lookup, int blockX, int blockZ) {
        if (lookup.failed()) {
            return List.of(TITLE, FAILED);
        }
        Float average = lookup.averageAt(blockX, blockZ);
        if (average == null) {
            return List.of(TITLE, WORKING);
        }
        float scale = lookup.temperatureScale();
        boolean coldInJanuary = SeasonalClimate.coldInJanuary(average, blockZ, scale);
        return List.of(
            TITLE,
            Component.translatable("genviewerseasons.tooltip.average", degrees(average)),
            Component.translatable("genviewerseasons.tooltip.low", coldInJanuary ? JAN : JUL,
                degrees(SeasonalClimate.low(average, blockZ, scale))).withStyle(ChatFormatting.AQUA),
            Component.translatable("genviewerseasons.tooltip.high", coldInJanuary ? JUL : JAN,
                degrees(SeasonalClimate.high(average, blockZ, scale))).withStyle(ChatFormatting.GOLD),
            DAILY);
    }

    static String degrees(float celsius) {
        String text = String.format(Locale.ROOT, "%.1f", celsius);
        return text.equals("-0.0") ? "0.0" : text;
    }
}
