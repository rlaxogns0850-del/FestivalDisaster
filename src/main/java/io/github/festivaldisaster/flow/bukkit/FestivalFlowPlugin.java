package io.github.festivaldisaster.flow.bukkit;

import io.github.festivaldisaster.flow.core.FlowMode;
import io.github.festivaldisaster.flow.core.FlowSession;
import io.github.festivaldisaster.flow.core.FlowStage;
import io.github.festivaldisaster.flow.core.TransitionDecision;
import io.github.festivaldisaster.flow.evidence.EvidenceExpansionListener;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Non-invasive controller for the supplied FestivalDisaster/FestivalChaseMode plugins.
 * It intentionally owns only /festivalflow and does not replace /festival or /hub.
 */
public final class FestivalFlowPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private static final String MENU_TITLE = "§8축제 게임 선택";

    private final FlowSession session = new FlowSession();
    private final Set<UUID> mafiaPlayerSnapshot = new LinkedHashSet<>();

    private UUID hostId;
    private boolean manualMafiaStopRequested;
    private boolean mafiaStartObserved;
    private boolean chaseStartObserved;
    private boolean mafiaEndHandled;
    private boolean chaseEndHandled;
    private int mafiaStartWaitTicks;
    private int chaseStartWaitTicks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getCommand("festivalflow") == null) {
            getLogger().severe("plugin.yml is missing /festivalflow; disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("festivalflow").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
        EvidenceExpansionListener.registerIfAvailable(this);
        getLogger().info("FestivalFlow enabled. Legacy game plugins are controlled through their existing commands/API.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("이 명령어는 게임 안에서 OP 플레이어가 실행해야 합니다.");
            return true;
        }
        if (!player.isOp()) {
            player.sendMessage("§c기존 게임 플러그인의 시작 명령이 OP를 요구하므로 OP 플레이어만 사용할 수 있습니다.");
            return true;
        }

        String sub = args.length == 0 ? "menu" : args[0].toLowerCase();
        switch (sub) {
            case "menu" -> openMenu(player);
            case "status" -> showStatus(player);
            case "stop" -> stopCurrentFlow(player);
            case "start" -> {
                if (args.length < 2) {
                    player.sendMessage("§e사용법: /festivalflow start <mafia|chase|both>");
                } else {
                    FlowMode mode = parseMode(args[1]);
                    if (mode == null) {
                        player.sendMessage("§c모드: mafia, chase, both 중 하나를 입력하세요.");
                    } else {
                        startSelectedMode(player, mode);
                    }
                }
            }
            default -> player.sendMessage("§e/festivalflow menu | start <mafia|chase|both> | status | stop");
        }
        return true;
    }

    private FlowMode parseMode(String raw) {
        return switch (raw.toLowerCase()) {
            case "mafia", "disaster", "추리", "마피아" -> FlowMode.MAFIA_ONLY;
            case "chase", "추격전" -> FlowMode.CHASE_ONLY;
            case "both", "chain", "all", "연속" -> FlowMode.MAFIA_THEN_CHASE;
            default -> null;
        };
    }

    private void openMenu(Player player) {
        Inventory menu = Bukkit.createInventory(null, 9, MENU_TITLE);
        menu.setItem(2, menuItem(Material.SPYGLASS, 5104, "§6마피아 / 추리만", List.of("§7기존 FestivalDisaster 게임을 시작합니다.", "§e클릭하여 참가자를 모으고 시작")));
        menu.setItem(4, menuItem(Material.CLOCK, 5101, "§b추격전만", List.of("§7기존 FestivalChaseMode 게임을 시작합니다.", "§e클릭하여 참가자를 모으고 시작")));
        menu.setItem(6, menuItem(Material.GOLDEN_HOE, 5108, "§d마피아 → 추격전", List.of("§7마피아 게임이 정상 종료되면", "§7같은 참가자를 추격전으로 이동합니다.", "§e클릭하여 연속 모드 시작")));
        player.openInventory(menu);
    }

    private ItemStack menuItem(Material material, int customModelData, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMenuClick(InventoryClickEvent event) {
        if (!MENU_TITLE.equals(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || event.getClickedInventory() == null
                || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        if (!player.isOp()) {
            player.closeInventory();
            player.sendMessage("§c모드 선택은 OP만 할 수 있습니다.");
            return;
        }
        FlowMode selected = switch (event.getRawSlot()) {
            case 2 -> FlowMode.MAFIA_ONLY;
            case 4 -> FlowMode.CHASE_ONLY;
            case 6 -> FlowMode.MAFIA_THEN_CHASE;
            default -> null;
        };
        if (selected != null) {
            player.closeInventory();
            startSelectedMode(player, selected);
        }
    }

    private void startSelectedMode(Player host, FlowMode mode) {
        if (session.stage() != FlowStage.IDLE) {
            host.sendMessage("§c이미 진행 중인 FestivalFlow가 있습니다. /festivalflow status");
            return;
        }
        if (mode != FlowMode.CHASE_ONLY && !legacyPluginEnabled("FestivalDisaster")) {
            host.sendMessage("§cFestivalDisaster 플러그인이 로드되지 않았습니다.");
            return;
        }
        if (mode != FlowMode.MAFIA_ONLY && !legacyPluginEnabled("FestivalChaseMode")) {
            host.sendMessage("§cFestivalChaseMode 플러그인이 로드되지 않았습니다.");
            return;
        }
        if (mode != FlowMode.CHASE_ONLY && !"WAITING".equalsIgnoreCase(readMafiaState())) {
            host.sendMessage("§c마피아 게임이 대기 상태가 아닙니다. 현재 상태: " + readMafiaState());
            return;
        }
        if (mode != FlowMode.MAFIA_ONLY && !"WAITING".equalsIgnoreCase(readChasePhase())) {
            host.sendMessage("§c추격전 게임이 대기 상태가 아닙니다. 현재 상태: " + readChasePhase());
            return;
        }
        if (mode == FlowMode.MAFIA_THEN_CHASE && !readChaseJoined().isEmpty()) {
            host.sendMessage("§c연속 모드를 시작하기 전에 기존 추격전 대기열을 비워주세요. 다른 참가자가 연속 모드에 섞이지 않도록 차단했습니다.");
            host.sendMessage("§7기존 대기 참가자는 /chase leave로 나간 뒤 다시 시도하세요.");
            return;
        }

        int minimum = Math.max(1, getConfig().getInt("minimum-start-players", 4));
        int maximum = Math.max(minimum, getConfig().getInt("max-auto-join-players", 16));
        List<Player> lobbyPlayers = onlineHubPlayers();
        if (getConfig().getBoolean("auto-join-all-in-hub", true)) {
            for (Player participant : lobbyPlayers) {
                if (mode == FlowMode.CHASE_ONLY) {
                    dispatchIfNotAlreadyJoinedChase(participant);
                } else {
                    dispatchIfNotAlreadyQueuedMafia(participant);
                }
            }
        }

        Set<UUID> enrolled = mode == FlowMode.CHASE_ONLY ? readChaseJoined() : readMafiaQueue();
        if (mode == FlowMode.MAFIA_THEN_CHASE || mode == FlowMode.MAFIA_ONLY) {
            mafiaPlayerSnapshot.clear();
            mafiaPlayerSnapshot.addAll(enrolled);
        }
        long onlineCount = enrolled.stream().map(Bukkit::getPlayer).filter(p -> p != null && p.isOnline()).count();
        if (onlineCount < minimum) {
            host.sendMessage("§c참가자가 부족합니다. 현재 대기열의 접속 중 인원: " + onlineCount + "명 / 최소 " + minimum + "명");
            host.sendMessage("§7로비 포털에서 참가한 뒤 다시 시작하거나, 참가자들이 /festival join 또는 /chase join을 실행해야 합니다.");
            return;
        }
        if (onlineCount > maximum) {
            host.sendMessage("§c현재 참가 대기열이 최대 자동 참가 인원(" + maximum + ")을 초과했습니다. 먼저 참가자를 정리하세요.");
            return;
        }

        if (!session.begin(mode)) {
            host.sendMessage("§c새 게임 시퀀스를 시작하지 못했습니다.");
            return;
        }
        hostId = host.getUniqueId();
        manualMafiaStopRequested = false;
        mafiaStartObserved = false;
        chaseStartObserved = false;
        mafiaEndHandled = false;
        chaseEndHandled = false;
        mafiaStartWaitTicks = 0;
        chaseStartWaitTicks = 0;

        if (mode == FlowMode.CHASE_ONLY) {
            mafiaPlayerSnapshot.clear();
            beginChase(host, enrolled, false);
            return;
        }

        // Existing portal users are preserved through the legacy GameManager queue.
        mafiaPlayerSnapshot.addAll(readMafiaQueue());
        boolean dispatched = Bukkit.dispatchCommand(host, "festival start");
        if (!dispatched) {
            session.abort();
            host.sendMessage("§c기존 /festival start 명령을 호출하지 못했습니다. FestivalDisaster 설치를 확인하세요.");
            return;
        }
        host.sendMessage("§a마피아 / 추리 모드 시작 명령을 전달했습니다. 참가자 " + onlineCount + "명.");
        if (mode == FlowMode.MAFIA_THEN_CHASE) {
            host.sendMessage("§7정상 종료가 감지되면 같은 참가자들을 추격전으로 이동합니다. /festival stop으로 중단하면 전환하지 않습니다.");
        }
    }

    private void dispatchIfNotAlreadyQueuedMafia(Player player) {
        if (!readMafiaQueue().contains(player.getUniqueId())) {
            Bukkit.dispatchCommand(player, "festival join");
        }
    }

    private void dispatchIfNotAlreadyJoinedChase(Player player) {
        if (!readChaseJoined().contains(player.getUniqueId())) {
            Bukkit.dispatchCommand(player, "chase join");
        }
    }

    private List<Player> onlineHubPlayers() {
        String hubName = getConfig().getString("hub-world", "festival_lobby");
        World hub = Bukkit.getWorld(hubName);
        if (hub == null) {
            return List.of();
        }
        List<Player> result = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(hub)) {
                result.add(player);
            }
        }
        return result;
    }

    private boolean legacyPluginEnabled(String pluginName) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
        return plugin != null && plugin.isEnabled();
    }

    private Object mafiaManager() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("FestivalDisaster");
        if (plugin == null || !plugin.isEnabled()) return null;
        try {
            return plugin.getClass().getMethod("getGameManager").invoke(plugin);
        } catch (ReflectiveOperationException ex) {
            getLogger().log(Level.WARNING, "Cannot access FestivalDisaster GameManager API", ex);
            return null;
        }
    }

    private String readMafiaState() {
        Object manager = mafiaManager();
        if (manager == null) return null;
        try {
            Object state = manager.getClass().getMethod("getState").invoke(manager);
            return state == null ? null : state.toString();
        } catch (ReflectiveOperationException ex) {
            getLogger().log(Level.WARNING, "Cannot read FestivalDisaster game state", ex);
            return null;
        }
    }

    private Set<UUID> readMafiaQueue() {
        Object manager = mafiaManager();
        if (manager == null) return new LinkedHashSet<>();
        try {
            Object result = manager.getClass().getMethod("getQueue").invoke(manager);
            return uuidSet(result);
        } catch (ReflectiveOperationException ex) {
            getLogger().log(Level.WARNING, "Cannot read FestivalDisaster queue", ex);
            return new LinkedHashSet<>();
        }
    }

    private Set<UUID> readMafiaParticipants() {
        Object manager = mafiaManager();
        if (manager == null) return new LinkedHashSet<>();
        try {
            Object result = manager.getClass().getMethod("getParticipants").invoke(manager);
            return uuidSet(result);
        } catch (ReflectiveOperationException ex) {
            getLogger().log(Level.WARNING, "Cannot read FestivalDisaster participants", ex);
            return new LinkedHashSet<>();
        }
    }

    private Set<UUID> readChaseJoined() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("FestivalChaseMode");
        if (plugin == null || !plugin.isEnabled()) return new LinkedHashSet<>();
        try {
            Field field = plugin.getClass().getDeclaredField("joined");
            field.setAccessible(true);
            return uuidSet(field.get(plugin));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            getLogger().log(Level.WARNING, "Cannot inspect FestivalChaseMode participant queue", ex);
            return new LinkedHashSet<>();
        }
    }

    private String readChasePhase() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("FestivalChaseMode");
        if (plugin == null || !plugin.isEnabled()) return null;
        try {
            Field field = plugin.getClass().getDeclaredField("phase");
            field.setAccessible(true);
            Object phase = field.get(plugin);
            return phase == null ? null : phase.toString();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            getLogger().log(Level.WARNING, "Cannot inspect FestivalChaseMode phase", ex);
            return null;
        }
    }

    private Set<UUID> uuidSet(Object value) {
        Set<UUID> result = new LinkedHashSet<>();
        if (value instanceof Collection<?> collection) {
            for (Object entry : collection) {
                if (entry instanceof UUID uuid) result.add(uuid);
            }
        }
        return result;
    }

    private void tick() {
        FlowStage stage = session.stage();
        if (stage == FlowStage.MAFIA_RUNNING) {
            tickMafia();
        } else if (stage == FlowStage.CHASE_RUNNING) {
            tickChase();
        }
    }

    private void tickMafia() {
        String state = readMafiaState();
        if (state == null) return;
        if (!"WAITING".equalsIgnoreCase(state)) {
            mafiaStartObserved = true;
            mafiaPlayerSnapshot.addAll(readMafiaParticipants());
        }
        if ("ENDED".equalsIgnoreCase(state) && !mafiaEndHandled && mafiaStartObserved) {
            mafiaEndHandled = true;
            TransitionDecision decision = session.onMafiaEnded(manualMafiaStopRequested);
            if (decision == TransitionDecision.START_CHASE) {
                int delay = Math.max(1, getConfig().getInt("mafia-to-chase-delay-ticks", 10));
                Bukkit.getScheduler().runTaskLater(this, this::startChaseAfterMafia, delay);
            } else if (decision == TransitionDecision.COMPLETE) {
                notifyHost(manualMafiaStopRequested
                        ? "마피아 모드가 관리 명령으로 중단되어 연속 모드를 종료했습니다."
                        : "마피아 모드가 종료되었습니다.");
                mafiaPlayerSnapshot.clear();
                hostId = null;
            }
            manualMafiaStopRequested = false;
            return;
        }
        if (!mafiaStartObserved && ++mafiaStartWaitTicks > 100) {
            session.abort();
            notifyHost("마피아 게임이 시작되지 않았습니다. 기존 플러그인의 대기열·최소 인원 설정을 확인하세요.");
            mafiaPlayerSnapshot.clear();
            hostId = null;
        }
    }

    private void startChaseAfterMafia() {
        if (session.stage() != FlowStage.CHASE_RUNNING) return;
        List<Player> returningPlayers = onlinePlayers(mafiaPlayerSnapshot);
        int minimum = Math.max(1, getConfig().getInt("minimum-start-players", 4));
        int maximum = Math.max(minimum, getConfig().getInt("max-auto-join-players", 16));
        if (returningPlayers.size() < minimum) {
            notifyHost("마피아 참가자 중 접속 중인 인원이 " + returningPlayers.size() + "명뿐이라 자동 추격전을 시작하지 못했습니다. /chase join 후 /chase start로 직접 시작할 수 있습니다.");
            finishFlowAfterTransitionFailure();
            return;
        }
        if (returningPlayers.size() > maximum) {
            notifyHost("온라인 마피아 참가자가 추격전 자동 참가 상한 " + maximum + "명을 초과해 자동 전환을 취소했습니다.");
            finishFlowAfterTransitionFailure();
            return;
        }
        Set<UUID> queuedBeforeTransition = readChaseJoined();
        Set<UUID> foreignQueued = new LinkedHashSet<>(queuedBeforeTransition);
        foreignQueued.removeAll(mafiaPlayerSnapshot);
        if (!foreignQueued.isEmpty()) {
            notifyHost("마피아 게임 중 별도로 추격전에 참가한 플레이어가 있어, 참가자가 섞이지 않도록 자동 전환을 취소했습니다. 추격전 대기열을 정리한 뒤 다시 시작하세요.");
            finishFlowAfterTransitionFailure();
            return;
        }
        beginChase(findOperator(returningPlayers), uuids(returningPlayers), true);
    }

    private void finishFlowAfterTransitionFailure() {
        session.finishChase();
        mafiaPlayerSnapshot.clear();
        hostId = null;
    }

    private void beginChase(Player commandHost, Set<UUID> participantIds, boolean fromMafia) {
        if (!legacyPluginEnabled("FestivalChaseMode")) {
            notifyHost("FestivalChaseMode 플러그인이 없어 추격전을 시작할 수 없습니다.");
            session.abort();
            return;
        }
        chaseStartObserved = false;
        chaseEndHandled = false;
        chaseStartWaitTicks = 0;
        List<Player> eligiblePlayers = onlinePlayers(participantIds);
        Set<UUID> alreadyQueued = readChaseJoined();
        Set<UUID> foreignQueued = new LinkedHashSet<>(alreadyQueued);
        foreignQueued.removeAll(participantIds);
        if (!foreignQueued.isEmpty()) {
            notifyHost("선택한 참가자 이외의 플레이어가 추격전 대기열에 있어 참가자 혼합 방지를 위해 시작을 취소했습니다.");
            finishFlowAfterTransitionFailure();
            return;
        }
        for (Player participant : eligiblePlayers) {
            if (!alreadyQueued.contains(participant.getUniqueId())) {
                Bukkit.dispatchCommand(participant, "chase join");
            }
        }
        // Confirm the legacy plugin actually accepted the join commands; do not count attempted joins.
        Set<UUID> confirmedQueue = readChaseJoined();
        long confirmedOnline = eligiblePlayers.stream()
                .filter(Player::isOnline)
                .filter(player -> confirmedQueue.contains(player.getUniqueId()))
                .count();
        if (confirmedOnline < Math.max(1, getConfig().getInt("minimum-start-players", 4))) {
            notifyHost("기존 추격전 플러그인이 등록한 참가자가 최소 인원보다 적어 시작을 취소했습니다. 참가자별 /chase join 권한과 플러그인 상태를 확인하세요.");
            finishFlowAfterTransitionFailure();
            return;
        }
        Player operator = commandHost != null && commandHost.isOnline() && commandHost.isOp()
                ? commandHost : findOperator(onlinePlayers(participantIds));
        if (operator == null) {
            notifyHost("추격전 참가자는 등록했지만 OP 플레이어가 없어 자동 시작하지 못했습니다. OP가 /chase start를 실행하세요.");
            return;
        }
        boolean dispatched = Bukkit.dispatchCommand(operator, "chase start");
        if (!dispatched) {
            notifyHost("기존 /chase start 명령을 호출하지 못했습니다. 참가자는 대기열에 남아 있습니다.");
            return;
        }
        notifyHost(fromMafia
                ? "마피아 참가자를 추격전 대기열에 등록하고 시작 명령을 전달했습니다."
                : "추격전 대기열을 확인하고 시작 명령을 전달했습니다.");
    }

    private void tickChase() {
        String phase = readChasePhase();
        if (phase == null) return;
        if (!"WAITING".equalsIgnoreCase(phase)) {
            chaseStartObserved = true;
        } else if (chaseStartObserved && !chaseEndHandled) {
            chaseEndHandled = true;
            session.finishChase();
            notifyHost("추격전이 종료되었습니다. 게임 선택 로비로 돌아갈 수 있습니다: /hub");
            mafiaPlayerSnapshot.clear();
            hostId = null;
            return;
        }
        if (!chaseStartObserved && ++chaseStartWaitTicks > 600) {
            session.finishChase();
            notifyHost("추격전 시작이 확인되지 않았습니다. 참가자는 기존 /chase 대기열에 남아 있을 수 있습니다.");
            mafiaPlayerSnapshot.clear();
            hostId = null;
        }
    }

    private List<Player> onlinePlayers(Collection<UUID> ids) {
        List<Player> players = new ArrayList<>();
        for (UUID id : ids) {
            Player player = Bukkit.getPlayer(id);
            if (player != null && player.isOnline()) players.add(player);
        }
        return players;
    }

    private Set<UUID> uuids(Collection<Player> players) {
        Set<UUID> ids = new LinkedHashSet<>();
        for (Player player : players) ids.add(player.getUniqueId());
        return ids;
    }

    private Player findOperator(Collection<Player> players) {
        for (Player player : players) if (player.isOnline() && player.isOp()) return player;
        for (Player player : Bukkit.getOnlinePlayers()) if (player.isOp()) return player;
        return null;
    }

    private void stopCurrentFlow(Player requester) {
        FlowStage stage = session.stage();
        if (stage == FlowStage.IDLE) {
            requester.sendMessage("§7진행 중인 FestivalFlow가 없습니다.");
            return;
        }
        if (stage == FlowStage.MAFIA_RUNNING) {
            manualMafiaStopRequested = true;
            Bukkit.dispatchCommand(requester, "festival stop");
        } else if (stage == FlowStage.CHASE_RUNNING) {
            Bukkit.dispatchCommand(requester, "chase stop");
            session.finishChase();
            mafiaPlayerSnapshot.clear();
            hostId = null;
        }
        requester.sendMessage("§e게임 중단 명령을 전달했습니다.");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        if (session.stage() == FlowStage.MAFIA_RUNNING && isMafiaStopCommand(event.getMessage())) {
            manualMafiaStopRequested = true;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onConsoleCommand(ServerCommandEvent event) {
        if (session.stage() == FlowStage.MAFIA_RUNNING && isMafiaStopCommand(event.getCommand())) {
            manualMafiaStopRequested = true;
        }
    }

    private boolean isMafiaStopCommand(String raw) {
        String normalized = raw.trim().toLowerCase();
        if (normalized.startsWith("/")) normalized = normalized.substring(1);
        return normalized.equals("festival stop") || normalized.startsWith("festival stop ")
                || normalized.equals("축제 stop") || normalized.startsWith("축제 stop ");
    }

    private void showStatus(Player player) {
        player.sendMessage("§6[FestivalFlow] §f상태: " + session.stage());
        if (session.mode() != null) player.sendMessage("§7선택 모드: " + session.mode().displayName());
        if (session.stage() == FlowStage.MAFIA_RUNNING) {
            player.sendMessage("§7마피아 상태: " + readMafiaState() + " / 확보한 참가자: " + mafiaPlayerSnapshot.size());
        } else if (session.stage() == FlowStage.CHASE_RUNNING) {
            player.sendMessage("§7추격전 상태: " + readChasePhase());
        }
    }

    private void notifyHost(String message) {
        Player host = hostId == null ? null : Bukkit.getPlayer(hostId);
        if (host != null) host.sendMessage("§6[FestivalFlow] §f" + message);
        else getLogger().info(message);
    }
}
