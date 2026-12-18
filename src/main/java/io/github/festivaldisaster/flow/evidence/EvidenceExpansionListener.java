package io.github.festivaldisaster.flow.evidence;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Adds rewards and publication handling for the manor's puppet/candy/lantern/fortune
 * stations. It writes into the same GameManager evidence list as the legacy listener.
 */
public final class EvidenceExpansionListener implements Listener {
    private static final String PREFIX = "§6[축제 증거] §f";
    private static final String PUBLISH_BROADCAST = "§b새로운 현장 증거가 사건 게시판에 등록되었습니다.";

    private final JavaPlugin owner;
    private final Object gameManager;
    private final Map<String, EvidenceClueSpec> cluesByStation = new LinkedHashMap<>();
    private final Map<String, EvidenceClueSpec> cluesByItem = new HashMap<>();
    private final EvidenceRoundLedger roundLedger = new EvidenceRoundLedger();
    private final Map<UUID, Long> inventoryWarningTicks = new HashMap<>();

    private Method stateMethod;
    private Method participantsMethod;
    private Method missionMethod;
    private Method participantMethod;
    private Method addEvidenceMethod;
    private Method broadcastMethod;
    private Field completedMissionsField;
    private String lastState;
    private long pollCounter;

    private EvidenceExpansionListener(JavaPlugin owner, Object gameManager) {
        this.owner = owner;
        this.gameManager = gameManager;
        loadClues();
    }

    public static void registerIfAvailable(JavaPlugin owner) {
        if (!owner.getConfig().getBoolean("evidence-expansion.enabled", true)) {
            owner.getLogger().info("Supplemental evidence clues are disabled in config.yml.");
            return;
        }
        Plugin legacy = Bukkit.getPluginManager().getPlugin("FestivalDisaster");
        if (legacy == null || !legacy.isEnabled()) {
            owner.getLogger().warning("FestivalDisaster is not enabled; supplemental clue rewards are unavailable.");
            return;
        }
        try {
            Object manager = legacy.getClass().getMethod("getGameManager").invoke(legacy);
            if (manager == null) {
                owner.getLogger().warning("FestivalDisaster returned no GameManager; supplemental clue rewards are unavailable.");
                return;
            }
            EvidenceExpansionListener listener = new EvidenceExpansionListener(owner, manager);
            if (!listener.bindLegacyApi()) {
                owner.getLogger().warning("FestivalDisaster evidence API could not be bound; supplemental clue rewards are disabled.");
                return;
            }
            Bukkit.getPluginManager().registerEvents(listener, owner);
            Bukkit.getScheduler().runTaskTimer(owner, listener::tick, 1L, 20L);
            owner.getLogger().info("Supplemental evidence enabled for stations: " + String.join(", ", listener.cluesByStation.keySet()));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Could not initialize supplemental evidence integration.", ex);
        }
    }

    private void loadClues() {
        for (EvidenceClueSpec defaults : EvidenceClueCatalog.defaults()) {
            String base = "evidence-expansion.stations." + defaults.station() + ".";
            EvidenceClueSpec configured = new EvidenceClueSpec(
                    defaults.station(),
                    owner.getConfig().getString(base + "material", defaults.material()),
                    owner.getConfig().getInt(base + "custom-model-data", defaults.customModelData()),
                    defaults.key(),
                    owner.getConfig().getString(base + "item-name", defaults.itemName()),
                    owner.getConfig().getString(base + "short-description", defaults.shortDescription()),
                    owner.getConfig().getString(base + "zone", defaults.zone()),
                    owner.getConfig().getString(base + "description", defaults.evidenceDescription())
            );
            Material material = Material.matchMaterial(configured.material());
            if (material == null) {
                owner.getLogger().warning("Unknown material for station " + configured.station() + ": " + configured.material());
                continue;
            }
            String itemKey = material.name() + ":" + configured.customModelData();
            if (cluesByItem.containsKey(itemKey)) {
                owner.getLogger().warning("Duplicate supplemental clue item mapping skipped: " + itemKey);
                continue;
            }
            cluesByStation.put(configured.station(), configured);
            cluesByItem.put(itemKey, configured);
        }
    }

    private boolean bindLegacyApi() {
        try {
            Class<?> type = gameManager.getClass();
            stateMethod = type.getMethod("getState");
            participantsMethod = type.getMethod("getParticipants");
            missionMethod = type.getMethod("getMission", UUID.class);
            participantMethod = type.getMethod("isParticipant", UUID.class);
            addEvidenceMethod = type.getDeclaredMethod("addEvidence", String.class, String.class, boolean.class);
            addEvidenceMethod.setAccessible(true);
            broadcastMethod = type.getMethod("broadcast", String.class);
            completedMissionsField = type.getDeclaredField("completedMissions");
            completedMissionsField.setAccessible(true);
            lastState = readState();
            return !cluesByStation.isEmpty();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "FestivalDisaster 0.9.8 evidence integration signature changed.", ex);
            return false;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMissionGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !isParticipant(player.getUniqueId())) return;
        // The legacy mission click handler updates completedMissions on the same event.
        Bukkit.getScheduler().runTaskLater(owner, () -> rewardIfMissionWasCompleted(player), 2L);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPublishSupplementalEvidence(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!isParticipant(player.getUniqueId())) return;
        ItemStack item = event.getItem();
        EvidenceClueSpec clue = clueFor(item);
        if (clue == null) return;

