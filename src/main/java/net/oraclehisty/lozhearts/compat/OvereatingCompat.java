package net.oraclehisty.lozhearts.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.overatingplus.attachment.OversaturationAttachments;
import com.overatingplus.attachment.OversaturationData;
import com.overatingplus.client.OversaturationHudLayers;
import com.overatingplus.logic.OversaturationLogic;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.oraclehisty.lozhearts.LozHeartsMod;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay.HeartSet;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Reads Overeating Plus fat armor and draws it with Overeating's own fat heart sprites. Fat armor is drawn over the
 * health hearts from the left, and only runs past them when its capacity is bigger (OversaturationHudLayers /
 * HudHeartLayout). Only call into this class when Overeating Plus is loaded.
 */
public final class OvereatingCompat {
   // Overeating's fat heart sprites, read from its installed jar at runtime (it is All Rights Reserved, so nothing of
   // it ships with Zelda Hearts; resource packs that retexture it apply here too)
   private static final ResourceLocation FAT_HEART = overeatingHeart("fh_full");
   private static final ResourceLocation FAT_HEART_HARDCORE = overeatingHeart("fh_hardcore_full");
   /** Empty fat containers past the health hearts: Overeating's own. */
   public static final ResourceLocation FAT_CONTAINER = overeatingHeart("fh_container");
   public static final ResourceLocation FAT_CONTAINER_HARDCORE = overeatingHeart("fh_container_hardcore");
   // Zelda heart pieces, used to cut Overeating's fat heart into quarters the same way
   private static final String[] ZELDA_PIECES = {"quarterheart", "halfheart", "threequarterheart", "fullheart"};
   private static final ResourceLocation[] FAILED = new ResourceLocation[0];
   // Built fat icons, [quarter, half, three quarter, full] per heart look; tinted and plain (Overeating's orange) apart
   private static final Map<HeartSet, ResourceLocation[]> TINTED_ICONS = new IdentityHashMap<>();
   private static final Map<HeartSet, ResourceLocation[]> PLAIN_ICONS = new IdentityHashMap<>();
   private static final Map<HeartSet, ResourceLocation[]> TINTED_HARDCORE_ICONS = new IdentityHashMap<>();
   private static final Map<HeartSet, ResourceLocation[]> PLAIN_HARDCORE_ICONS = new IdentityHashMap<>();
   // Aether Life Shard outlines fitted to the fat heart, per outline set: [aura quarters - 1][fat quarters - 1]
   private static final Map<HeartSet, ResourceLocation[][]> FAT_AURA_ICONS = new IdentityHashMap<>();
   private static final ResourceLocation[][] FAILED_AURA = new ResourceLocation[0][];
   // Which quarter (1-4) each pixel of a heart icon belongs to, from the Zelda heart pieces
   private static int[][] quarterOfPixel;

