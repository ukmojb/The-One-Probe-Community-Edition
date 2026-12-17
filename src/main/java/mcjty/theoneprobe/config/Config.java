package mcjty.theoneprobe.config;


import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.api.IOverlayStyle;
import mcjty.theoneprobe.api.IProbeConfig;
import mcjty.theoneprobe.api.NumberFormat;
import mcjty.theoneprobe.api.TextStyleClass;
import mcjty.theoneprobe.apiimpl.ProbeConfig;
import mcjty.theoneprobe.apiimpl.styles.DefaultOverlayStyle;
import mcjty.theoneprobe.setup.ModSetup;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static mcjty.theoneprobe.api.TextStyleClass.*;

public class Config {

    public static final int PROBE_NOTNEEDED = 0;
    public static final int PROBE_NEEDED = 1;
    public static final int PROBE_NEEDEDHARD = 2;
    public static final int PROBE_NEEDEDFOREXTENDED = 3;
    public static Configuration mainConfig;
    public static String CATEGORY_THEONEPROBE = "theoneprobe";
    public static String CATEGORY_PROVIDERS = "providers";
    public static final String CATEGORY_JADE = "jade";
    public static String CATEGORY_CLIENT = "client";
    public static int needsProbe = PROBE_NEEDEDFOREXTENDED;

    public static boolean extendedInMain = false;
    public static NumberFormat rfFormat = NumberFormat.COMPACT;
    public static NumberFormat tankFormat = NumberFormat.COMPACT;
    public static boolean hideEmptyTanks = true;
    public static int timeout = 300;
    public static int waitingForServerTimeout = 2000;
    public static int maxPacketToServer = 20000;

    public static boolean supportBaubles = true;
    public static boolean spawnNote = true;

    public static int showSmallChestContentsWithoutSneaking = 0;
    public static int showItemDetailThresshold = 4;
    public static String[] showContentsWithoutSneaking = {"storagedrawers:basicDrawers", "storagedrawersextra:extra_drawers"};
    public static String[] dontShowContentsUnlessSneaking = {};
    public static String[] dontSendNBT = {};
    public static float probeDistance = 6;
    public static boolean probeAccommodateReach = false;
    public static boolean probeEntityDistance = false;
    public static boolean showVillagerCareer = true;
    public static boolean showVillagerCareerLevel = true;
    public enum FluidMode { ANY, NONE, FALLBACK }
    public enum BossBarMode { NO_OPERATION, PUSH_DOWN, HIDE_TOOLTIP, HIDE_BOSS_BAR }

    public static FluidMode fluidMode = FluidMode.ANY;
    public static BossBarMode bossBarOverlapMode = BossBarMode.PUSH_DOWN;
    public static boolean displayBlocks = true, displayEntities = true, displayBosses = true;
    public static boolean hideFromTabList = true, hideFromGUIs = true, hideFromDebug;
    public static boolean itemModNameTooltip, compactNumbers = true;
    public static float disappearingDelay;
    public static boolean showLiquidWithBucket = true;
    public static boolean isVisible = true;
    public static boolean compactEqualStacks = true;
    public static boolean holdKeyToMakeVisible = false;
    public static boolean showDebugInfo = true;
    public static int showBreakProgress = 1;
    public static BreakProgressConfig breakProgress = new BreakProgressConfig(new Configuration(), null);
    public static final String AUTO_WRAP_NONE = "NONE";
    public static final String AUTO_WRAP_ALL_CHANGE = "ALL_CHANGE";
    public static final String AUTO_WRAP_ELEMENT_CHANGE = "ELEMENT_CHANGE";
    public static final String AUTO_WRAP_ELEMENT_SCROLL = "ELEMENT_SCROLL";
    private static final String[] AUTO_WRAP_MODES = {
            AUTO_WRAP_NONE, AUTO_WRAP_ALL_CHANGE, AUTO_WRAP_ELEMENT_CHANGE, AUTO_WRAP_ELEMENT_SCROLL
    };
    private static final String[] DISPLAY_THEMES = {
            TopDisplayTheme.VANILLA.name(), TopDisplayTheme.JADE.name()
    };
    public static String autoWrapMode = AUTO_WRAP_ELEMENT_CHANGE;
    public static float autoWrapColumnHeight = 0.6f;
    public static int autoScrollMaxElements = 6;
    public static boolean boxResizeAnimation = false;
    public static boolean overlayFadeAnimation = false;
    public static float overlayFadeSpeed = 0.6f;
    public static boolean harvestStyleVanilla = true;
    private enum HarvestToolIcons { AUTO, ON, OFF }
    private static HarvestToolIcons harvestToolIcons = HarvestToolIcons.AUTO;
    public static boolean showHarvestToolIcons;
    public static int harvestToolIconMode = 2;
    public static boolean showCustomHarvestLevelName = false;
    public static boolean showEntityModel = true;
    public static float entityModelMaxSize = 25.0f;
    public static boolean showEntityHealth = true;
    public static boolean showEntityArmor = true;
    public static boolean showEntityInfo = true;
    public static int chestContentsBorderColor = 0xff006699;
    public static float tooltipScale = 1.0f;
    public static int rfbarFilledColor = 0xffdd0000;
    public static int rfbarAlternateFilledColor = 0xff430000;
    public static int rfbarBorderColor = 0xff555555;
    public static int tankbarFilledColor = 0xff0000dd;
    public static int tankbarAlternateFilledColor = 0xff000043;
    public static int tankbarBorderColor = 0xff555555;
    public static Map<TextStyleClass, String> defaultTextStyleClasses = new HashMap<>();
    public static Map<TextStyleClass, String> textStyleClasses = new HashMap<>();
    public static int loggingThrowableTimeout = 20000;
    public static boolean showCollarColor = true;
    private static Set<ResourceLocation> inventoriesToShow = null;
    private static Set<ResourceLocation> inventoriesToNotShow = null;
    private static Set<ResourceLocation> dontSendNBTSet = null;
    private static int leftX = 5;
    private static int topY = 5;
    private static int rightX = -1;
    private static int bottomY = -1;
    private static int boxBorderColor = 0xff999999;
    private static int boxFillColor = 0x55006699;
    private static int boxThickness = 2;
    private static int boxOffset = 0;

