package net.oraclehisty.lozhearts.client.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.oraclehisty.lozhearts.compat.AetherCompat;
import net.oraclehisty.lozhearts.compat.ColdSweatCompat;
import net.oraclehisty.lozhearts.compat.EidolonCompat;
import net.oraclehisty.lozhearts.compat.FarmersDelightCompat;
import net.oraclehisty.lozhearts.compat.LegendarySurvivalCompat;
import net.oraclehisty.lozhearts.compat.OverflowingBarsCompat;
import net.oraclehisty.lozhearts.compat.OvereatingCompat;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Draws the quarter-heart health bar and the quarter-armor bar as proper GUI layers.
 *
 * The original mod drew everything from RenderGuiEvent.Pre at fixed screen positions, which meant other HUD mods
 * could neither see nor stack against it. These layers sit directly above the vanilla layers they replace (which are
 * cancelled in HideVanillaHealthBar), start at Gui.leftHeight and advance it by the rows they use.
 *
 * Two layouts:
 * - classic: one icon per 4 points, as many rows as needed (the original behaviour)
 * - stacked: Overflowing Bars style, a single row of 10 icons where every 40 points past the first row are drawn as
 *   an orange (hearts) or cyan (armor) layer on top, with Overflowing Bars' row count next to it
 */
@EventBusSubscriber({Dist.CLIENT})
public class FourWayHealthBarOverlay {
   public static final ResourceLocation HEALTH_LAYER = ResourceLocation.fromNamespaceAndPath("loz_hearts", "health");
   public static final ResourceLocation ARMOR_LAYER = ResourceLocation.fromNamespaceAndPath("loz_hearts", "armor");

   public static final int HEARTS_PER_ROW = 10;
   public static final int SLOT_WIDTH = 8;
   public static final int ROW_HEIGHT = 10;
   public static final int ICON_SIZE = 9;
   // Health plus absorption share two rows when stacked, like Overflowing Bars.
   private static final int STACKED_HEALTH_SLOTS = 2 * HEARTS_PER_ROW;
   // Guard against broken max health / absorption values from other mods, same idea as AppleSkin's limit.
   private static final int MAX_SLOTS = 1000;

   public static final HeartSet NORMAL = HeartSet.of("fullheart", "threequarterheart", "halfheart", "quarterheart");
   public static final HeartSet FROZEN = HeartSet.of("frozenfullheart", "frozenthreequarterheart", "frozenhalfheart", "frozenquarterheart");
   public static final HeartSet ABSORPTION = HeartSet.of(
      "absorptionfullheart", "absorptionthreequarterheart", "absorptionhalfheart", "absorptionquarterheart"
   );
   public static final HeartSet POISONED = HeartSet.of("poisonedfullheart", "poisonedthreequarterheart", "poisonedhalfheart", "poisonedquarterheart");
   public static final HeartSet WITHERED = HeartSet.of("witheredfullheart", "witheredthreequarterheart", "witheredhalfheart", "witheredquarterheart");
   public static final HeartSet MALICE = HeartSet.of("malicefullheart", "malicethreequarterheart", "malicehalfheart", "malicequarterheart");
   public static final HeartSet HARDCORE = HeartSet.of("hardcorefullheart", "hardcorethreequarterheart", "hardcorehalfheart", "hardcorequarterheart");
   public static final HeartSet HARDCORE_ABSORPTION = HeartSet.of(
      "hardcoreabsorptionfullheart", "hardcoreabsorptionthreequarterheart", "hardcoreabsorptionhalfheart", "hardcoreabsorptionquarterheart"
   );
   public static final HeartSet HARDCORE_FROZEN = HeartSet.of(
      "hardcorefrozenfullheart", "hardcorefrozenthreequarterheart", "hardcorefrozenhalfheart", "hardcorefrozenquarterheart"
   );
   public static final HeartSet HARDCORE_POISONED = HeartSet.of(
      "hardcorepoisonfullheart", "hardcorepoisonthreequarterheart", "hardcorepoisonhalfheart", "hardcorepoisonquarterheart"
   );
   public static final HeartSet HARDCORE_WITHERED = HeartSet.of(
      "hardcorewitheredfullheart", "hardcorewitheredthreequarterheart", "hardcorewitheredhalfheart", "hardcorewitheredquarterheart"
   );
   public static final HeartSet HARDCORE_MALICE = HeartSet.of(
      "hardcoremalicefullheart", "hardcoremalicethreequarterheart", "hardcoremalicehalfheart", "hardcoremalicequarterheart"
   );
   public static final HeartSet ARMOR = HeartSet.of("armor_full", "armor_three_quarter", "armor_half", "armor_quarter");
   // Overflowing Bars colours: orange hearts (health and absorption) and cyan armor.
   public static final HeartSet ARMOR_OVERFLOW = HeartSet.armor("armor_overflow_");
   public static final ResourceLocation ARMOR_EMPTY = texture("armor_empty");
   // Looks for each layer past the first row, in order, cycling: Overflowing Bars' own orange / cyan, then the extra
   // per-layer colours (overflowing__bars__layer__colors).
   public static final List<HeartSet> HEART_LAYER_COLOURS = heartLayerColours("");
   public static final List<HeartSet> HARDCORE_HEART_LAYER_COLOURS = heartLayerColours("hardcore");
   public static final List<HeartSet> ARMOR_LAYER_COLOURS = List.of(
      ARMOR_OVERFLOW,
      HeartSet.armor("armor_overflow_gold_"),
      HeartSet.armor("armor_overflow_lime_"),
      HeartSet.armor("armor_overflow_purple_"),
      HeartSet.armor("armor_overflow_red_")
   );
   // Aether Life Shard frames, drawn on top of whatever heart is in the slot (one per heart status, as in Aether).
   public static final HeartSet SHARD = HeartSet.frames("shard");
   public static final HeartSet SHARD_POISONED = HeartSet.frames("shardpoisoned");
   public static final HeartSet SHARD_WITHERED = HeartSet.frames("shardwithered");
   public static final HeartSet SHARD_FROZEN = HeartSet.frames("shardfrozen");
   public static final HeartSet SHIELD = HeartSet.of("shieldfullheart", "shieldthreequarterheart", "shieldhalfheart", "shieldquarterheart");
   public static final HeartSet HARDCORE_SHIELD = HeartSet.of(
      "hardcoreshieldfullheart", "hardcoreshieldthreequarterheart", "hardcoreshieldhalfheart", "hardcoreshieldquarterheart"
   );
   public static final ResourceLocation EMPTY_HEART = texture("emptyheart");
   public static final ResourceLocation BROKEN_HEART = texture("brokenheart");
   public static final ResourceLocation BROKEN_HALF_HEART = texture("brokenhalfheart");