        event.setCancelled(true);
        refreshRoundTracking();
        String state = readState();
        if (!"ACTIVE".equalsIgnoreCase(state) && !"MEETING".equalsIgnoreCase(state)) {
            player.sendMessage(PREFIX + "게임 진행 중에만 증거를 공개할 수 있습니다.");
            return;
        }
        if (!roundLedger.canPublish(clue.key())) {
            player.sendMessage(PREFIX + "같은 종류의 증거가 이미 게시되었습니다.");
            return;
        }

        try {
            addEvidenceMethod.invoke(gameManager, clue.zone(), clue.evidenceDescription(), false);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Could not publish supplemental clue " + clue.key(), ex);
            player.sendMessage(PREFIX + "§c증거 게시판 연결에 실패했습니다. 아이템은 유지됩니다.");
            return;
        }

        if (!roundLedger.markPublished(clue.key())) {
            player.sendMessage(PREFIX + "같은 종류의 증거가 이미 게시되었습니다.");
            return;
        }
        consumeOne(player, item);
        player.sendMessage(PREFIX + "§a증거가 게시판에 공개되었습니다: §e" + clue.itemName());
        player.sendMessage(PREFIX + "§7공개자는 다른 플레이어에게 표시되지 않습니다.");
        try {
            broadcastMethod.invoke(gameManager, PUBLISH_BROADCAST);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            // Evidence is already committed and consumed; do not misreport it as a failed publish.
            owner.getLogger().log(Level.WARNING, "Evidence was published but legacy broadcast failed for " + clue.key(), ex);
        }
    }

    private void tick() {
        pollCounter++;
        refreshRoundTracking();
        String state = readState();
        if (!"ACTIVE".equalsIgnoreCase(state) && !"MEETING".equalsIgnoreCase(state)) return;

        for (Object value : readParticipants()) {
            if (!(value instanceof UUID uuid)) continue;
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) rewardIfMissionWasCompleted(player);
        }
    }

    private void refreshRoundTracking() {
        String state = readState();
        if (state == null) return;
        boolean enteringRoleReveal = "ROLE_REVEAL".equalsIgnoreCase(state)
                && (lastState == null || !"ROLE_REVEAL".equalsIgnoreCase(lastState));
        if ("WAITING".equalsIgnoreCase(state) || "ENDED".equalsIgnoreCase(state) || enteringRoleReveal) {
            roundLedger.reset();
            inventoryWarningTicks.clear();
        }
        lastState = state;
    }

    private void rewardIfMissionWasCompleted(Player player) {
        UUID uuid = player.getUniqueId();
        if (!isParticipant(uuid)) return;
        String state = readState();
        if (!"ACTIVE".equalsIgnoreCase(state) && !"MEETING".equalsIgnoreCase(state)) return;

        try {
            Object mission = missionMethod.invoke(gameManager, uuid);
            if (mission == null) return;
            String station = String.valueOf(mission.getClass().getMethod("station").invoke(mission));
            EvidenceClueSpec clue = cluesByStation.get(station);
            if (clue == null || !isMissionCompleted(uuid)) return;
            if (!roundLedger.claimReward(clue.station(), uuid)) return;

            Material material = Material.matchMaterial(clue.material());
            if (material == null) return;
            ItemStack fragment = new ItemStack(material);
            ItemMeta meta = fragment.getItemMeta();
            if (meta == null) return;
            meta.setDisplayName("§6" + clue.itemName());
            meta.setLore(List.of(
                    "§7축제 사건 현장 증거",
                    "§7" + clue.shortDescription(),
                    "§e메인 손에 들고 우클릭하면 공개됩니다."
            ));
            meta.setCustomModelData(clue.customModelData());
            fragment.setItemMeta(meta);

            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(fragment);
            if (!leftovers.isEmpty()) {
                long previous = inventoryWarningTicks.getOrDefault(uuid, Long.MIN_VALUE / 2);
                if (pollCounter - previous >= 5L) {
                    player.sendMessage(PREFIX + "§c인벤토리가 가득 차 증거를 받지 못했습니다. 공간을 비워 주세요.");
                    inventoryWarningTicks.put(uuid, pollCounter);
                }
                return;
            }

            roundLedger.markRewarded(clue.station(), uuid);
            player.sendMessage(PREFIX + "§a임무 증거 획득: §e" + clue.itemName());
            player.sendMessage(PREFIX + "§7이 증거를 공개할 시점은 직접 판단하세요.");
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Could not reward supplemental evidence for " + uuid, ex);
        }
    }

    private boolean isMissionCompleted(UUID uuid) throws IllegalAccessException {
        Object value = completedMissionsField.get(gameManager);
        return value instanceof Set<?> completed && completed.contains(uuid);
    }

    private EvidenceClueSpec clueFor(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasCustomModelData()) return null;
        return cluesByItem.get(item.getType().name() + ":" + meta.getCustomModelData());
    }

    private void consumeOne(Player player, ItemStack item) {
        if (item.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItemInMainHand(item);
        }
    }

    private String readState() {
        try {
            Object state = stateMethod.invoke(gameManager);
            return state == null ? null : state.toString();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Cannot read legacy Mafia state.", ex);
            return null;
        }
    }

    private Collection<?> readParticipants() {
        try {
            Object value = participantsMethod.invoke(gameManager);
            return value instanceof Collection<?> collection ? collection : List.of();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Cannot read legacy Mafia participants.", ex);
            return List.of();
        }
    }

    private boolean isParticipant(UUID uuid) {
        try {
            return Boolean.TRUE.equals(participantMethod.invoke(gameManager, uuid));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            owner.getLogger().log(Level.WARNING, "Cannot check legacy Mafia participant.", ex);
            return false;
        }
    }
}