    public static TopDisplayTheme displayTheme;
    private static IOverlayStyle defaultOverlayStyle;
    private static FluidMode lastFluidMode = FluidMode.ANY;
    private static ProbeConfig defaultConfig = new ProbeConfig();
    private static IProbeConfig realConfig;

    static {
        defaultTextStyleClasses.put(NAME, "white");
        defaultTextStyleClasses.put(MODNAME, "blue,italic");
        defaultTextStyleClasses.put(ERROR, "red,bold");
        defaultTextStyleClasses.put(WARNING, "yellow");
        defaultTextStyleClasses.put(OK, "green");
        defaultTextStyleClasses.put(INFO, "white");
        defaultTextStyleClasses.put(INFOIMP, "blue");
        defaultTextStyleClasses.put(OBSOLETE, "gray,strikethrough");
        defaultTextStyleClasses.put(LABEL, "gray");
        defaultTextStyleClasses.put(PROGRESS, "white");
        textStyleClasses = new HashMap<>(defaultTextStyleClasses);
    }

    public static JadeConfig jade = new JadeConfig(new Configuration());

    public static ProbeConfig getDefaultConfig() {
        return defaultConfig;
    }

    public static IProbeConfig getRealConfig() {
        return realConfig;
    }

    public static boolean isJadeTheme() {
        return displayTheme == TopDisplayTheme.JADE;
    }

    public static void setRealConfig(IProbeConfig config) {
        realConfig = config;
    }