   private OvereatingCompat() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderGuiLayerEvent.Pre.class, OvereatingCompat::onRenderGuiLayer);
   }

   public static boolean enabled() {
      return FourWayHealthBarOverlay.isActive() && ZeldaRenderConfigConfiguration.OVEREATING_FAT_HEARTS.get();
   }

   /** Fat armor in points (quarter hearts), rounded up so a sliver is still visible. */
   public static int fatArmor(Player player) {
      return Math.max(0, (int)Math.ceil(OversaturationAttachments.get(player).getFatArmor()));
   }

   /** Fat armor capacity in points; this many quarters get a fat slot. */
   public static int maxFatArmor(Player player) {
      OversaturationData data = OversaturationAttachments.get(player);
      int stack = OversaturationLogic.getLevel(data.getPoints());
      return Math.max(0, (int)Math.ceil(OversaturationLogic.getMaxFatArmorHp(stack)));
   }

   public static ResourceLocation fatContainer(boolean hardcore) {
      return hardcore ? FAT_CONTAINER_HARDCORE : FAT_CONTAINER;
   }

   /**
    * Overeating's fat heart cut to `quarters` (1-4), coloured like the heart it covers: Overeating's shading stays and
    * its colours become that heart's main colour. `tint` false keeps Overeating's own orange (over normal hearts).
    * Built once per heart look. Returns null if Overeating's sprites can't be read (logged once).
    */
   public static ResourceLocation fatIcon(HeartSet covered, boolean tint, boolean hardcore, int quarters) {
      Map<HeartSet, ResourceLocation[]> cache = hardcore
         ? (tint ? TINTED_HARDCORE_ICONS : PLAIN_HARDCORE_ICONS)
         : (tint ? TINTED_ICONS : PLAIN_ICONS);
      ResourceLocation[] icons = cache.computeIfAbsent(covered, set -> buildIcons(set, tint, hardcore));
      return icons == FAILED ? null : icons[Math.max(1, Math.min(4, quarters)) - 1];
   }

   private static ResourceLocation[] buildIcons(HeartSet covered, boolean tint, boolean hardcore) {
      Minecraft mc = Minecraft.getInstance();
      try (NativeImage fat = fatSprite(mc, hardcore)) {
         int[][] quarters = quarterOfPixel(mc, fat.getWidth(), fat.getHeight());
         int[] colour = tint ? mainColour(mc, covered.full()) : null;
         String key = (hardcore ? "hardcore_" : "") + (tint ? "tinted/" : "plain/")
            + covered.full().getPath().replace("textures/screens/", "").replace(".png", "");
         ResourceLocation[] icons = new ResourceLocation[4];
         for (int quarter = 1; quarter <= 4; quarter++) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(LozHeartsMod.MODID, "dynamic/fat/" + key + "/" + quarter);
            mc.getTextureManager().register(id, new DynamicTexture(buildIcon(fat, quarters, quarter, colour)));
            icons[quarter - 1] = id;
         }

         return icons;
      } catch (IOException | RuntimeException e) {
         LozHeartsMod.LOGGER.warn("Couldn't build Overeating fat heart icons for {}", covered.full(), e);
         return FAILED;
      }
   }

   /**
    * The Aether Life Shard outline for a slot that also has fat armor: where the fat covers the heart, the outline
    * follows Overeating's plumper fat heart (the ring of pixels just inside its outline); elsewhere it is the normal
    * outline. `aura` and `fat` are how many quarters (1-4) of the slot each covers. Colours are taken from the normal
    * outline set position by position, so the silver and its poison / wither / frost tints carry over.
    * Only used when both The Aether and Overeating Plus are loaded. Returns null if a sprite can't be read.
    */
   public static ResourceLocation fatAuraIcon(HeartSet outlines, int aura, int fat) {
      ResourceLocation[][] icons = FAT_AURA_ICONS.computeIfAbsent(outlines, OvereatingCompat::buildAuraIcons);
      return icons == FAILED_AURA ? null : icons[Math.max(1, Math.min(4, aura)) - 1][Math.max(1, Math.min(4, fat)) - 1];
   }

   private static ResourceLocation[][] buildAuraIcons(HeartSet outlines) {
      Minecraft mc = Minecraft.getInstance();
      try (NativeImage fat = readImage(mc, FAT_HEART); NativeImage palette = readImage(mc, outlines.full())) {
         int width = fat.getWidth();
         int height = fat.getHeight();
         int[][] quarters = quarterOfPixel(mc, width, height);
         String key = outlines.full().getPath().replace("textures/screens/", "").replace(".png", "");
         ResourceLocation[][] icons = new ResourceLocation[4][4];
         for (int aura = 1; aura <= 4; aura++) {
            try (NativeImage normal = readImage(mc, outlines.forQuarters(aura))) {
               for (int fatQuarters = 1; fatQuarters <= 4; fatQuarters++) {
                  NativeImage icon = new NativeImage(width, height, true);
                  for (int y = 0; y < height; y++) {
                     for (int x = 0; x < width; x++) {
                        int quarter = quarters[x][y];
                        int pixel = 0;
                        if (quarter <= aura) {
                           if (quarter <= fatQuarters) {
                              pixel = isFatRing(fat, x, y) ? nearestColour(palette, x, y) : 0;
                           } else if (x < normal.getWidth() && y < normal.getHeight()) {
                              pixel = normal.getPixelRGBA(x, y);
                           }
                        }

                        icon.setPixelRGBA(x, y, pixel);
                     }
                  }

                  ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                     LozHeartsMod.MODID, "dynamic/fat_aura/" + key + "/" + aura + "_" + fatQuarters
                  );
                  mc.getTextureManager().register(id, new DynamicTexture(icon));
                  icons[aura - 1][fatQuarters - 1] = id;
               }
            }
         }

         return icons;
      } catch (IOException | RuntimeException e) {
         LozHeartsMod.LOGGER.warn("Couldn't build fat heart Life Shard outlines for {}", outlines.full(), e);
         return FAILED_AURA;
      }
   }

   /** A coloured pixel of the fat heart next to its outline (or its edge): the ring the Life Shard outline follows. */
   private static boolean isFatRing(NativeImage fat, int x, int y) {
      if (!isFilled(fat.getPixelRGBA(x, y))) {
         return false;
      }

      for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         int nx = x + step[0];
         int ny = y + step[1];
         if (nx < 0 || ny < 0 || nx >= fat.getWidth() || ny >= fat.getHeight() || !isFilled(fat.getPixelRGBA(nx, ny))) {
            return true;
         }
      }

      return false;
   }

   /** The colour of the nearest drawn pixel of the normal outline, so shading and status tints carry over. */
   private static int nearestColour(NativeImage outline, int x, int y) {
      int best = 0;
      int bestDistance = Integer.MAX_VALUE;
      for (int oy = 0; oy < outline.getHeight(); oy++) {
         for (int ox = 0; ox < outline.getWidth(); ox++) {
            int pixel = outline.getPixelRGBA(ox, oy);
            int distance = Math.abs(ox - x) + Math.abs(oy - y);
            if (FastColor.ABGR32.alpha(pixel) != 0 && distance < bestDistance) {
               best = pixel;
               bestDistance = distance;
            }
         }
      }

      return best;
   }

   /** The fat sprite; in hardcore, Overeating's hardcore fat heart over the outline of its full one (it has none). */
   private static NativeImage fatSprite(Minecraft mc, boolean hardcore) throws IOException {
      NativeImage fat = readImage(mc, FAT_HEART);
      if (!hardcore) {
         return fat;
      }

      try (NativeImage marks = readImage(mc, FAT_HEART_HARDCORE)) {
         for (int y = 0; y < Math.min(fat.getHeight(), marks.getHeight()); y++) {
            for (int x = 0; x < Math.min(fat.getWidth(), marks.getWidth()); x++) {
               int pixel = marks.getPixelRGBA(x, y);
               if (FastColor.ABGR32.alpha(pixel) != 0) {
                  fat.setPixelRGBA(x, y, pixel);
               }
            }
         }
      }

      return fat;
   }

   /** The pixels of the fat sprite in quarters 1..`quarter`, recoloured toward `colour` if given. */
   private static NativeImage buildIcon(NativeImage fat, int[][] quarterOfPixel, int quarter, int[] colour) {
      int width = fat.getWidth();
      int height = fat.getHeight();
      float reference = colour != null ? mainLuminance(fat) : 1.0F;
      NativeImage icon = new NativeImage(width, height, true);
      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            int pixel = fat.getPixelRGBA(x, y);
            int alpha = FastColor.ABGR32.alpha(pixel);
            if (alpha == 0 || quarterOfPixel[x][y] > quarter) {
               icon.setPixelRGBA(x, y, 0);
               continue;
            }

            int red = FastColor.ABGR32.red(pixel);
            int green = FastColor.ABGR32.green(pixel);
            int blue = FastColor.ABGR32.blue(pixel);
            boolean outline = red == 0 && green == 0 && blue == 0;
            if (colour != null && !outline) {
               // Overeating's shading (brightness relative to its main fat colour) on the covered heart's colour
               float shade = luminance(red, green, blue) / reference;
               red = Math.min(255, Math.round(colour[0] * shade));
               green = Math.min(255, Math.round(colour[1] * shade));
               blue = Math.min(255, Math.round(colour[2] * shade));
            }

            icon.setPixelRGBA(x, y, FastColor.ABGR32.color(alpha, blue, green, red));
         }
      }

      return icon;
   }

   /**
    * Which quarter (1-4) each pixel belongs to, following the Zelda heart pieces (quarter, half, three quarter, full).
    * Overeating's fat heart is plumper than a Zelda heart, so pixels outside the Zelda heart take the nearest one's.
    */
   private static int[][] quarterOfPixel(Minecraft mc, int width, int height) throws IOException {
      if (quarterOfPixel != null && quarterOfPixel.length == width && quarterOfPixel[0].length == height) {
         return quarterOfPixel;
      }

      int[][] quarters = new int[width][height];
      ArrayDeque<int[]> queue = new ArrayDeque<>();
      for (int piece = ZELDA_PIECES.length; piece >= 1; piece--) {
         try (NativeImage mask = readImage(mc, ResourceLocation.fromNamespaceAndPath(
            LozHeartsMod.MODID, "textures/screens/" + ZELDA_PIECES[piece - 1] + ".png"
         ))) {
            for (int y = 0; y < Math.min(height, mask.getHeight()); y++) {
               for (int x = 0; x < Math.min(width, mask.getWidth()); x++) {
                  if (isFilled(mask.getPixelRGBA(x, y))) {
                     quarters[x][y] = piece;
                  }
               }
            }
         }
      }

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            if (quarters[x][y] != 0) {
               queue.add(new int[]{x, y});
            }
         }
      }

      // spread to the rest of the icon, nearest first
      while (!queue.isEmpty()) {
         int[] at = queue.poll();
         for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int x = at[0] + step[0];
            int y = at[1] + step[1];
            if (x >= 0 && y >= 0 && x < width && y < height && quarters[x][y] == 0) {
               quarters[x][y] = quarters[at[0]][at[1]];
               queue.add(new int[]{x, y});
            }
         }
      }

      quarterOfPixel = quarters;
      return quarters;
   }

   /** A Zelda heart pixel that's part of the heart's filling (not transparent, outline or the dark empty part). */
   private static boolean isFilled(int pixel) {
      int red = FastColor.ABGR32.red(pixel);
      int green = FastColor.ABGR32.green(pixel);
      int blue = FastColor.ABGR32.blue(pixel);
      boolean outline = red == 0 && green == 0 && blue == 0;
      boolean emptyFill = red == green && green == blue && red >= 30 && red <= 40;
      return FastColor.ABGR32.alpha(pixel) != 0 && !outline && !emptyFill;
   }

   /** Most common colour inside a heart texture's outline: what fat over that heart is coloured with. */
   private static int[] mainColour(Minecraft mc, ResourceLocation heart) throws IOException {
      try (NativeImage image = readImage(mc, heart)) {
         int pixel = mostCommonColour(image);
         return new int[]{FastColor.ABGR32.red(pixel), FastColor.ABGR32.green(pixel), FastColor.ABGR32.blue(pixel)};
      }
   }

   /** Brightness of the fat sprite's main colour, the reference its shading is measured against. */
   private static float mainLuminance(NativeImage fat) {
      int pixel = mostCommonColour(fat);
      return Math.max(1.0F, luminance(FastColor.ABGR32.red(pixel), FastColor.ABGR32.green(pixel), FastColor.ABGR32.blue(pixel)));
   }

   private static int mostCommonColour(NativeImage image) {
      Map<Integer, Integer> counts = new HashMap<>();
      for (int y = 0; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int pixel = image.getPixelRGBA(x, y);
            if (isFilled(pixel)) {
               counts.merge(pixel, 1, Integer::sum);
            }
         }
      }

      return counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0xFFFFFFFF);
   }

   private static float luminance(int red, int green, int blue) {
      return 0.299F * red + 0.587F * green + 0.114F * blue;
   }

   private static NativeImage readImage(Minecraft mc, ResourceLocation texture) throws IOException {
      try (InputStream stream = mc.getResourceManager().open(texture)) {
         return NativeImage.read(stream);
      }
   }

   private static ResourceLocation overeatingHeart(String name) {
      return ResourceLocation.fromNamespaceAndPath("overatingplus", "textures/gui/heart/" + name + ".png");
   }

   /**
    * Overeating pushes the vanilla armor and air layers up to clear room for fat hearts it measures in vanilla's 2 point
    * hearts. The Zelda bar already reserves that room through Gui.leftHeight, so undo the push. Runs after Overeating's
    * own listener, inside the pose it pushed (and pops again in its Post listener).
    */
   private static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
      if (!enabled() || !(VanillaGuiLayers.ARMOR_LEVEL.equals(event.getName()) || VanillaGuiLayers.AIR_LEVEL.equals(event.getName()))) {
         return;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         int offset = OversaturationHudLayers.computeVanillaHudOffset(player);
         if (offset > 0) {
            event.getGuiGraphics().pose().translate(0.0F, offset, 0.0F);
         }
      }
   }
}