   // Eidolon: Repraised ethereal hearts and Chilled frost; Overeating Plus fat armor (drawn over the hearts).
   public static final HeartSet ETHEREAL = HeartSet.of("etherealfullheart", "etherealthreequarterheart", "etherealhalfheart", "etherealquarterheart");
   public static final ResourceLocation ETHEREAL_EMPTY_HEART = texture("etherealemptyheart");
   public static final HeartSet CHILLED = HeartSet.frames("chilled");
   // Cold Sweat frozen health: ice over filled hearts (and its hardcore form) and dark ice over empty containers
   public static final HeartSet COLD_SWEAT_ICE = HeartSet.frames("csfrozen");
   public static final HeartSet HARDCORE_COLD_SWEAT_ICE = HeartSet.frames("hardcorecsfrozen");
   public static final HeartSet COLD_SWEAT_ICE_CONTAINER = HeartSet.frames("csfrozencontainer");
   // Fat armor takes on the look of the hearts it covers: one set per heart type, plain fat for anything unmapped.
   public static final FatHearts FAT = FatHearts.of("");
   private static final Map<HeartSet, FatHearts> FAT_BY_HEARTS = new IdentityHashMap<>(Map.ofEntries(
      Map.entry(NORMAL, FAT),
      Map.entry(HARDCORE, FatHearts.of("hardcore")),
      Map.entry(POISONED, FatHearts.of("poisoned")),
      Map.entry(HARDCORE_POISONED, FatHearts.of("hardcorepoison")),
      Map.entry(WITHERED, FatHearts.of("withered")),
      Map.entry(HARDCORE_WITHERED, FatHearts.of("hardcorewithered")),
      Map.entry(MALICE, FatHearts.of("malice")),
      Map.entry(HARDCORE_MALICE, FatHearts.of("hardcoremalice")),
      Map.entry(FROZEN, FatHearts.of("frozen")),
      Map.entry(HARDCORE_FROZEN, FatHearts.of("hardcorefrozen"))
   ));

   // Optional integrations; they never draw unless their mod is loaded.
   private static final boolean AETHER_LOADED = ModList.get().isLoaded("aether");
   private static final boolean LSO_LOADED = ModList.get().isLoaded("legendarysurvivaloverhaul");
   private static final boolean EIDOLON_LOADED = ModList.get().isLoaded("eidolon_repraised");
   private static final boolean FARMERS_DELIGHT_LOADED = ModList.get().isLoaded("farmersdelight");
   private static final boolean OVEREATING_LOADED = ModList.get().isLoaded("overatingplus");
   private static final boolean COLD_SWEAT_LOADED = ModList.get().isLoaded("cold_sweat");

   // Quarter hearts for modded Gui.HeartType constants, by enum name
   private static final Map<String, ModdedHearts> MODDED_HEARTS = new ConcurrentHashMap<>();
   // Looks that replace normal hearts while a mod's condition holds (e.g. Tough As Nails overheating), first match wins
   private static final List<NormalHeartsOverride> NORMAL_HEART_OVERRIDES = new CopyOnWriteArrayList<>();

   // How long frozen hearts stay after the player stops showing as fully frozen, see showFrozen
   private static final int FROZEN_GRACE_TICKS = 3;
   private static int lastFullyFrozenTick = -1; // -1: not frozen since the client started

   /** Screen y of the first heart row from the last frame, or -1 if the hearts were not drawn. Used by compat overlays. */
   public static int lastHealthTop = -1;