    public static void init(Configuration cfg) {
        loggingThrowableTimeout = cfg.getInt("loggingThrowableTimeout", CATEGORY_THEONEPROBE, loggingThrowableTimeout, 1, 10000000, "How much time (ms) to wait before reporting an exception again");
        needsProbe = cfg.getInt("needsProbe", CATEGORY_THEONEPROBE, needsProbe, 0, 3, "Is the probe needed to show the tooltip? 0 = no, 1 = yes, 2 = yes and clients cannot override, 3 = probe needed for extended info only");
        extendedInMain = cfg.getBoolean("extendedInMain", CATEGORY_THEONEPROBE, extendedInMain, "If true the probe will automatically show extended information if it is in your main hand (so not required to sneak)");
        supportBaubles = cfg.getBoolean("supportBaubles", CATEGORY_THEONEPROBE, supportBaubles, "If true there will be a bauble version of the probe if baubles is present");
        spawnNote = cfg.getBoolean("spawnNote", CATEGORY_THEONEPROBE, spawnNote, "If true there will be a readme note for first-time players");
        showCollarColor = cfg.getBoolean("showCollarColor", CATEGORY_THEONEPROBE, showCollarColor, "If true show the color of the collar of a wolf");
        defaultConfig.setRFMode(cfg.getInt("showRF", CATEGORY_THEONEPROBE, defaultConfig.getRFMode(), 0, 2, "How to display RF: 0 = do not show, 1 = show in a bar, 2 = show as text"));
        defaultConfig.setTankMode(cfg.getInt("showTank", CATEGORY_THEONEPROBE, defaultConfig.getTankMode(), 0, 2, "How to display tank contents: 0 = do not show, 1 = show in a bar, 2 = show as text"));
        hideEmptyTanks = cfg.getBoolean("hideEmptyTanks", CATEGORY_THEONEPROBE, true,
                "Hide empty tanks in containers with multiple fluid tanks. Set to false to show all tanks. Single tanks are always shown when tank information is enabled.");
        int fmt = cfg.getInt("rfFormat", CATEGORY_THEONEPROBE, rfFormat.ordinal(), 0, 2, "Format for displaying RF: 0 = full, 1 = compact, 2 = comma separated");
        rfFormat = NumberFormat.values()[fmt];
        fmt = cfg.getInt("tankFormat", CATEGORY_THEONEPROBE, tankFormat.ordinal(), 0, 2, "Format for displaying tank contents: 0 = full, 1 = compact, 2 = comma separated");
        tankFormat = NumberFormat.values()[fmt];
        timeout = cfg.getInt("timeout", CATEGORY_THEONEPROBE, timeout, 10, 100000, "The amount of milliseconds to wait before updating probe information from the server (this is a client-side config)");
        waitingForServerTimeout = cfg.getInt("waitingForServerTimeout", CATEGORY_THEONEPROBE, waitingForServerTimeout, -1, 100000, "The amount of milliseconds to wait before showing a 'fetch from server' info on the client (if the server is slow to respond) (-1 to disable this feature)");
        maxPacketToServer = cfg.getInt("maxPacketToServer", CATEGORY_THEONEPROBE, maxPacketToServer, -1, 32768, "The maximum packet size to send an itemstack from client to server. Reduce this if you have issues with network lag caused by TOP");
        probeDistance = cfg.getFloat("probeDistance", CATEGORY_THEONEPROBE, probeDistance, 0.1f, 200f, "Distance at which the probe works");
        probeEntityDistance = cfg.getBoolean("probeEntityDistance", CATEGORY_CLIENT, probeEntityDistance, "true means that the probeDistance option will take effect for entity");
        probeAccommodateReach = cfg.getBoolean("probeAccommodateReach", CATEGORY_CLIENT, probeAccommodateReach, "true means that the player's reach distance will override the value of the probeDistance option.");

        initDefaultConfig(cfg);

        showDebugInfo = cfg.getBoolean("showDebugInfo", CATEGORY_THEONEPROBE, showDebugInfo, "If true show debug info with creative probe");
        compactEqualStacks = cfg.getBoolean("compactEqualStacks", CATEGORY_THEONEPROBE, compactEqualStacks, "If true equal stacks will be compacted in the chest contents overlay");
        rfbarFilledColor = parseColor(cfg.getString("rfbarFilledColor", CATEGORY_THEONEPROBE, Integer.toHexString(rfbarFilledColor), "Color for the RF bar"));
        rfbarAlternateFilledColor = parseColor(cfg.getString("rfbarAlternateFilledColor", CATEGORY_THEONEPROBE, Integer.toHexString(rfbarAlternateFilledColor), "Alternate color for the RF bar"));
        rfbarBorderColor = parseColor(cfg.getString("rfbarBorderColor", CATEGORY_THEONEPROBE, Integer.toHexString(rfbarBorderColor), "Color for the RF bar border"));
        tankbarFilledColor = parseColor(cfg.getString("tankbarFilledColor", CATEGORY_THEONEPROBE, Integer.toHexString(tankbarFilledColor), "Color for the tank bar"));
        tankbarAlternateFilledColor = parseColor(cfg.getString("tankbarAlternateFilledColor", CATEGORY_THEONEPROBE, Integer.toHexString(tankbarAlternateFilledColor), "Alternate color for the tank bar"));
        tankbarBorderColor = parseColor(cfg.getString("tankbarBorderColor", CATEGORY_THEONEPROBE, Integer.toHexString(tankbarBorderColor), "Color for the tank bar border"));

        showItemDetailThresshold = cfg.getInt("showItemDetailThresshold", CATEGORY_THEONEPROBE, showItemDetailThresshold, 0, 20, "If the number of items in an inventory is lower or equal then this number then more info is shown");
        showSmallChestContentsWithoutSneaking = cfg.getInt("showSmallChestContentsWithoutSneaking", CATEGORY_THEONEPROBE, showSmallChestContentsWithoutSneaking, 0, 1000, "The maximum amount of slots (empty or not) to show without sneaking");
        showContentsWithoutSneaking = cfg.getStringList("showContentsWithoutSneaking", CATEGORY_THEONEPROBE, showContentsWithoutSneaking, "A list of blocks for which we automatically show chest contents even if not sneaking");
        dontShowContentsUnlessSneaking = cfg.getStringList("dontShowContentsUnlessSneaking", CATEGORY_THEONEPROBE, dontShowContentsUnlessSneaking, "A list of blocks for which we don't show chest contents automatically except if sneaking");
        dontSendNBT = cfg.getStringList("dontSendNBT", CATEGORY_THEONEPROBE, dontSendNBT, "A list of blocks for which we don't send NBT over the network. This is mostly useful for blocks that have HUGE NBT in their pickblock (itemstack)");

        setupStyleConfig(cfg);
    }

    private static void initDefaultConfig(Configuration cfg) {
        defaultConfig.showModName(IProbeConfig.ConfigMode.values()[cfg.getInt("showModName", CATEGORY_THEONEPROBE, defaultConfig.getShowModName().ordinal(), 0, 2, "Show mod name (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showHarvestLevel(IProbeConfig.ConfigMode.values()[cfg.getInt("showHarvestLevel", CATEGORY_THEONEPROBE, defaultConfig.getShowHarvestLevel().ordinal(), 0, 2, "Show harvest level (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showCanBeHarvested(IProbeConfig.ConfigMode.values()[cfg.getInt("showCanBeHarvested", CATEGORY_THEONEPROBE, defaultConfig.getShowCanBeHarvested().ordinal(), 0, 2, "Show if the block can be harvested (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showCropPercentage(IProbeConfig.ConfigMode.values()[cfg.getInt("showCropPercentage", CATEGORY_THEONEPROBE, defaultConfig.getShowCropPercentage().ordinal(), 0, 2, "Show the growth level of crops (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showChestContents(IProbeConfig.ConfigMode.values()[cfg.getInt("showChestContents", CATEGORY_THEONEPROBE, defaultConfig.getShowChestContents().ordinal(), 0, 2, "Show chest contents (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showChestContentsDetailed(IProbeConfig.ConfigMode.values()[cfg.getInt("showChestContentsDetailed", CATEGORY_THEONEPROBE, defaultConfig.getShowChestContentsDetailed().ordinal(), 0, 2, "Show chest contents in detail (0 = not, 1 = always, 2 = sneak), used only if number of items is below 'showItemDetailThresshold'")]);
        defaultConfig.showRedstone(IProbeConfig.ConfigMode.values()[cfg.getInt("showRedstone", CATEGORY_THEONEPROBE, defaultConfig.getShowRedstone().ordinal(), 0, 2, "Show redstone (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showMobHealth(IProbeConfig.ConfigMode.values()[cfg.getInt("showMobHealth", CATEGORY_THEONEPROBE, defaultConfig.getShowMobHealth().ordinal(), 0, 2, "Show mob health (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showMobGrowth(IProbeConfig.ConfigMode.values()[cfg.getInt("showMobGrowth", CATEGORY_THEONEPROBE, defaultConfig.getShowMobGrowth().ordinal(), 0, 2, "Show time to adulthood for baby mobs (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showMobPotionEffects(IProbeConfig.ConfigMode.values()[cfg.getInt("showMobPotionEffects", CATEGORY_THEONEPROBE, defaultConfig.getShowMobPotionEffects().ordinal(), 0, 2, "Show mob potion effects (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showLeverSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showLeverSetting", CATEGORY_THEONEPROBE, defaultConfig.getShowLeverSetting().ordinal(), 0, 2, "Show lever/comparator/repeater settings (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showTankSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showTankSetting", CATEGORY_THEONEPROBE, defaultConfig.getShowTankSetting().ordinal(), 0, 2, "Show tank setting (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showBrewStandSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showBrewStandSetting", CATEGORY_THEONEPROBE, defaultConfig.getShowBrewStandSetting().ordinal(), 0, 2, "Show brewing stand setting (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showMobSpawnerSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showMobSpawnerSetting", CATEGORY_THEONEPROBE, defaultConfig.getShowMobSpawnerSetting().ordinal(), 0, 2, "Show mob spawner setting (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showAnimalOwnerSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showAnimalOwnerSetting", CATEGORY_THEONEPROBE, defaultConfig.getAnimalOwnerSetting().ordinal(), 0, 2, "Show animal owner setting (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showHorseStatSetting(IProbeConfig.ConfigMode.values()[cfg.getInt("showHorseStatSetting", CATEGORY_THEONEPROBE, defaultConfig.getHorseStatSetting().ordinal(), 0, 2, "Show horse stats setting (0 = not, 1 = always, 2 = sneak)")]);
        defaultConfig.showSilverfish(IProbeConfig.ConfigMode.values()[cfg.getInt("showSilverfish", CATEGORY_THEONEPROBE, defaultConfig.getShowSilverfish().ordinal(), 0, 2, "Reveal monster eggs (0 = not, 1 = always, 2 = sneak)")]);

    }

    public static void setProbeNeeded(int probeNeeded) {
        Configuration cfg = mainConfig;
        Config.needsProbe = probeNeeded;
        cfg.get(CATEGORY_THEONEPROBE, "needsProbe", probeNeeded).set(probeNeeded);
        cfg.save();
    }


    public static void setupStyleConfig(Configuration cfg) {
        displayTheme = TopDisplayTheme.valueOf(cfg.getString("DisplayTheme",
                CATEGORY_CLIENT, TopDisplayTheme.VANILLA.name(),
                "Both themes share client display options. JADE uses the jade section for its appearance.", DISPLAY_THEMES));

        leftX = cfg.getInt("boxLeftX", CATEGORY_CLIENT, leftX, -1, 10000, "The distance to the left side of the screen. Use -1 if you don't want to set this");
        rightX = cfg.getInt("boxRightX", CATEGORY_CLIENT, rightX, -1, 10000, "The distance to the right side of the screen. Use -1 if you don't want to set this");
        topY = cfg.getInt("boxTopY", CATEGORY_CLIENT, topY, -1, 10000, "The distance to the top side of the screen. Use -1 if you don't want to set this");
        bottomY = cfg.getInt("boxBottomY", CATEGORY_CLIENT, bottomY, -1, 10000, "The distance to the bottom side of the screen. Use -1 if you don't want to set this");
        boxBorderColor = parseColor(cfg.getString("boxBorderColor", CATEGORY_CLIENT, Integer.toHexString(boxBorderColor), "Color of the border of the box (0 to disable)"));
        boxFillColor = parseColor(cfg.getString("boxFillColor", CATEGORY_CLIENT, Integer.toHexString(boxFillColor), "Color of the box (0 to disable)"));
        boxThickness = cfg.getInt("boxThickness", CATEGORY_CLIENT, boxThickness, 0, 20, "Thickness of the border of the box (0 to disable)");
        boxOffset = cfg.getInt("boxOffset", CATEGORY_CLIENT, boxOffset, 0, 20, "How much the border should be offset (i.e. to create an 'outer' border)");
        showLiquidWithBucket = cfg.getBoolean("showLiquidWithBucket", CATEGORY_CLIENT, showLiquidWithBucket, "If it is true, the liquid will be displayed as a barrel containing that liquid; otherwise, it will simply display the liquid directly.");
        isVisible = cfg.getBoolean("isVisible", CATEGORY_CLIENT, isVisible, "Toggle default probe visibility (client can override)");
        holdKeyToMakeVisible = cfg.getBoolean("holdKeyToMakeVisible", CATEGORY_CLIENT, holdKeyToMakeVisible, "If true then the probe hotkey must be held down to show the tooltip");
        compactEqualStacks = cfg.getBoolean("compactEqualStacks", CATEGORY_CLIENT, compactEqualStacks, "If true equal stacks will be compacted in the chest contents overlay");
        tooltipScale = cfg.getFloat("tooltipScale", CATEGORY_CLIENT, tooltipScale, 0.4f, 5.0f, "The scale of the tooltips, 1 is default, 2 is smaller");
        chestContentsBorderColor = parseColor(cfg.getString("chestContentsBorderColor", CATEGORY_CLIENT, Integer.toHexString(chestContentsBorderColor), "Color of the border of the chest contents box (0 to disable)"));
        showBreakProgress = cfg.getInt("showBreakProgress", CATEGORY_CLIENT, showBreakProgress, 0, 2, "0 means don't show break progress, 1 is show as bar, 2 is show as text");
        breakProgress = new BreakProgressConfig(cfg, null);
        autoWrapMode = loadAutoWrapMode(cfg, CATEGORY_CLIENT);
        autoWrapColumnHeight = cfg.getFloat("autoWrapColumnHeight", CATEGORY_CLIENT, autoWrapColumnHeight, 0.1f, 1.0f, "Maximum target height of a probe column as a fraction of the screen height");
        autoScrollMaxElements = cfg.getInt("autoScrollMaxElements", CATEGORY_CLIENT, autoScrollMaxElements, 1, 100, "Maximum number of non-header elements visible at once in ELEMENT_SCROLL mode");
        boxResizeAnimation = cfg.getBoolean("boxResizeAnimation", CATEGORY_CLIENT, boxResizeAnimation, "If true the probe box smoothly animates size changes when displayed information changes");
        overlayFadeAnimation = cfg.getBoolean("overlayFadeAnimation", CATEGORY_CLIENT, false, "Fade the VANILLA overlay in and out.");
        overlayFadeSpeed = cfg.getFloat("overlayFadeSpeed", CATEGORY_CLIENT, overlayFadeSpeed, 0.1f, 5.0f, "Change in opacity per client tick when the VANILLA overlay fades in or out.");
        loadOverlayOptions(cfg);
        harvestToolIcons = option(cfg, CATEGORY_CLIENT, "showHarvestToolIcons", HarvestToolIcons.AUTO,
                "AUTO shows tool icons only with JADE. ON shows icons in every theme. OFF uses TOP's harvest level line.",
                HarvestToolIcons.values());
        updateHarvestToolIcons();
        harvestToolIconMode = cfg.getInt("harvestToolIconMode", CATEGORY_CLIENT, 2, 1, 2,
                "When tool icons are enabled: 1 = icons only, hide unmatched tools. 2 = icons through diamond, show TOP's harvest level line above diamond.");
        harvestStyleVanilla = cfg.getBoolean("harvestStyleVanilla", CATEGORY_CLIENT, harvestStyleVanilla, "true means shows harvestability with vanilla style icons");
        showCustomHarvestLevelName = cfg.getBoolean("showCustomHarvestLevelName", CATEGORY_CLIENT, showCustomHarvestLevelName, "true means shows Custom harvestLevel (you can chance name in the lang)");
        showEntityModel = cfg.getBoolean("showEntityModel", CATEGORY_CLIENT, showEntityModel, "true means shows entity model");
        entityModelMaxSize = cfg.getFloat("entityModelMaxSize", CATEGORY_CLIENT, entityModelMaxSize, 8.0f, 200.0f, "Maximum rendered width or height of entity models in the probe overlay. Larger models are scaled down to fit");
        showEntityHealth = cfg.getBoolean("showEntityHealth", CATEGORY_CLIENT, showEntityHealth, "true means shows entity health");
        showEntityArmor = cfg.getBoolean("showEntityArmor", CATEGORY_CLIENT, showEntityArmor, "true means shows entity armor value");
        showVillagerCareer = cfg.getBoolean("showVillagerCareer", CATEGORY_CLIENT, showVillagerCareer, "true means shows villager career");
        showVillagerCareerLevel = cfg.getBoolean("showVillagerCareerLevel", CATEGORY_CLIENT, showVillagerCareerLevel, "true means shows villager career level");

        Map<TextStyleClass, String> newformat = new HashMap<>();
        for (TextStyleClass styleClass : textStyleClasses.keySet()) {
            String style = cfg.getString("textStyle" + styleClass.getReadableName(),
                    CATEGORY_CLIENT, textStyleClasses.get(styleClass),
                    "Text style. Use a comma delimited list with colors like: 'red', 'green', 'blue', ... or style codes like 'underline', 'bold', 'italic', 'strikethrough', ...");
            newformat.put(styleClass, style);
        }
        textStyleClasses = newformat;

        extendedInMain = cfg.getBoolean("extendedInMain", CATEGORY_CLIENT, extendedInMain, "If true the probe will automatically show extended information if it is in your main hand (so not required to sneak)");

        jade = new JadeConfig(cfg);
        updateDefaultOverlayStyle();
    }

    private static void updateHarvestToolIcons() {
        showHarvestToolIcons = harvestToolIcons == HarvestToolIcons.ON
                || harvestToolIcons == HarvestToolIcons.AUTO && isJadeTheme();
    }

    private static void loadOverlayOptions(Configuration cfg) {
        ConfigCategory client = cfg.getCategory(CATEGORY_CLIENT);
        if (client.containsKey("showLiquids")) {
            boolean liquids = client.remove("showLiquids").getBoolean();
            if (!client.containsKey("fluidMode") && (!isJadeTheme() || !cfg.hasKey(CATEGORY_JADE, "fluidMode"))) {
                cfg.get(CATEGORY_CLIENT, "fluidMode", liquids ? FluidMode.ANY.name() : FluidMode.NONE.name());
            }
        }
        if (FMLCommonHandler.instance().getSide().isServer()) {
            showEntityInfo = cfg.getBoolean("showEntityInfo", CATEGORY_CLIENT, true, "Allow the server to provide entity information.");
        } else if (client.containsKey("showEntityInfo")) {
            boolean entities = client.remove("showEntityInfo").getBoolean();
            for (String key : new String[]{"displayEntities", "displayBosses"}) {
                if (!client.containsKey(key) && (!isJadeTheme() || !cfg.hasKey(CATEGORY_JADE, key))) {
                    cfg.get(CATEGORY_CLIENT, key, entities);
                }
            }
        }
        for (String key : new String[]{"itemModNameTooltip", "compactNumbers", "displayBlocks", "displayEntities",
                "displayBosses", "fluidMode", "hideFromTabList", "hideFromGUIs", "hideFromDebug",
                "bossBarOverlapMode", "disappearingDelay"}) {
            moveJadeOption(cfg, key);
        }
        itemModNameTooltip = cfg.getBoolean("itemModNameTooltip", CATEGORY_CLIENT, false, "Show the source mod name in inventory item tooltips.");
        compactNumbers = cfg.getBoolean("compactNumbers", CATEGORY_CLIENT, true, "Abbreviate item counts using k, m, b, and t.");
        displayBlocks = cfg.getBoolean("displayBlocks", CATEGORY_CLIENT, true, "Show block information.");
        displayEntities = cfg.getBoolean("displayEntities", CATEGORY_CLIENT, true, "Show information about non-boss entities.");
        displayBosses = cfg.getBoolean("displayBosses", CATEGORY_CLIENT, true, "Show information about bosses.");
        fluidMode = option(cfg, CATEGORY_CLIENT, "fluidMode", FluidMode.ANY, "Show fluids, ignore fluids, or show them only when there is no other target.", FluidMode.values());
        hideFromTabList = cfg.getBoolean("hideFromTabList", CATEGORY_CLIENT, true, "Hide the overlay while the player list is open.");
        hideFromGUIs = cfg.getBoolean("hideFromGUIs", CATEGORY_CLIENT, true, "Hide the overlay while a GUI is open.");
        hideFromDebug = cfg.getBoolean("hideFromDebug", CATEGORY_CLIENT, false, "Hide the overlay while the F3 debug screen is open.");
        bossBarOverlapMode = option(cfg, CATEGORY_CLIENT, "bossBarOverlapMode", BossBarMode.PUSH_DOWN, "When the overlay overlaps a boss bar, allow the overlap, move the overlay down, hide the overlay, or hide the boss bar.", BossBarMode.values());
        disappearingDelay = number(cfg, CATEGORY_CLIENT, "disappearingDelay", 0, 0, 200, "Number of ticks to keep the overlay visible after looking away from a target.");
    }

    private static void moveJadeOption(Configuration cfg, String key) {
        if (!cfg.hasKey(CATEGORY_JADE, key)) {
            return;
        }
        Property old = cfg.getCategory(CATEGORY_JADE).remove(key);
        if (!cfg.hasKey(CATEGORY_CLIENT, key)) {
            cfg.getCategory(CATEGORY_CLIENT).put(key, old);
        }
    }

    static float number(Configuration cfg, String category, String key, float value, float min, float max, String comment) {
        float number = cfg.getFloat(key, category, value, min, max, comment);
        if (Float.isFinite(number)) {
            return number;
        }
        LogManager.getLogger().error("Invalid {}.{} value {}. Resetting to {}.", category, key, number, value);
        cfg.getCategory(category).get(key).set(Float.toString(value));
        return value;
    }

    static <T extends Enum<T>> T option(Configuration cfg, String category, String key, T initial, String comment, T[] options) {
        String[] names = Arrays.stream(options).map(Enum::name).toArray(String[]::new);
        String value = cfg.getString(key, category, initial.name(), comment + " " + String.join(", ", names), names);
        for (T option : options) {
            if (option.name().equalsIgnoreCase(value)) {
                return option;
            }
        }
        LogManager.getLogger().error("Invalid {}.{} value {}. Resetting to {}.", category, key, value, initial);
        cfg.getCategory(category).get(key).set(initial.name());
        return initial;
    }

    static String loadAutoWrapMode(Configuration cfg, String category) {
        ConfigCategory clientCategory = cfg.getCategory(category);
        String defaultMode = AUTO_WRAP_ELEMENT_CHANGE;
        if (CATEGORY_CLIENT.equals(category) && clientCategory.containsKey("autoWrapColumns")) {
            Property legacyProperty = clientCategory.remove("autoWrapColumns");
            if (!clientCategory.containsKey("autoWrapMode")) {
                defaultMode = legacyProperty.getBoolean(true) ? AUTO_WRAP_ALL_CHANGE : AUTO_WRAP_NONE;
            }
        }

        String mode = cfg.getString("autoWrapMode", category, defaultMode,
                "NONE disables wrapping. ALL_CHANGE wraps all elements. ELEMENT_CHANGE keeps the header fixed and wraps the remaining elements. ELEMENT_SCROLL keeps the header fixed and scrolls the remaining elements.",
                AUTO_WRAP_MODES);
        for (String validMode : AUTO_WRAP_MODES) {
            if (validMode.equals(mode)) {
                return mode;
            }
        }

        LogManager.getLogger().error("Invalid {}.autoWrapMode value {}. Resetting to {}.", category, mode, defaultMode);
        cfg.get(category, "autoWrapMode", defaultMode).set(defaultMode);
        return defaultMode;
    }

    public static float getTooltipScale() {
        return isJadeTheme() ? 1.0f / jade.overlayScale : tooltipScale;
    }

    public static boolean requiresVisibilityKey() {
        return isJadeTheme() ? jade.displayMode == JadeConfig.DisplayMode.HOLD_KEY : holdKeyToMakeVisible;
    }

    public static boolean showsLiquids() {
        return fluidMode != FluidMode.NONE;
    }

    private static void saveJade() {
        jade = new JadeConfig(mainConfig);
        updateDefaultOverlayStyle();
        mainConfig.save();
    }

    public static void setTextStyle(TextStyleClass styleClass, String style) {
        Configuration cfg = mainConfig;
        if (isJadeTheme()) {
            cfg.getCategory(CATEGORY_JADE).get("textStyle" + styleClass.getReadableName()).set(style);
            saveJade();
            return;
        }
        Config.textStyleClasses.put(styleClass, style);
        cfg.get(CATEGORY_CLIENT, "textStyle" + styleClass.getReadableName(), style).set(style);
        cfg.save();
    }

    public static void setExtendedInMain(boolean extendedInMain) {
        Configuration cfg = mainConfig;
        Config.extendedInMain = extendedInMain;
        cfg.get(CATEGORY_CLIENT, "extendedInMain", extendedInMain).set(extendedInMain);
        cfg.save();
    }

    public static void setLiquids(boolean liquids) {
        if (showsLiquids()) {
            lastFluidMode = fluidMode;
        }
        fluidMode = liquids ? lastFluidMode : FluidMode.NONE;
        mainConfig.getCategory(CATEGORY_CLIENT).get("fluidMode").set(fluidMode.name());
        mainConfig.save();
    }

    public static void setVisible(boolean visible) {
        Configuration cfg = mainConfig;
        if (isJadeTheme()) {
            cfg.getCategory(CATEGORY_JADE).get("displayTooltip").set(visible);
            saveJade();
            return;
        }
        Config.isVisible = visible;
        cfg.get(CATEGORY_CLIENT, "isVisible", isVisible).set(visible);
        cfg.save();
    }

    public static void setCompactEqualStacks(boolean compact) {
        Configuration cfg = mainConfig;
        Config.compactEqualStacks = compact;
        cfg.get(CATEGORY_CLIENT, "compactEqualStacks", compactEqualStacks).set(compact);
        cfg.save();
    }

    public static void setPos(int leftx, int topy, int rightx, int bottomy) {
        Configuration cfg = mainConfig;
        if (isJadeTheme()) {
            ConfigCategory category = cfg.getCategory(CATEGORY_JADE);
            setJadePosition(category, "X", leftx, rightx);
            setJadePosition(category, "Y", topy, bottomy);
            saveJade();
            return;
        }
        Config.leftX = leftx;
        Config.topY = topy;
        Config.rightX = rightx;
        Config.bottomY = bottomy;
        cfg.get(CATEGORY_CLIENT, "boxLeftX", leftx).set(leftx);
        cfg.get(CATEGORY_CLIENT, "boxRightX", rightx).set(rightx);
        cfg.get(CATEGORY_CLIENT, "boxTopY", topy).set(topy);
        cfg.get(CATEGORY_CLIENT, "boxBottomY", bottomy).set(bottomy);
        cfg.save();
        updateDefaultOverlayStyle();
    }

    private static void setJadePosition(ConfigCategory category, String axis, int start, int end) {
        String anchor = start >= 0 ? "0" : end >= 0 ? "1" : "0.5";
        category.get("overlayPos" + axis).set(anchor);
        category.get("overlayAnchor" + axis).set(anchor);
        category.get("offset" + axis).set(start >= 0 ? start : -Math.max(0, end));
    }

    public static void setScale(float scale) {
        if (isJadeTheme()) {
            mainConfig.getCategory(CATEGORY_JADE).get("overlayScale").set(Float.toString(1.0f / scale));
            saveJade();
            return;
        }
        Configuration cfg = mainConfig;
        tooltipScale = scale;
        cfg.get(CATEGORY_CLIENT, "tooltipScale", tooltipScale).set(tooltipScale);
        cfg.save();
        updateDefaultOverlayStyle();
    }

    public static void setBoxStyle(int thickness, int borderColor, int fillcolor, int offset) {
        Configuration cfg = mainConfig;
        if (isJadeTheme()) {
            ConfigCategory category = cfg.getCategory(CATEGORY_JADE);
            category.get("activeTheme").set("CUSTOM");
            category.get("borderWidth").set(thickness);
            category.get("outlineWidth").set(offset);
            category.get("borderColor").set(String.format("%08X", borderColor));
            category.get("backgroundColor").set(String.format("%08X", fillcolor));
            category.get("opacity").set("1.0");
            category.get("gradient").set(false);
            saveJade();
            return;
        }
        boxThickness = thickness;
        boxBorderColor = borderColor;
        boxFillColor = fillcolor;
        boxOffset = offset;
        cfg.get(CATEGORY_CLIENT, "boxThickness", thickness).set(thickness);
        cfg.get(CATEGORY_CLIENT, "boxBorderColor", Integer.toHexString(borderColor)).set(Integer.toHexString(borderColor));
        cfg.get(CATEGORY_CLIENT, "boxFillColor", Integer.toHexString(fillcolor)).set(Integer.toHexString(fillcolor));
        cfg.get(CATEGORY_CLIENT, "boxOffset", offset).set(offset);
        cfg.save();
        updateDefaultOverlayStyle();
    }

    public static void setDisplayTheme(TopDisplayTheme theme) {
        Configuration cfg = mainConfig;
        displayTheme = theme;
        updateHarvestToolIcons();
        cfg.get(CATEGORY_CLIENT, "DisplayTheme", TopDisplayTheme.VANILLA.name()).set(theme.name());
        cfg.save();
        updateDefaultOverlayStyle();
    }

    private static String configToTextFormat(String input) {
        if ("context".equals(input)) {
            return "context";
        }
        StringBuilder builder = new StringBuilder();
        String[] splitted = StringUtils.split(input, ',');
        for (String s : splitted) {
            TextFormatting format = TextFormatting.getValueByName(s);
            if (format != null) {
                builder.append(format.toString());
            }
        }
        return builder.toString();
    }

    public static String getTextStyle(TextStyleClass styleClass) {
        if (isJadeTheme()) {
            return configToTextFormat(jade.textStyles.get(styleClass));
        }
        if (textStyleClasses.containsKey(styleClass)) {
            return configToTextFormat(textStyleClasses.get(styleClass));
        }
        return "";
    }

    private static int parseColor(String col) {
        try {
            return (int) Long.parseLong(col, 16);
        } catch (NumberFormatException e) {
            LogManager.getLogger().error("Cannot parse {} as a hexadecimal color.", col, e);
            return 0;
        }
    }

    public static void updateDefaultOverlayStyle() {
        if (isJadeTheme()) {
            defaultOverlayStyle = new DefaultOverlayStyle()
                    .borderThickness(jade.borderWidth)
                    .borderColor(jade.borderColor)
                    .boxColor(jade.backgroundColor)
                    .borderOffset(jade.outlineWidth)
                    .location(-1, -1, -1, -1);
            return;
        }
        defaultOverlayStyle = new DefaultOverlayStyle()
                .borderThickness(boxThickness)
                .borderColor(boxBorderColor)
                .boxColor(boxFillColor)
                .borderOffset(boxOffset)
                .location(leftX, rightX, topY, bottomY);
    }

    public static IOverlayStyle getDefaultOverlayStyle() {
        if (defaultOverlayStyle == null) {
            updateDefaultOverlayStyle();
        }
        return defaultOverlayStyle;
    }

    public static Set<ResourceLocation> getInventoriesToShow() {
        if (inventoriesToShow == null) {
            inventoriesToShow = new HashSet<>();
            for (String s : showContentsWithoutSneaking) {
                inventoriesToShow.add(new ResourceLocation(s));
            }
        }
        return inventoriesToShow;
    }

    public static Set<ResourceLocation> getInventoriesToNotShow() {
        if (inventoriesToNotShow == null) {
            inventoriesToNotShow = new HashSet<>();
            for (String s : dontShowContentsUnlessSneaking) {
                inventoriesToNotShow.add(new ResourceLocation(s));
            }
        }
        return inventoriesToNotShow;
    }

    public static Set<ResourceLocation> getDontSendNBTSet() {
        if (dontSendNBTSet == null) {
            dontSendNBTSet = new HashSet<>();
            for (String s : dontSendNBT) {
                dontSendNBTSet.add(new ResourceLocation(s));
            }
        }
        return dontSendNBTSet;
    }


    public static void init() {
        mainConfig = new Configuration(new File(ModSetup.modConfigDir.getPath(), "theoneprobe.cfg"));
        reload(mainConfig);
    }

    public static void reload(Configuration mainConfig) {
        try {
            mainConfig.load();
            mainConfig.addCustomCategoryComment(CATEGORY_THEONEPROBE, "The One Probe configuration");
            mainConfig.addCustomCategoryComment(CATEGORY_PROVIDERS, "Provider configuration");
            mainConfig.addCustomCategoryComment(CATEGORY_CLIENT, "Client-side settings");
            init(mainConfig);
        } catch (Exception e1) {
            TheOneProbe.setup.getLogger().log(Level.ERROR, "Problem loading config file!", e1);
        }
    }


}