   @SubscribeEvent
   public static void registerLayers(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, HEALTH_LAYER, FourWayHealthBarOverlay::renderHealth);
      event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, ARMOR_LAYER, FourWayHealthBarOverlay::renderArmor);
   }

   public static boolean isActive() {
      return ZeldaRenderConfigConfiguration.FOUR_WAY_HEARTS.get();
   }

   public static boolean drawsArmor() {
      return isActive() && ZeldaRenderConfigConfiguration.ZELDA_ARMOR_BAR.get();
   }

   private static boolean overflowingBarsStyle() {
      return ZeldaRenderConfigConfiguration.OVERFLOWING_BARS_STYLE.get() && ModList.get().isLoaded("overflowingbars");
   }

   public static boolean stackHealth() {
      return overflowingBarsStyle() && OverflowingBarsCompat.stackHealth();
   }

   public static boolean stackArmor() {
      return overflowingBarsStyle() && OverflowingBarsCompat.stackArmor();
   }

   private static Player hudPlayer(Minecraft mc) {
      if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
         return null;
      }

      return mc.player;
   }

   private static void renderHealth(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      Player player = hudPlayer(mc);
      if (!isActive() || player == null) {
         lastHealthTop = -1;
         return;
      }

      HealthLayout layout = HealthLayout.of(player, stackHealth());
      if (layout == null) {
         lastHealthTop = -1;
         return;
      }

      int left = guiGraphics.guiWidth() / 2 - 91;
      int top = guiGraphics.guiHeight() - mc.gui.leftHeight;
      boolean hardcore = player.level().getLevelData().isHardcore();
      HeartSet hearts = heartSetFor(player, hardcore);
      Layers healthLayers = layout.stacked ? healthLayers(hearts, hardcore) : Layers.single(hearts);

      HeartSet shard = shardFramesFor(hearts);

      RenderSystem.enableBlend();
      for (int slot = 0; slot < layout.containers; slot++) {
         int state = slotState(layout.health, slot, layout.containers, layout.stacked);
         drawSlot(guiGraphics, left, top, slot, layout.health, layout.containers, layout.stacked, healthLayers, EMPTY_HEART);
         // Partial on a single row; always a full heart once Overflowing Bars layers stack over each other.
         int filled = Math.min(4, state);
         // Like Eidolon, Chilled frosts the filled health hearts.
         if (state > 0 && layout.chilled) {
            blit(guiGraphics, CHILLED.forQuarters(filled), left, top, slot);
         }
      }

      // Cold Sweat frozen health covers the first hearts: dark ice over the frozen part that has no health, light ice
      // over the frozen part that does. Single row: as full as the heart is; stacked layers are full hearts.
      HeartSet ice = hardcore ? HARDCORE_COLD_SWEAT_ICE : COLD_SWEAT_ICE;
      for (int slot = 0; slot < layout.containers && layout.frozen > slot * 4; slot++) {
         int frozen = clampQuarters(layout.frozen - slot * 4);
         int filled = layout.stacked && layout.health > layout.containers * 4 ? 4 : clampQuarters(layout.health - slot * 4);
         if (frozen > filled) {
            blit(guiGraphics, COLD_SWEAT_ICE_CONTAINER.forQuarters(frozen), left, top, slot);
         }

         if (Math.min(frozen, filled) > 0) {
            blit(guiGraphics, ice.forQuarters(Math.min(frozen, filled)), left, top, slot);
         }
      }

      // Overeating fat armor sits over the hearts from the left, with its own containers past them, in the variant
      // matching the hearts it covers.
      FatHearts fatHearts = FAT_BY_HEARTS.getOrDefault(hearts, FAT);
      for (int slot = 0; slot < layout.fatSlots; slot++) {
         if (slot >= layout.containers) {
            blit(guiGraphics, fatHearts.empty(), left, top, slot);
         }

         int fat = clampQuarters(layout.fat - slot * 4);
         if (fat > 0) {
            blit(guiGraphics, fatHearts.hearts().overlayForQuarters(fat), left, top, slot);
         }
      }

      // Aether Life Shards: a silver aura over the first hearts, as many as the health Life Shards add, on whatever
      // Overflowing Bars layer is showing. Drawn last so it sits on top of every heart in the slot, the see-through
      // centre showing the heart beneath. It only covers hearts you still have, so damage below that much health
      // takes it away; the last aura heart is cut to the quarter.
      for (int slot = 0; slot < layout.containers; slot++) {
         int aura = clampQuarters(layout.lifeShardAura - slot * 4);
         if (aura > 0) {
            blit(guiGraphics, shard.forQuarters(aura), left, top, slot);
         }
      }

      for (int i = 0; i < layout.brokenSlots; i++) {
         blit(guiGraphics, layout.broken - i * 4 >= 3 ? BROKEN_HEART : BROKEN_HALF_HEART, left, top, layout.brokenStart() + i);
      }

      HeartSet shield = hardcore ? HARDCORE_SHIELD : SHIELD;
      for (int i = 0; i < layout.shieldSlots; i++) {
         drawSlot(guiGraphics, left, top, layout.shieldStart() + i, layout.shield, layout.shieldSlots, false, Layers.single(shield), null, i);
      }

      HeartSet absorption = hardcore ? HARDCORE_ABSORPTION : ABSORPTION;
      Layers absorptionLayers = layout.stacked ? absorptionLayers(hearts, absorption, hardcore) : Layers.single(absorption);
      for (int i = 0; i < layout.absorptionSlots; i++) {
         drawSlot(
            guiGraphics,
            left,
            top,
            layout.absorptionStart() + i,
            layout.absorption,
            layout.absorptionCapacitySlots,
            layout.stacked,
            absorptionLayers,
            null,
            i
         );
      }

      for (int i = 0; i < layout.etherealSlots; i++) {
         int slot = layout.etherealStart() + i;
         blit(guiGraphics, ETHEREAL_EMPTY_HEART, left, top, slot);
         int ethereal = clampQuarters(layout.ethereal - i * 4);
         if (ethereal > 0) {
            blit(guiGraphics, ETHEREAL.overlayForQuarters(ethereal), left, top, slot);
         }
      }
      RenderSystem.disableBlend();

      if (FARMERS_DELIGHT_LOADED && ZeldaRenderConfigConfiguration.FARMERS_DELIGHT_COMFORT.get() && FarmersDelightCompat.showComfort(player)) {
         FarmersDelightCompat.drawComfort(guiGraphics, left, top, Math.min(HEARTS_PER_ROW, layout.containers), mc.gui.getGuiTicks());
      }

      if (layout.stacked && OverflowingBarsCompat.healthRowCount()) {
         OverflowingBarsCompat.drawRowCount(guiGraphics, left, top, layout.health, layout.containers * 4);
         if (layout.absorptionSlots > 0) {
            OverflowingBarsCompat.drawRowCount(
               guiGraphics, left, slotY(top, layout.absorptionStart()), layout.absorption, layout.absorptionCapacitySlots * 4
            );
         }
      }

      lastHealthTop = top;
      mc.gui.leftHeight += rowsFor(layout.totalSlots()) * ROW_HEIGHT;
   }

   private static void renderArmor(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      Player player = hudPlayer(mc);
      if (!drawsArmor() || player == null) {
         return;
      }

      int armor = player.getArmorValue();
      if (armor <= 0) {
         return;
      }

      boolean stacked = stackArmor();
      // Overflowing Bars draws the whole row of armor points, empty ones included, unless skip_empty_armor_points is on.
      boolean showEmpty = stacked && !OverflowingBarsCompat.armorSkipEmpty();
      int slots = stacked ? (showEmpty ? HEARTS_PER_ROW : Math.min(HEARTS_PER_ROW, slotsFor(armor))) : Math.min(MAX_SLOTS, slotsFor(armor));
      int capacitySlots = stacked ? HEARTS_PER_ROW : slots;
      Layers layers = stacked
         ? Layers.coloured(ARMOR, ARMOR_LAYER_COLOURS, OverflowingBarsCompat.armorColorizeFirstRow(), OverflowingBarsCompat.armorInverseColoring())
         : Layers.single(ARMOR);
      int left = guiGraphics.guiWidth() / 2 - 91;
      int top = guiGraphics.guiHeight() - mc.gui.leftHeight;

      RenderSystem.enableBlend();
      for (int slot = 0; slot < slots; slot++) {
         drawSlot(guiGraphics, left, top, slot, armor, capacitySlots, stacked, layers, showEmpty ? ARMOR_EMPTY : null);
      }
      RenderSystem.disableBlend();

      if (stacked && OverflowingBarsCompat.armorRowCount()) {
         OverflowingBarsCompat.drawRowCount(guiGraphics, left, top, armor, capacitySlots * 4);
      }

      mc.gui.leftHeight += rowsFor(slots) * ROW_HEIGHT;
   }

   /**
    * Draws AppleSkin's "health restored by this food" preview as flashing quarter hearts on top of the health bar.
    * Only slots that would gain health are drawn, using the icon they would show afterwards.
    */
   public static void drawHealthPreview(GuiGraphics guiGraphics, Player player, float modifiedHealth, float alpha) {
      HealthLayout layout = HealthLayout.of(player, stackHealth());
      if (layout == null || lastHealthTop < 0) {
         return;
      }

      boolean hardcore = player.level().getLevelData().isHardcore();
      HeartSet hearts = hardcore ? HARDCORE : NORMAL;
      Layers layers = layout.stacked ? healthLayers(hearts, hardcore) : Layers.single(hearts);
      int left = guiGraphics.guiWidth() / 2 - 91;
      int restored = (int)Math.floor(modifiedHealth);

      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      for (int slot = 0; slot < layout.containers; slot++) {
         int before = slotState(layout.health, slot, layout.containers, layout.stacked);
         int after = slotState(restored, slot, layout.containers, layout.stacked);
         if (after > before) {
            blit(guiGraphics, frontIcon(restored, slot, layout.containers, layout.stacked, layers), left, lastHealthTop, slot);
         }
      }
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   /**
    * What a slot shows for a value in quarters, encoded as layer * 4 + quarters on that layer (0 = empty).
    * Higher always means more filled, which the health preview relies on.
    * Classic: the slot holds quarters 4*slot+1 .. 4*slot+4. Stacked: once the row is full, the remainder is drawn as
    * further layers over the same slots.
    */
   public static int slotState(int value, int slot, int slots, boolean stacked) {
      int capacity = slots * 4;
      if (!stacked || value <= capacity) {
         return clampQuarters(value - slot * 4);
      }

      int layer = (value - 1) / capacity;
      int quarters = clampQuarters((value - 1) % capacity + 1 - slot * 4);
      return quarters > 0 ? layer * 4 + quarters : layer * 4;
   }

   /**
    * The looks of a stacked bar, following Overflowing Bars (HealthBarRenderer / ArmorBarRenderer). Layer 1 is the first
    * layer past one full row. The top layer (the part of the value past the last full row) is drawn in that layer's
    * colour over a full icon of the layer beneath it. Overflowing Bars has one colour for every layer, with the normal
    * look beneath; with per-layer colours each layer gets the next colour in the list and sits over the previous one.
    * A single row uses the normal look, or the first colour with colorize_first_row. inverse_coloring swaps the
    * normal look and the colour (per-layer colours don't apply then).
    */
   private record Layers(HeartSet normal, List<HeartSet> colours, boolean colorizeFirstRow, boolean inverse, boolean perLayer) {
      static Layers single(HeartSet set) {
         return new Layers(set, List.of(set), false, false, false);
      }

      static Layers coloured(HeartSet normal, List<HeartSet> colours, boolean colorizeFirstRow, boolean inverseColoring) {
         boolean perLayer = !inverseColoring && ZeldaRenderConfigConfiguration.OVERFLOWING_BARS_LAYER_COLORS.get();
         return new Layers(normal, colours, colorizeFirstRow, inverseColoring, perLayer);
      }

      HeartSet colour(int layer) {
         return this.perLayer ? this.colours.get((layer - 1) % this.colours.size()) : this.colours.get(0);
      }

      HeartSet top(int layer) {
         return this.inverse ? this.normal : this.colour(layer);
      }

      HeartSet lower(int layer) {
         if (this.inverse) {
            return this.colour(layer);
         }

         return this.perLayer && layer > 1 ? this.colour(layer - 1) : this.normal;
      }

      HeartSet singleRow() {
         return this.colorizeFirstRow ? this.top(1) : this.inverse ? this.colour(1) : this.normal;
      }
   }

   private static List<HeartSet> heartLayerColours(String prefix) {
      return List.of(
         HeartSet.of(prefix + "overflowfullheart", prefix + "overflowthreequarterheart", prefix + "overflowhalfheart", prefix + "overflowquarterheart"),
         heartColour(prefix, "yellow"),
         heartColour(prefix, "lime"),
         heartColour(prefix, "teal"),
         heartColour(prefix, "blue"),
         heartColour(prefix, "purple"),
         heartColour(prefix, "pink")
      );
   }

   private static HeartSet heartColour(String prefix, String colour) {
      String name = prefix + "overflow" + colour;
      return HeartSet.of(name + "fullheart", name + "threequarterheart", name + "halfheart", name + "quarterheart");
   }

   /**
    * Like Overflowing Bars: normal hearts get orange for the top layer once there is more than one; vanilla status
    * hearts (poison, wither, frozen) and modded heart types keep their own look on every layer.
    */
   private static Layers healthLayers(HeartSet hearts, boolean hardcore) {
      if (hearts != NORMAL && hearts != HARDCORE) {
         return Layers.single(hearts);
      }

      return Layers.coloured(
         hearts,
         hardcore ? HARDCORE_HEART_LAYER_COLOURS : HEART_LAYER_COLOURS,
         OverflowingBarsCompat.healthColorizeFirstRow(),
         OverflowingBarsCompat.healthInverseColoring()
      );
   }

   /**
    * Like Overflowing Bars: the top absorption layer is always orange (inverse_coloring and colorize_first_row only
    * affect health), and under poison, wither or frost the absorption hearts take that look too.
    */
   private static Layers absorptionLayers(HeartSet hearts, HeartSet absorption, boolean hardcore) {
      if (hearts == POISONED || hearts == HARDCORE_POISONED || hearts == WITHERED || hearts == HARDCORE_WITHERED
         || hearts == MALICE || hearts == HARDCORE_MALICE || hearts == FROZEN || hearts == HARDCORE_FROZEN) {
         return Layers.single(hearts);
      }

      return Layers.coloured(absorption, hardcore ? HARDCORE_HEART_LAYER_COLOURS : HEART_LAYER_COLOURS, false, false);
   }

   private static void drawSlot(
      GuiGraphics guiGraphics, int left, int top, int slot, int value, int slots, boolean stacked, Layers layers, ResourceLocation empty
   ) {
      drawSlot(guiGraphics, left, top, slot, value, slots, stacked, layers, empty, slot);
   }

   /**
    * Draws position `index` of a bar holding `value` quarters over `slots` icons, at screen slot `slot`.
    * Single row: the icon for how full it is. Stacked past one row (Overflowing Bars): a full `lower` icon with the top
    * layer's part drawn over it in the `top` look; positions the top layer doesn't reach show a full `lower` icon.
    */
   private static void drawSlot(
      GuiGraphics guiGraphics, int left, int top, int slot, int value, int slots, boolean stacked, Layers layers, ResourceLocation empty, int index
   ) {
      int capacity = slots * 4;
      if (!stacked || value <= capacity) {
         int quarters = clampQuarters(value - index * 4);
         if (quarters > 0) {
            blit(guiGraphics, (stacked ? layers.singleRow() : layers.normal()).forQuarters(quarters), left, top, slot);
         } else if (empty != null) {
            blit(guiGraphics, empty, left, top, slot);
         }

         return;
      }

      int layer = (value - 1) / capacity;
      int quarters = clampQuarters((value - 1) % capacity + 1 - index * 4);
      if (quarters == 4) {
         blit(guiGraphics, layers.top(layer).full(), left, top, slot);
      } else {
         blit(guiGraphics, layers.lower(layer).full(), left, top, slot);
         if (quarters > 0) {
            blit(guiGraphics, layers.top(layer).overlayForQuarters(quarters), left, top, slot);
         }
      }
   }

   /** The icon a slot shows on top for a value: what the AppleSkin health preview draws. */
   private static ResourceLocation frontIcon(int value, int slot, int slots, boolean stacked, Layers layers) {
      int capacity = slots * 4;
      if (!stacked || value <= capacity) {
         return (stacked ? layers.singleRow() : layers.normal()).forQuarters(clampQuarters(value - slot * 4));
      }

      int layer = (value - 1) / capacity;
      int quarters = clampQuarters((value - 1) % capacity + 1 - slot * 4);
      return quarters > 0 ? layers.top(layer).overlayForQuarters(quarters) : layers.lower(layer).full();
   }

   private static void blit(GuiGraphics guiGraphics, ResourceLocation texture, int left, int top, int slot) {
      guiGraphics.blit(texture, slotX(left, slot), slotY(top, slot), 0.0F, 0.0F, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
   }

   /**
    * Lets an optional integration give a modded Gui.HeartType (an enum constant added through NeoForge's enum
    * extension, matched by name) its own quarter hearts. Unregistered modded types fall back to normal hearts.
    */
   public static void registerHeartType(String enumName, BooleanSupplier enabled, HeartSet normal, HeartSet hardcore) {
      MODDED_HEARTS.put(enumName, new ModdedHearts(enabled, normal, hardcore));
   }

   /** Same, plus the fat armor variants (Overeating Plus) to draw over those hearts. */
   public static void registerHeartType(
      String enumName, BooleanSupplier enabled, HeartSet normal, HeartSet hardcore, FatHearts fatNormal, FatHearts fatHardcore
   ) {
      registerHeartType(enumName, enabled, normal, hardcore);
      synchronized (FAT_BY_HEARTS) {
         FAT_BY_HEARTS.put(normal, fatNormal);
         FAT_BY_HEARTS.put(hardcore, fatHardcore);
      }
   }

   /**
    * Lets an optional integration replace normal hearts (only normal ones, not poisoned, withered, frozen or modded
    * types) while `applies` holds for the player, e.g. Tough As Nails' overheated hearts. Fat armor variants included.
    */
   public static void registerNormalHeartsOverride(
      BooleanSupplier enabled,
      Predicate<Player> applies,
      HeartSet normal,
      HeartSet hardcore,
      FatHearts fatNormal,
      FatHearts fatHardcore
   ) {
      NORMAL_HEART_OVERRIDES.add(new NormalHeartsOverride(enabled, applies, normal, hardcore));
      synchronized (FAT_BY_HEARTS) {
         FAT_BY_HEARTS.put(normal, fatNormal);
         FAT_BY_HEARTS.put(hardcore, fatHardcore);
      }
   }

   /**
    * Player.isFullyFrozen(), held for a few ticks after it was last true. Tough As Nails keeps an icy player right at the
    * freezing threshold, but its client side doesn't get the data it needs to keep freezing, so the client thaws the
    * player by 2 every tick until the server's value arrives again. That dips below the threshold every other tick and
    * made frozen hearts flash. Leaving freezing just shows a few ticks late.
    */
   private static boolean showFrozen(Player player) {
      if (player.isFullyFrozen()) {
         lastFullyFrozenTick = player.tickCount;
         return true;
      }

      // tickCount restarts for a new player entity (respawn, dimension change), so an earlier tick is a stale one
      return lastFullyFrozenTick >= 0 && player.tickCount >= lastFullyFrozenTick && player.tickCount - lastFullyFrozenTick <= FROZEN_GRACE_TICKS;
   }

   /**
    * Picks hearts the way vanilla does: poison, then wither, then frozen, then normal, and then lets other mods change
    * it through NeoForge's PlayerHeartTypeEvent (vanilla fires it from Gui.HeartType.forPlayer, which no longer runs
    * because the vanilla health layer is cancelled). That is how e.g. The Undergarden's Virulence hearts come through.
    */
   public static HeartSet heartSetFor(Player player, boolean hardcore) {
      Gui.HeartType vanilla;
      if (player.hasEffect(MobEffects.POISON)) {
         vanilla = Gui.HeartType.POISIONED; // sic, Mojang's spelling
      } else if (player.hasEffect(MobEffects.WITHER)) {
         vanilla = Gui.HeartType.WITHERED;
      } else if (showFrozen(player)) {
         vanilla = Gui.HeartType.FROZEN;
      } else {
         vanilla = Gui.HeartType.NORMAL;
      }

      // An if chain rather than a switch: the enum can carry constants added by other mods at runtime.
      Gui.HeartType type = EventHooks.firePlayerHeartTypeEvent(player, vanilla);
      if (type == Gui.HeartType.POISIONED) {
         return hardcore ? HARDCORE_POISONED : POISONED;
      } else if (type == Gui.HeartType.WITHERED) {
         if (ZeldaRenderConfigConfiguration.MALICE_HEARTS.get()) {
            return hardcore ? HARDCORE_MALICE : MALICE;
         }

         return hardcore ? HARDCORE_WITHERED : WITHERED;
      } else if (type == Gui.HeartType.FROZEN) {
         return hardcore ? HARDCORE_FROZEN : FROZEN;
      }

      ModdedHearts modded = MODDED_HEARTS.get(type.name());
      if (modded != null && modded.enabled().getAsBoolean()) {
         return hardcore ? modded.hardcore() : modded.normal();
      }

      if (type == Gui.HeartType.NORMAL) {
         for (NormalHeartsOverride override : NORMAL_HEART_OVERRIDES) {
            if (override.enabled().getAsBoolean() && override.applies().test(player)) {
               return hardcore ? override.hardcore() : override.normal();
            }
         }
      }

      return hardcore ? HARDCORE : NORMAL;
   }

   /** One container per 4 max health, rounded up. */
   public static int containerCount(float maxHealth) {
      return maxHealth > 0.0F ? (int)Math.ceil(maxHealth / 4.0F) : 0;
   }

   private static int slotsFor(int quarters) {
      return quarters > 0 ? (quarters + 3) / 4 : 0;
   }

   private static int clampQuarters(int quarters) {
      return Math.max(0, Math.min(4, quarters));
   }

   public static int slotX(int left, int slot) {
      return left + slot % HEARTS_PER_ROW * SLOT_WIDTH;
   }

   public static int slotY(int top, int slot) {
      return top - slot / HEARTS_PER_ROW * ROW_HEIGHT;
   }

   public static int rowsFor(int slots) {
      return (slots + HEARTS_PER_ROW - 1) / HEARTS_PER_ROW;
   }

   private static ResourceLocation texture(String name) {
      return ResourceLocation.fromNamespaceAndPath("loz_hearts", "textures/screens/" + name + ".png");
   }

   /**
    * Slot layout for the health bar, left to right: containers (with fat armor drawn over them), fat containers past
    * the health ones, broken hearts, shield, absorption, ethereal hearts.
    * All values are in quarters (1 point = 1 quarter heart).
    */
   private record HealthLayout(
      boolean stacked,
      int health,
      int containers,
      int lifeShardAura,
      boolean chilled,
      int frozen,
      int fat,
      int fatSlots,
      int broken,
      int brokenSlots,
      int shield,
      int shieldSlots,
      int absorption,
      int absorptionSlots,
      int absorptionCapacitySlots,
      int ethereal,
      int etherealSlots
   ) {
      static HealthLayout of(Player player, boolean stacked) {
         // floor keeps the original rule: a quarter is only shown once that whole point of health is there
         int health = (int)Math.floor(player.getHealth());
         int absorption = Math.round(player.getAbsorptionAmount());
         int containers = containerCount(player.getMaxHealth());
         // Silver aura: as many points as Life Shards add, but only over health you still have.
         int lifeShardAura = AETHER_LOADED && ZeldaRenderConfigConfiguration.AETHER_SILVER_HEARTS.get()
            ? Math.min(AetherCompat.lifeShardHealth(player), health)
            : 0;
         boolean eidolon = EIDOLON_LOADED && ZeldaRenderConfigConfiguration.EIDOLON_HEARTS.get();
         boolean chilled = eidolon && EidolonCompat.isChilled(player);
         int ethereal = eidolon ? EidolonCompat.etherealHealth(player) : 0;
         int etherealSlots = eidolon ? Math.min(slotsFor(EidolonCompat.maxEtherealHealth(player)), MAX_SLOTS) : 0;
         int frozen = COLD_SWEAT_LOADED && ZeldaRenderConfigConfiguration.COLD_SWEAT_HEARTS.get() ? ColdSweatCompat.frozenHealth(player) : 0;
         int fat = 0;
         int fatSlots = 0;
         if (OVEREATING_LOADED && OvereatingCompat.enabled()) {
            fat = OvereatingCompat.fatArmor(player);
            fatSlots = Math.min(slotsFor(OvereatingCompat.maxFatArmor(player)), MAX_SLOTS);
         }

         int broken = 0;
         int shield = 0;
         if (LSO_LOADED && ZeldaRenderConfigConfiguration.LSO_HEALTH_HEARTS.get() && LegendarySurvivalCompat.healthOverhaulEnabled()) {
            broken = LegendarySurvivalCompat.brokenHealth(player);
            shield = LegendarySurvivalCompat.shieldHealth(player);
         }

         if (stacked) {
            containers = Math.min(HEARTS_PER_ROW, containers);
         }

         int brokenSlots = Math.min(slotsFor(broken), MAX_SLOTS);
         int shieldSlots = Math.min(slotsFor(shield), MAX_SLOTS);
         int absorptionSlots = slotsFor(absorption);
         int absorptionCapacitySlots = absorptionSlots;
         if (stacked) {
            // Absorption gets the rest of the two-row block, like Overflowing Bars; past that, the rest of its row.
            int start = Math.max(containers, fatSlots) + brokenSlots + shieldSlots;
            absorptionCapacitySlots = start < STACKED_HEALTH_SLOTS ? STACKED_HEALTH_SLOTS - start : HEARTS_PER_ROW - start % HEARTS_PER_ROW;
            absorptionSlots = Math.min(absorptionSlots, absorptionCapacitySlots);
         } else if (Math.max(containers, fatSlots) + brokenSlots + shieldSlots + absorptionSlots + etherealSlots > MAX_SLOTS) {
            return null;
         }

         return new HealthLayout(
            stacked,
            health,
            containers,
            lifeShardAura,
            chilled,
            frozen,
            fat,
            fatSlots,
            broken,
            brokenSlots,
            shield,
            shieldSlots,
            absorption,
            absorptionSlots,
            absorptionCapacitySlots,
            ethereal,
            etherealSlots
         );
      }

      int brokenStart() {
         return Math.max(this.containers, this.fatSlots);
      }

      int shieldStart() {
         return this.brokenStart() + this.brokenSlots;
      }

      int absorptionStart() {
         return this.shieldStart() + this.shieldSlots;
      }

      int etherealStart() {
         return this.absorptionStart() + this.absorptionSlots;
      }

      int totalSlots() {
         return this.etherealStart() + this.etherealSlots;
      }
   }

   private static HeartSet shardFramesFor(HeartSet hearts) {
      if (hearts == FROZEN || hearts == HARDCORE_FROZEN) {
         return SHARD_FROZEN;
      } else if (hearts == WITHERED || hearts == HARDCORE_WITHERED || hearts == MALICE || hearts == HARDCORE_MALICE) {
         return SHARD_WITHERED;
      } else if (hearts == POISONED || hearts == HARDCORE_POISONED) {
         return SHARD_POISONED;
      } else {
         return SHARD;
      }
   }

   private record ModdedHearts(BooleanSupplier enabled, HeartSet normal, HeartSet hardcore) {
   }

   private record NormalHeartsOverride(BooleanSupplier enabled, Predicate<Player> applies, HeartSet normal, HeartSet hardcore) {
   }

   /**
    * Overeating Plus fat armor for one heart type: the fat icons drawn over the hearts (partials see-through, so the
    * heart shows where the fat runs out) and the empty fat container used past the health hearts.
    * Textures are fat + type + fullheart / threequarterheart / halfheart / quarterheart / emptyheart.
    */
   public record FatHearts(HeartSet hearts, ResourceLocation empty) {
      public static FatHearts of(String type) {
         return new FatHearts(
            HeartSet.overlayOnly(
               "fat" + type + "fullheart", "fat" + type + "threequarterheart", "fat" + type + "halfheart", "fat" + type + "quarterheart"
            ),
            texture("fat" + type + "emptyheart")
         );
      }
   }

   public record HeartSet(ResourceLocation full, ResourceLocation threeQuarter, ResourceLocation half, ResourceLocation quarter, ResourceLocation[] overlays) {
      public static HeartSet of(String full, String threeQuarter, String half, String quarter) {
         return new HeartSet(
            texture(full),
            texture(threeQuarter),
            texture(half),
            texture(quarter),
            new ResourceLocation[]{texture("overlay/" + quarter), texture("overlay/" + half), texture("overlay/" + threeQuarter)}
         );
      }

      /** Frame overlays that live entirely in overlay/, named prefix + fullheart / threequarterheart / halfheart / quarterheart. */
      public static HeartSet frames(String prefix) {
         return overlayOnly(
            "overlay/" + prefix + "fullheart", prefix + "threequarterheart", prefix + "halfheart", prefix + "quarterheart"
         );
      }

      /** Armor icons: prefix + full / three_quarter / half / quarter, with see-through partials in overlay/. */
      public static HeartSet armor(String prefix) {
         return new HeartSet(
            texture(prefix + "full"),
            texture(prefix + "three_quarter"),
            texture(prefix + "half"),
            texture(prefix + "quarter"),
            new ResourceLocation[]{texture("overlay/" + prefix + "quarter"), texture("overlay/" + prefix + "half"), texture("overlay/" + prefix + "three_quarter")}
         );
      }

      public static HeartSet overlayOnly(String full, String threeQuarter, String half, String quarter) {
         ResourceLocation[] overlays = {texture("overlay/" + quarter), texture("overlay/" + half), texture("overlay/" + threeQuarter)};
         return new HeartSet(texture(full), overlays[2], overlays[1], overlays[0], overlays);
      }

      public ResourceLocation forQuarters(int quarters) {
         return switch (quarters) {
            case 1 -> this.quarter;
            case 2 -> this.half;
            case 3 -> this.threeQuarter;
            default -> this.full;
         };
      }

      /** Same as forQuarters, but partial icons have a transparent empty part. */
      public ResourceLocation overlayForQuarters(int quarters) {
         return quarters >= 4 ? this.full : this.overlays[Math.max(1, quarters) - 1];
      }
   }
}
