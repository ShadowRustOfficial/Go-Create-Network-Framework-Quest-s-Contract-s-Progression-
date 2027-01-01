package com.shadowrustofficial.gocreate.client;

import com.shadowrustofficial.gocreate.progression.*;
import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.network.ContractActionPayload;
import com.shadowrustofficial.gocreate.network.ConfigActionPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class ObjectiveScreen extends Screen {
    private static final int PANEL_WIDTH = 820, PANEL_HEIGHT = 420, ROW_HEIGHT = 49;
    private String tab = "PROFILE";
    private boolean optionalObjectives = true;
    private int scroll;
    private int detailScroll;
    private ObjectiveDefinition selected;
    private final Screen parentScreen;

    public ObjectiveScreen() { this(null, "PROFILE"); }
    public ObjectiveScreen(Screen parent, String initialTab) {
        super(Component.literal("Go Create Civilisation"));
        this.parentScreen = parent;
        this.tab = initialTab == null ? "PROFILE" : initialTab;
    }

    private float uiScale() {
        return Math.max(0.25F, Math.min(1.0F, Math.min((width - 16.0F) / PANEL_WIDTH, (height - 16.0F) / PANEL_HEIGHT)));
    }

    @Override
    protected void init() {
        float scale = uiScale();
        int virtualWidth = (int) (width / scale), virtualHeight = (int) (height / scale);
        int x = (virtualWidth - PANEL_WIDTH) / 2 + 18, y = (virtualHeight - PANEL_HEIGHT) / 2 + 53;
        addNav(x, y, 60, "PROFILE"); x += 64;
        addNav(x, y, 82, "OBJECTIVES"); x += 86;
        addNav(x, y, 80, "DISCOVERIES"); x += 84;
        addNav(x, y, 72, "MESSAGES"); x += 76;
        addNav(x, y, 94, "CIVILISATION"); x += 98;
        addNav(x, y, 68, "INDUSTRY");
        x = (virtualWidth - PANEL_WIDTH) / 2 + 18; y += 27;
        addNav(x, y, 80, "TECHNOLOGY"); x += 84;
        addNav(x, y, 78, "CHARACTER"); x += 82;
        addNav(x, y, 104, "ACTIVE QUESTS"); x += 108;
        addNav(x, y, 92, "ACHIEVEMENTS"); x += 96;
        if (ClientProgressCache.totalWarEnabled()) addNav(x, y, 78, "TOTAL WAR");
        if (ClientProgressCache.canManageConfig()) {
            int configX = (virtualWidth - PANEL_WIDTH) / 2 + PANEL_WIDTH - 142;
            addNav(configX, (virtualHeight - PANEL_HEIGHT) / 2 + 28, 124, "ADMIN CONFIG");
        }
    }

    private void addNav(int x, int y, int w, String name) {
        addRenderableWidget(Button.builder(Component.literal(name), b -> {
            tab = name; selected = null; scroll = 0; detailScroll = 0;
        }).bounds(x, y, w, 20).build());
    }

    // Prevent Screen.render() from applying Minecraft's default blurred background over this custom UI.
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Intentionally empty: render() draws the framework's own crisp background and panels.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float scale = uiScale();
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1.0F);
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        int virtualWidth = (int) (width / scale), virtualHeight = (int) (height / scale);
        g.fill(0, 0, virtualWidth, virtualHeight, 0x99050B12);
        int x = (virtualWidth - PANEL_WIDTH) / 2, y = (virtualHeight - PANEL_HEIGHT) / 2, right = x + PANEL_WIDTH;
        g.fill(x - 1, y - 1, right + 1, y + PANEL_HEIGHT + 1, 0xFF526B55);
        g.fill(x, y, right, y + PANEL_HEIGHT, 0xFF18231D);
        g.fill(x, y, right, y + 4, 0xFF4EC6B0);
        g.fill(x + 1, y + 4, right - 1, y + 5, 0xFFB88952);
        g.drawString(font, "GO CREATE NETWORK  /  QUESTS & INTEGRATIONS", x + 18, y + 12, 0xFFE8C58A, false);
        g.drawString(font, "TIER " + ClientProgressCache.eraTier() + "  •  " + Era.byTier(ClientProgressCache.eraTier()).displayName(),
            x + 18, y + 29, 0xFFE0E3D8, false);
        g.drawString(font, "SERVER-SYNCHRONISED PROGRESSION", right - 222, y + 16, 0xFFB8C2B4, false);
        g.fill(x + 16, y + 104, right - 16, y + 396, 0xFF25342B);
        g.fill(x + 16, y + 104, right - 16, y + 105, 0xFF3D5844);

        switch (tab) {
            case "OBJECTIVES" -> renderObjectives(g, x, y);
            case "DISCOVERIES" -> renderDiscoveries(g, x, y);
            case "MESSAGES" -> renderMessages(g, x, y);
            case "ACTIVE QUESTS" -> renderActiveQuests(g, x, y);
            case "CIVILISATION" -> renderCivilisation(g, x, y);
            case "INDUSTRY" -> renderIndustry(g, x, y);
            case "TECHNOLOGY" -> renderTechnology(g, x, y);
            case "CHARACTER" -> renderCharacter(g, x, y);
            case "ADMIN CONFIG" -> renderAdminConfig(g, x, y);
            case "ACHIEVEMENTS" -> renderAchievements(g, x, y);
            case "TOTAL WAR" -> {
                if (!ClientProgressCache.totalWarEnabled()) {
                    section(g, x, y, "TOTAL WAR & DOMINATION", "This optional module is disabled by the server.");
                } else if (!ClientProgressCache.militaryIntegrationsEnabled()) {
                    section(g, x, y, "TOTAL WAR & DOMINATION", "The Total War module is enabled, but Simple Enemy / Combined Arms integration is disabled by server configuration.");
                } else {
                    section(g, x, y, "TOTAL WAR & DOMINATION", "Military progression is a separate optional module. Use /gocreate military to inspect nearby Simple Enemy units and their Combined Arms platoons.");
                }
            }
            default -> renderProfile(g, x, y);
        }
        super.render(g, mouseX, mouseY, partialTick);
        g.pose().popPose();
    }

    private List<ObjectiveDefinition> visibleObjectives() {
        return ObjectiveRegistry.all().stream()
            .filter(o -> (o.category() == ObjectiveCategory.OPTIONAL) == optionalObjectives)
            .filter(o -> ClientProgressCache.questAvailable(o.id()))
            .filter(o -> QuestContentRegistry.details(o.id())
                .map(details -> !details.totalWar() || ClientProgressCache.totalWarEnabled())
                .orElse(true))
            .filter(o -> !QuestContentRegistry.requiresMilitaryIntegration(o.id())
                || ClientProgressCache.militaryIntegrationsEnabled())
            .sorted(java.util.Comparator
                .comparingInt((ObjectiveDefinition o) -> o.era().tier())
                .thenComparing(o -> chapterLabel(o)))
            .toList();
    }

    private String chapterLabel(ObjectiveDefinition objective) {
        return QuestContentRegistry.details(objective.id())
            .map(QuestContentRegistry.Details::chapter)
            .orElse("FOUNDATION / " + objective.era().displayName());
    }

    private void renderObjectives(GuiGraphics g, int x, int y) {
        int left = x + 24, listRight = x + 438, detailLeft = x + 454;
        g.drawString(font, "OBJECTIVE CHAPTERS", left, y + 113, 0xFFE8C58A, false);
        g.drawString(font, optionalObjectives ? "OPTIONAL ACTIVITIES" : "CORE PROGRESSION",
            detailLeft, y + 113, 0xFFE8C58A, false);
        g.fill(left, y + 130, left + 90, y + 151, optionalObjectives ? 0xFF354238 : 0xFF24564F);
        g.drawString(font, "CORE", left + 18, y + 137, optionalObjectives ? 0xFFE0E3D8 : 0xFFFFFFFF, false);
        g.fill(left + 96, y + 130, left + 196, y + 151, optionalObjectives ? 0xFF24564F : 0xFF354238);
        g.drawString(font, "OPTIONAL", left + 108, y + 137, optionalObjectives ? 0xFFFFFFFF : 0xFFE0E3D8, false);

        int rowY = y + 160 - scroll;
        String lastChapter = "";
        g.enableScissor(left, y + 151, listRight, y + 365);
        for (ObjectiveDefinition objective : visibleObjectives()) {
            String chapter = chapterLabel(objective);
            if (!chapter.equals(lastChapter)) {
                lastChapter = chapter;
                if (rowY > y + 151 && rowY < y + 365)
                    g.drawString(font, chapter.toUpperCase(java.util.Locale.ROOT),
                        left + 3, rowY + 2, 0xFF65D6C4, false);
                rowY += 19;
            }
            if (rowY + 42 > y + 151 && rowY < y + 365) {
                boolean complete = ClientProgressCache.complete(objective.id());
                boolean unlocked = objective.category() == ObjectiveCategory.OPTIONAL || objective.prerequisites().stream().allMatch(ClientProgressCache::complete);
                g.fill(left, rowY, listRight, rowY + 41, selected == objective ? 0xFF24564F : 0xFF2E4035);
                g.drawString(font, objective.title(), left + 10, rowY + 7, 0xFFF1F0EA, false);
                String state = complete ? "COMPLETE" : !unlocked ? "LOCKED" :
                    objective.category() == ObjectiveCategory.OPTIONAL ? "OPTIONAL" : "ACTIVE";
                int stateColor = complete ? 0xFF63D9A8 : !unlocked ? 0xFFB8C2B4 : 0xFF65D6C4;
                g.drawString(font, state, left + 10, rowY + 24, stateColor, false);
                if (objective.skippable()) {
                    int totalXp = Minecraft.getInstance().player == null ? 0 : XpLevelMath.currentTotalXp(Minecraft.getInstance().player);
                    String skip = "SKIP  " + objective.skipExperiencePoints() + " XP (~"
                        + XpLevelMath.formatLevelLoss(totalXp, objective.skipExperiencePoints()) + " lv)";
                    g.drawString(font, skip, listRight - font.width(skip) - 9, rowY + 24, 0xFF65D6C4, false);
                }
                int current = complete ? objective.targetCount()
                    : Math.min(objective.targetCount(), ClientProgressCache.objectiveProgress(objective.id()));
                int barX = left + 10, barY = rowY + 35, barWidth = 132;
                g.fill(barX, barY, barX + barWidth, barY + 4, 0xFF101812);
                int fillWidth = (int) (barWidth * (double) current / objective.targetCount());
                if (fillWidth > 0) g.fill(barX, barY, barX + fillWidth, barY + 4, 0xFF49C7A5);
                g.drawString(font, current + "/" + objective.targetCount(), barX + barWidth + 8,
                    rowY + 31, 0xFFE0E3D8, false);
            }
            rowY += ROW_HEIGHT;
        }
        g.disableScissor();
        g.drawString(font, "Select an objective to inspect its requirements and rewards.",
            left, y + 365, 0xFFB8C2B4, false);
        g.fill(detailLeft, y + 130, x + PANEL_WIDTH - 24, y + 362, 0xFF2E4035);
        if (selected == null || ((selected.category() == ObjectiveCategory.OPTIONAL) != optionalObjectives)
            || !ClientProgressCache.questAvailable(selected.id())
            || QuestContentRegistry.details(selected.id()).map(details -> details.totalWar()
                && !ClientProgressCache.totalWarEnabled()).orElse(false)
            || (QuestContentRegistry.requiresMilitaryIntegration(selected.id())
                && !ClientProgressCache.militaryIntegrationsEnabled())) {
            g.drawString(font, "OBJECTIVE DETAILS", detailLeft + 14, y + 146, 0xFFE8C58A, false);
            g.drawWordWrap(font, Component.literal("Choose an objective from the chapter list. Its description, prerequisites, reward and skip rules will appear here."),
                detailLeft + 14, y + 171, 300, 0xFFECEDE5);
        } else {
            boolean complete = ClientProgressCache.complete(selected.id());
            g.drawString(font, selected.title(), detailLeft + 14, y + 145, 0xFFFFFFFF, false);
            var details = QuestContentRegistry.details(selected.id()).orElse(null);
            if (details != null) {
                g.drawString(font, details.chapter(), detailLeft + 14, y + 160, 0xFF65D6C4, false);
                g.drawWordWrap(font, Component.literal(selected.description()), detailLeft + 14, y + 176, 300, 0xFFECEDE5);
                g.drawString(font, "QUEST STEPS  •  SCROLL TO READ ALL", detailLeft + 14, y + 214, 0xFF65D6C4, false);
                g.enableScissor(detailLeft + 10, y + 225, x + PANEL_WIDTH - 24, y + 301);
                int stepY = y + 229 - detailScroll;
                int stepNumber = 1;
                for (String step : details.steps()) {
                    var lines = font.split(Component.literal(stepNumber + ". " + step), 300);
                    for (var line : lines) {
                        g.drawString(font, line, detailLeft + 14, stepY, 0xFFECEDE5, false);
                        stepY += 10;
                    }
                    stepNumber++;
                    stepY += 2;
                }
                g.disableScissor();
                String method = details.trigger() == QuestContentRegistry.Trigger.INVENTORY_NAMESPACE
                    ? "COMPLETION: INVENTORY TRACKED" : "COMPLETION: AUTOMATIC SERVER TRACKED";
                g.drawString(font, method, detailLeft + 14, y + 307, 0xFFB8C2B4, false);
                g.drawString(font, "REWARD  •  " + selected.reward().experiencePoints() + " XP",
                    detailLeft + 14, y + 319, 0xFFB6CDAF, false);
            } else {
                g.drawWordWrap(font, Component.literal(selected.description()), detailLeft + 14, y + 165, 300, 0xFFECEDE5);
                g.drawString(font, "PREREQUISITES", detailLeft + 14, y + 224, 0xFF65D6C4, false);
                String prereqs = selected.category() == ObjectiveCategory.OPTIONAL ? "None — optional objectives are always available"
                    : selected.prerequisites().isEmpty() ? "None" : String.join(", ", selected.prerequisites());
                g.drawWordWrap(font, Component.literal(prereqs), detailLeft + 14, y + 239, 300, 0xFFECEDE5);
                g.drawString(font, "REWARD  •  " + selected.reward().experiencePoints() + " XP",
                    detailLeft + 14, y + 288, 0xFFB6CDAF, false);
                boolean unlocked = selected.category() == ObjectiveCategory.OPTIONAL || selected.prerequisites().stream().allMatch(ClientProgressCache::complete);
                if (selected.skippable() && unlocked && !complete) {
                    int totalXp = Minecraft.getInstance().player == null ? 0 : XpLevelMath.currentTotalXp(Minecraft.getInstance().player);
                    g.fill(detailLeft + 14, y + 302, detailLeft + 324, y + 326, 0xFF24564F);
                    g.drawString(font, "SKIP FOR " + selected.skipExperiencePoints() + " XP (~"
                        + XpLevelMath.formatLevelLoss(totalXp, selected.skipExperiencePoints()) + " lv)",
                        detailLeft + 23, y + 310, 0xFFFFFFFF, false);
                } else {
                    g.drawString(font, selected.skippable() ? "SKIP LOCKED  •  " + selected.skipExperiencePoints() + " XP" : "NOT SKIPPABLE",
                        detailLeft + 14, y + 307, 0xFF65D6C4, false);
                }
            }
            int current = complete ? selected.targetCount()
                : Math.min(selected.targetCount(), ClientProgressCache.objectiveProgress(selected.id()));
            g.drawString(font, "PROGRESS  •  " + current + "/" + selected.targetCount(),
                detailLeft + 14, y + 333, complete ? 0xFF63D9A8 : 0xFFE0E3D8, false);
            int barWidth = 300, barY = y + 350;
            g.fill(detailLeft + 14, barY, detailLeft + 14 + barWidth, barY + 6, 0xFF101812);
            int progressFill = (int) (barWidth * (double) current / selected.targetCount());
            if (progressFill > 0) g.fill(detailLeft + 14, barY,
                detailLeft + 14 + progressFill, barY + 6, 0xFF49C7A5);
        }
    }

    private void renderActiveQuests(GuiGraphics g, int x, int y) {
        g.drawString(font, "ACTIVE QUEST LOG", x + 28, y + 119, 0xFFE8C58A, false);
        g.drawString(font, "Unlocked objectives that are not yet complete", x + 28, y + 137, 0xFFB8C2B4, false);
        int left = x + 28, right = x + PANEL_WIDTH - 28;
        int rowY = y + 160 - scroll;
        int shown = 0;
        g.enableScissor(left, y + 151, right, y + 356);
        DailyContract activeContract = DailyContractService.get(ClientProgressCache.contractId());
        if (activeContract != null && ClientProgressCache.contractAccepted()
            && !ClientProgressCache.contractComplete()) {
            shown++;
            if (rowY + 43 > y + 151 && rowY < y + 356) {
                g.fill(left, rowY, right, rowY + 40, 0xFF354238);
                g.drawString(font, activeContract.title() + "  •  " + activeContract.persona(),
                    left + 12, rowY + 7, 0xFFE8C58A, false);
                String progress = Math.min(ClientProgressCache.contractProgress(), activeContract.targetCount())
                    + "/" + activeContract.targetCount();
                g.drawString(font, progress, right - font.width(progress) - 12, rowY + 7, 0xFFECEDE5, false);
                g.drawString(font, "DAILY CONTRACT", left + 12, rowY + 23, 0xFF65D6C4, false);
                int barX = right - 112, barY = rowY + 27;
                g.fill(barX, barY, barX + 100, barY + 5, 0xFF101812);
                int fill = (int)(100.0 * Math.min(ClientProgressCache.contractProgress(), activeContract.targetCount()) / activeContract.targetCount());
                if (fill > 0) g.fill(barX, barY, barX + fill, barY + 5, 0xFF49C7A5);
            }
            rowY += 47;
        }
        for (ObjectiveDefinition objective : ObjectiveRegistry.all().stream()
            .filter(o -> o.category() != ObjectiveCategory.OPTIONAL)
            .filter(o -> ClientProgressCache.questAvailable(o.id()))
            .filter(o -> !ClientProgressCache.complete(o.id()))
            .filter(o -> o.prerequisites().stream().allMatch(ClientProgressCache::complete))
            .sorted(java.util.Comparator.comparingInt((ObjectiveDefinition o) -> o.era().tier())
                .thenComparing(ObjectiveDefinition::title)).toList()) {
            shown++;
            if (rowY + 43 > y + 151 && rowY < y + 356) {
                g.fill(left, rowY, right, rowY + 40, 0xFF2E4035);
                g.drawString(font, objective.title(), left + 12, rowY + 7, 0xFFF1F0EA, false);
                String chapter = chapterLabel(objective);
                g.drawString(font, chapter, left + 12, rowY + 23, 0xFF65D6C4, false);
                int current = Math.min(objective.targetCount(), ClientProgressCache.objectiveProgress(objective.id()));
                String progress = current + "/" + objective.targetCount();
                g.drawString(font, progress, right - font.width(progress) - 12, rowY + 7, 0xFFECEDE5, false);
                int barX = right - 112, barY = rowY + 27;
                g.fill(barX, barY, barX + 100, barY + 5, 0xFF101812);
                int fill = (int)(100.0 * current / objective.targetCount());
                if (fill > 0) g.fill(barX, barY, barX + fill, barY + 5, 0xFF49C7A5);
            }
            rowY += 47;
        }
        if (shown == 0) {
            g.drawWordWrap(font, Component.literal("There are no currently unlocked core quests awaiting completion. Complete earlier objectives to unlock the next chapter, or check Messages for today's trader offer."),
                left, y + 170, 650, 0xFFECEDE5);
        }
        g.disableScissor();
        g.drawString(font, "Trader offers and replies remain in MESSAGES.", left, y + 365, 0xFFB8C2B4, false);
    }

    private void renderCivilisation(GuiGraphics g, int x, int y) {
        g.drawString(font, "SHARED CIVILISATION PROGRESSION", x + 28, y + 119, 0xFFE8C58A, false);
        if (ClientProgressCache.civilisationId() < 0) {
            g.drawWordWrap(font, Component.literal("No MineColonies civilisation is linked to your current location or owned colony. Enter a colony or use /gocreate colony to inspect it."),
                x + 28, y + 153, 650, 0xFFECEDE5);
            return;
        }
        g.drawString(font, "COLONY #" + ClientProgressCache.civilisationId()
            + "  •  TIER " + ClientProgressCache.civilisationTier()
            + "  •  " + Era.byTier(ClientProgressCache.civilisationTier()).displayName(),
            x + 28, y + 143, 0xFFFFFFFF, false);
        int lineY = y + 165 - scroll;
        g.enableScissor(x + 24, y + 158, x + PANEL_WIDTH - 24, y + 356);
        for (ObjectiveDefinition objective : ObjectiveRegistry.all().stream()
            .filter(o -> o.category() != ObjectiveCategory.OPTIONAL).toList()) {
            boolean complete = ClientProgressCache.civilisationComplete(objective.id());
            int current = complete ? objective.targetCount()
                : Math.min(objective.targetCount(), ClientProgressCache.civilisationProgress(objective.id()));
            String status = complete ? "COMPLETE" : "IN PROGRESS";
            g.drawString(font, objective.title() + "  •  " + current + "/" + objective.targetCount()
                + "  •  " + status, x + 30, lineY, complete ? 0xFF63D9A8 : 0xFFECEDE5, false);
            int barX = x + 30, barY = lineY + 13, barWidth = 380;
            g.fill(barX, barY, barX + barWidth, barY + 5, 0xFF101812);
            int fill = (int) (barWidth * (double) current / objective.targetCount());
            if (fill > 0) g.fill(barX, barY, barX + fill, barY + 5, 0xFF49C7A5);
            lineY += 29;
        }
        // Civilisation statistics follow the shared objective list and use server-synchronised,
        // persistent colony data rather than client-side estimates.
        int statsY = lineY + 12;
        g.drawString(font, "CIVILISATION STATISTICS", x + 28, statsY, 0xFFE8C58A, false);
        statsY += 22;
        int completed = ClientProgressCache.civilisationCompleted().size();
        var claims = ClientProgressCache.claims();
        g.drawString(font, "SHARED MILESTONES", x + 30, statsY, 0xFFB8C2B4, false);
        g.drawString(font, Integer.toString(completed), x + 205, statsY, 0xFFFFFFFF, false);
        g.drawString(font, "PLAYER DISCOVERIES", x + 270, statsY, 0xFFB8C2B4, false);
        g.drawString(font, Integer.toString(ClientProgressCache.discoveryCount()), x + 370, statsY, 0xFFFFFFFF, false);
        statsY += 20;
        g.drawString(font, "YOUR CLAIMED SUBLEVELS", x + 30, statsY, 0xFFB8C2B4, false);
        g.drawString(font, Integer.toString(claims.subLevels()), x + 205, statsY, 0xFFFFFFFF, false);
        g.drawString(font, "YOUR CLAIMED AREA", x + 270, statsY, 0xFFB8C2B4, false);
        g.drawString(font, Long.toString(claims.totalArea()), x + 370, statsY, 0xFFFFFFFF, false);
        statsY += 20;
        g.drawString(font, "YOUR CLAIM RANK", x + 30, statsY, 0xFFB8C2B4, false);
        g.drawString(font, claims.rank() > 0 ? "#" + claims.rank() : "Unranked", x + 205, statsY, 0xFFFFFFFF, false);
        statsY += 24;
        g.drawString(font, "TOP COLONY PRODUCTION", x + 30, statsY, 0xFFE8C58A, false);
        statsY += 17;
        if (ClientProgressCache.colonyProduction().isEmpty()) {
            g.drawString(font, "No colony machine output recorded yet.", x + 30, statsY, 0xFFB8C2B4, false);
        } else {
            for (String entry : ClientProgressCache.colonyProduction().stream().limit(8).toList()) {
                g.drawString(font, entry.replace("=", "  •  "), x + 30, statsY, 0xFFECEDE5, false);
                statsY += 15;
            }
        }
        g.disableScissor();
        g.drawString(font, "Statistics are shared colony records; personal objectives remain separate.",
            x + 28, y + 365, 0xFFB8C2B4, false);
    }

    private void renderProfile(GuiGraphics g, int x, int y) {
        g.drawString(font, "CIVILISATION PROFILE", x + 28, y + 119, 0xFFE8C58A, false);
        g.drawString(font, "CURRENT ERA", x + 28, y + 155, 0xFFB8C2B4, false);
        g.drawString(font, "Tier " + ClientProgressCache.eraTier() + "  •  " + Era.byTier(ClientProgressCache.eraTier()).displayName(),
            x + 28, y + 173, 0xFFFFFFFF, false);
        long count = ObjectiveRegistry.all().stream().filter(o -> ClientProgressCache.complete(o.id())).count();
        g.drawString(font, "OBJECTIVES COMPLETED", x + 28, y + 216, 0xFFB8C2B4, false);
        g.drawString(font, Long.toString(count), x + 28, y + 234, 0xFFFFFFFF, false);
        g.drawString(font, "DISCOVERIES RECORDED", x + 28, y + 273, 0xFFB8C2B4, false);
        g.drawString(font, Integer.toString(ClientProgressCache.discoveryCount()), x + 28, y + 291, 0xFFFFFFFF, false);
        g.drawString(font, "DAILY MESSAGE", x + 400, y + 155, 0xFFB8C2B4, false);
        g.drawWordWrap(font, Component.literal(ClientProgressCache.contractId().isBlank()
            ? "No daily message recorded." : "Active contact: " + ClientProgressCache.contractId().replace('_', ' ')),
            x + 400, y + 173, 324, 0xFFECEDE5);
    }

    private void renderAdminConfig(GuiGraphics g, int x, int y) {
        g.drawString(font, "SERVER CONFIGURATION", x + 28, y + 119, 0xFFE8C58A, false);
        if (!ClientProgressCache.canManageConfig()) {
            g.drawWordWrap(font, Component.literal("Connect to the server as an operator (permission level 2) to view and change its settings. Client-only changes are not permitted."),
                x + 28, y + 153, 690, 0xFFECEDE5);
            return;
        }
        g.drawString(font, "Changes are applied and saved by the server. Operator permission required.",
            x + 28, y + 140, 0xFFB8C2B4, false);
        String[][] settings = {
            {"coreProgression", "Core civilisation progression", Boolean.toString(ClientProgressCache.coreProgressionEnabled())},
            {"discovery", "Exploration and discovery system", Boolean.toString(ClientProgressCache.discoveryEnabled())},
            {"dailyContracts", "Daily trader messages and contracts", Boolean.toString(ClientProgressCache.dailyContractsEnabled())},
            {"manufacturing", "Manufacturing and production tracking", Boolean.toString(ClientProgressCache.manufacturingEnabled())},
            {"totalWarAndDomination", "Optional Total War & Domination", Boolean.toString(ClientProgressCache.totalWarEnabled())},
            {"militaryIntegrations", "Simple Enemy / Combined Arms integration", Boolean.toString(ClientProgressCache.militaryIntegrationsEnabled())}
        };
        int rowY = y + 166;
        for (String[] setting : settings) {
            boolean enabled = Boolean.parseBoolean(setting[2]);
            g.fill(x + 28, rowY, x + PANEL_WIDTH - 28, rowY + 30, 0xFF2E4035);
            g.drawString(font, setting[1], x + 42, rowY + 11, 0xFFECEDE5, false);
            int buttonLeft = x + PANEL_WIDTH - 132;
            g.fill(buttonLeft, rowY + 4, x + PANEL_WIDTH - 42, rowY + 26,
                enabled ? 0xFF24564F : 0xFF354238);
            String state = enabled ? "ENABLED" : "DISABLED";
            g.drawCenteredString(font, state, buttonLeft + 45, rowY + 11,
                enabled ? 0xFF8FE3C2 : 0xFFB8C2B4);
            rowY += 34;
        }
        g.drawWordWrap(font, Component.literal("Settings are validated on the server. Disabling a module hides its quests and stops its tracking; it does not erase saved player progress."),
            x + 28, y + 375, 720, 0xFFB8C2B4);
    }

    private void renderCharacter(GuiGraphics g, int x, int y) {
        var player = Minecraft.getInstance().player;
        g.drawString(font, "CHARACTER RECORD", x + 28, y + 119, 0xFFE8C58A, false);
        if (player == null) {
            g.drawString(font, "Player data is unavailable.", x + 28, y + 153, 0xFFECEDE5, false);
            return;
        }
        var stats = player.getStats();
        int left = x + 30, right = x + 410, top = y + 151;
        g.fill(left - 8, top - 8, x + 398, y + 300, 0xFF2E4035);
        g.fill(right - 8, top - 8, x + PANEL_WIDTH - 28, y + 300, 0xFF2E4035);
        g.drawString(font, "VITALS & STATUS", left, top, 0xFF65D6C4, false);
        g.drawString(font, "LIFETIME STATISTICS", right, top, 0xFF65D6C4, false);
        String[] status = {
            "Health: " + String.format(java.util.Locale.ROOT, "%.1f / %.1f", player.getHealth(), player.getMaxHealth()),
            "Hunger: " + player.getFoodData().getFoodLevel() + " / 20",
            "Armour: " + player.getArmorValue(),
            "Experience level: " + player.experienceLevel,
            "Era: " + ClientProgressCache.eraTier() + " • " + Era.byTier(ClientProgressCache.eraTier()).displayName(),
            "Objectives: " + ObjectiveRegistry.all().stream().filter(o -> ClientProgressCache.complete(o.id())).count(),
            "Score: " + player.getScore(),
            "Claims: " + ClientProgressCache.claims().subLevels() + " sub-levels • Rank #" + (ClientProgressCache.claims().rank() == 0 ? "—" : ClientProgressCache.claims().rank())
        };
        int lineY = top + 18;
        for (String line : status) {
            g.drawString(font, line, left, lineY, 0xFFECEDE5, false);
            lineY += 16;
        }
        long seconds = stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.PLAY_TIME) / 20L;
        String[] lifetime = {
            "Playtime: " + (seconds / 86400) + "d " + ((seconds / 3600) % 24) + "h " + ((seconds / 60) % 60) + "m",
            "Walked: " + String.format(java.util.Locale.ROOT, "%.2f km", stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.WALK_ONE_CM) / 100000.0),
            "Sprinted: " + String.format(java.util.Locale.ROOT, "%.2f km", stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.SPRINT_ONE_CM) / 100000.0),
            "Jumps: " + stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.JUMP),
            "Mob kills: " + stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.MOB_KILLS),
            "Player kills: " + stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.PLAYER_KILLS),
            "Deaths: " + stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.DEATHS),
            "Damage dealt: " + String.format(java.util.Locale.ROOT, "%.1f", stats.getValue(net.minecraft.stats.Stats.CUSTOM, net.minecraft.stats.Stats.DAMAGE_DEALT) / 10.0)
        };
        lineY = top + 18;
        for (String line : lifetime) {
            g.drawString(font, line, right, lineY, 0xFFECEDE5, false);
            lineY += 16;
        }
        int residentY = y + 307;
        g.drawString(font, "NEARBY MCA RESIDENTS", x + 30, residentY, 0xFF65D6C4, false);
        var residents = ClientProgressCache.nearbyResidents();
        if (residents.isEmpty()) {
            String message = "No MCA residents nearby, or MCA is not installed.";
            g.drawString(font, message, x + 30, residentY + 35, 0xFFB8C2B4, false);
        } else {
            int shown = 0;
            for (String resident : residents.stream().limit(3).toList()) {
                String[] fields = resident.split("\\|", -1);
                String name = fields.length > 0 ? fields[0] : "Unknown";
                String profession = fields.length > 1 ? fields[1] : "Unknown profession";
                String age = fields.length > 2 ? fields[2] : "Unknown age";
                String personality = fields.length > 3 ? fields[3] : "";
                String married = fields.length > 4 && Boolean.parseBoolean(fields[4]) ? " • Married" : "";
                String summary = name + " • " + profession + " • " + age + (personality.isBlank() ? "" : " • " + personality) + married;
                g.drawString(font, font.plainSubstrByWidth(summary, PANEL_WIDTH - 64), x + 30, residentY + 35 + shown * 13, 0xFFECEDE5, false);
                shown++;
            }
        }
    }

    private static long totalProduction(List<String> entries) {
        long total = 0L;
        for (String entry : entries) {
            int separator = entry.lastIndexOf('=');
            if (separator < 0) continue;
            try { total += Long.parseLong(entry.substring(separator + 1)); }
            catch (NumberFormatException ignored) {}
        }
        return total;
    }

    private void renderIndustry(GuiGraphics g, int x, int y) {
        g.drawString(font, "INDUSTRY & MANUFACTURING", x + 28, y + 119, 0xFFE8C58A, false);
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var stats = player.getStats();
        int left = x + 30, right = x + PANEL_WIDTH - 30;
        long crafted = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
            .mapToLong(item -> stats.getValue(net.minecraft.stats.Stats.ITEM_CRAFTED, item)).sum();
        long mined = net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream()
            .mapToLong(block -> stats.getValue(net.minecraft.stats.Stats.BLOCK_MINED, block)).sum();
        g.drawString(font, "Items crafted: " + crafted, left, y + 151, 0xFFECEDE5, false);
        g.drawString(font, "Blocks mined: " + mined, left + 220, y + 151, 0xFFECEDE5, false);
        long machineOutput = totalProduction(ClientProgressCache.machineProduction());
        long colonyOutput = totalProduction(ClientProgressCache.colonyProduction());
        g.drawString(font, "Machine output: " + machineOutput + " items", left, y + 166, 0xFF65D6C4, false);
        g.drawString(font, "Colony output: " + colonyOutput + " items", left + 250, y + 166, 0xFFE8C58A, false);
        g.drawString(font, "TOP CRAFTED ITEMS", left, y + 181, 0xFF65D6C4, false);
        var top = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
            .map(item -> new java.util.AbstractMap.SimpleEntry<>(item,
                stats.getValue(net.minecraft.stats.Stats.ITEM_CRAFTED, item)))
            .filter(entry -> entry.getValue() > 0)
            .sorted(java.util.Map.Entry.<net.minecraft.world.item.Item, Integer>comparingByValue().reversed())
            .limit(12).toList();
        g.enableScissor(left, y + 194, right, y + 356);
        int rowY = y + 200 - scroll;
        for (var entry : top) {
            if (rowY + 25 > y + 194 && rowY < y + 356) {
                g.fill(left, rowY, right, rowY + 22, 0xFF2E4035);
                String name = entry.getKey().getDescription().getString();
                g.drawString(font, font.plainSubstrByWidth(name, 360), left + 10, rowY + 7, 0xFFECEDE5, false);
                String count = entry.getValue().toString();
                g.drawString(font, count, right - font.width(count) - 12, rowY + 7, 0xFF65D6C4, false);
            }
            rowY += 26;
        }
        g.disableScissor();
        if (top.isEmpty()) g.drawString(font, "No crafting statistics recorded yet.", left, y + 207, 0xFFB8C2B4, false);
        g.drawString(font, "Create machine output is tracked separately for colony industrial milestones.",
            left, y + 365, 0xFFB8C2B4, false);
    }

    private void renderTechnology(GuiGraphics g, int x, int y) {
        g.drawString(font, "TECHNOLOGY & RESEARCH", x + 28, y + 119, 0xFFE8C58A, false);
        g.drawString(font, "Current era: " + Era.byTier(ClientProgressCache.eraTier()).displayName(),
            x + 30, y + 146, 0xFFECEDE5, false);
        g.drawString(font, "CORE TECHNOLOGY PATH", x + 30, y + 171, 0xFF65D6C4, false);
        int rowY = y + 190 - scroll;
        g.enableScissor(x + 28, y + 184, x + PANEL_WIDTH - 28, y + 356);
        for (ObjectiveDefinition objective : ObjectiveRegistry.all().stream()
            .filter(o -> o.category() != ObjectiveCategory.OPTIONAL)
            .filter(o -> ClientProgressCache.questAvailable(o.id()))
            .sorted(java.util.Comparator.comparingInt(o -> o.era().tier())).toList()) {
            boolean complete = ClientProgressCache.complete(objective.id());
            boolean unlocked = objective.prerequisites().stream().allMatch(ClientProgressCache::complete);
            if (rowY + 30 > y + 184 && rowY < y + 356) {
                g.fill(x + 30, rowY, x + PANEL_WIDTH - 30, rowY + 27,
                    complete ? 0xFF24483B : unlocked ? 0xFF2E4035 : 0xFF202C25);
                g.drawString(font, objective.title(), x + 42, rowY + 8, 0xFFECEDE5, false);
                String state = complete ? "UNLOCKED" : unlocked ? "AVAILABLE" : "LOCKED";
                g.drawString(font, state, x + PANEL_WIDTH - 120, rowY + 8,
                    complete ? 0xFF63D9A8 : unlocked ? 0xFF65D6C4 : 0xFFB8C2B4, false);
            }
            rowY += 31;
        }
        g.disableScissor();
        g.drawString(font, "Locked technologies unlock automatically when their prerequisites are completed.",
            x + 28, y + 365, 0xFFB8C2B4, false);
    }

    private void renderAchievements(GuiGraphics g, int x, int y) {
        long completed = ObjectiveRegistry.all().stream().filter(o -> ClientProgressCache.complete(o.id())).count();
        long optional = ObjectiveRegistry.all().stream().filter(o -> o.category() == ObjectiveCategory.OPTIONAL
            && ClientProgressCache.complete(o.id())).count();
        g.drawString(font, "ACHIEVEMENTS & MILESTONES", x + 28, y + 119, 0xFFE8C58A, false);
        g.drawString(font, "Completed objectives: " + completed, x + 30, y + 149, 0xFFECEDE5, false);
        g.drawString(font, "Optional achievements: " + optional, x + 260, y + 149, 0xFFECEDE5, false);
        g.drawString(font, "DISCOVERIES RECORDED: " + ClientProgressCache.discoveryCount(),
            x + 30, y + 169, 0xFFECEDE5, false);
        g.drawString(font, "EARNED MILESTONES", x + 30, y + 195, 0xFF65D6C4, false);
        int rowY = y + 214 - scroll;
        g.enableScissor(x + 28, y + 207, x + PANEL_WIDTH - 28, y + 356);
        for (ObjectiveDefinition objective : ObjectiveRegistry.all().stream()
            .filter(o -> ClientProgressCache.complete(o.id()))
            .sorted(java.util.Comparator.comparingInt(o -> o.era().tier())).toList()) {
            if (rowY + 24 > y + 207 && rowY < y + 356) {
                g.fill(x + 30, rowY, x + PANEL_WIDTH - 30, rowY + 21, 0xFF2E4035);
                g.drawString(font, objective.title(), x + 42, rowY + 6, 0xFF63D9A8, false);
                g.drawString(font, "+" + objective.reward().experiencePoints() + " XP",
                    x + PANEL_WIDTH - 110, rowY + 6, 0xFFE8C58A, false);
            }
            rowY += 25;
        }
        g.disableScissor();
        if (completed == 0) g.drawString(font, "Your first completed milestone will appear here.",
            x + 30, y + 219, 0xFFB8C2B4, false);
    }

    private void renderDiscoveries(GuiGraphics g, int x, int y) {
        g.drawString(font, "DISCOVERY JOURNAL", x + 28, y + 119, 0xFFE8C58A, false);
        g.drawString(font, "Recorded discoveries: " + ClientProgressCache.discoveryCount(), x + 28, y + 153, 0xFFFFFFFF, false);
        int lineY = y + 180 - scroll;
        g.enableScissor(x + 24, y + 170, x + PANEL_WIDTH - 24, y + 356);
        for (String id : ClientProgressCache.discoveries().stream().sorted().toList()) {
            if (lineY + 14 > y + 170 && lineY < y + 356) {
                String display = id.replace(':', '/').replace('_', ' ').replace('-', ' ');
                g.drawString(font, "•  " + font.plainSubstrByWidth(display, PANEL_WIDTH - 80),
                    x + 34, lineY, 0xFFECEDE5, false);
            }
            lineY += 16;
        }
        g.disableScissor();
        if (ClientProgressCache.discoveryCount() == 0) {
            g.drawString(font, "No discoveries recorded yet.", x + 28, y + 180, 0xFFB8C2B4, false);
        }
    }

    private void renderMessages(GuiGraphics g, int x, int y) {
        g.drawString(font, "INCOMING TRANSMISSION", x + 28, y + 119, 0xFFE8C58A, false);
        String id = ClientProgressCache.contractId();
        DailyContract contract = DailyContractService.get(id);
        int left = x + 24, right = x + PANEL_WIDTH - 24;
        g.fill(left, y + 130, right, y + 362, 0xFF182820);
        g.fill(left + 1, y + 131, right - 1, y + 132, 0xFF526B55);
        if (contract == null) {
            g.fill(left + 14, y + 146, right - 14, y + 205, 0xFF2E4035);
            g.drawString(font, "CONTACT NETWORK", left + 26, y + 157, 0xFF65D6C4, false);
            g.drawWordWrap(font, Component.literal("No trader or dealer has contacted you yet. New offers will appear here when a contact becomes available."),
                left + 26, y + 174, 610, 0xFFECEDE5);
            return;
        }

        // Incoming trader/dealer message bubble.
        g.fill(left + 14, y + 143, left + 430, y + 218, 0xFF2E4035);
        g.fill(left + 14, y + 143, left + 18, y + 218, 0xFF49C7A5);
        g.drawString(font, contract.persona() + "  •  " + contract.title(),
            left + 28, y + 153, 0xFFE8C58A, false);
        g.drawWordWrap(font, Component.literal(contract.description()),
            left + 28, y + 171, 382, 0xFFECEDE5);
        g.drawString(font, "OFFER  •  " + contract.rewardExperience() + " XP",
            left + 28, y + 204, 0xFF65D6C4, false);
        if (contract.requiredItemId() != null) {
            var itemId = ResourceLocation.tryParse(contract.requiredItemId());
            String itemName = itemId == null ? contract.requiredItemId()
                : BuiltInRegistries.ITEM.get(itemId).getDescription().getString();
            g.drawString(font, "REQUEST  •  " + contract.targetCount() + " × " + itemName,
                left + 448, y + 153, 0xFFB8C2B4, false);
        }

        // Player's predetermined response appears as a separate outgoing bubble.
        boolean accepted = ClientProgressCache.contractAccepted();
        boolean declined = ClientProgressCache.contractDeclined();
        boolean complete = ClientProgressCache.contractComplete();
        if (accepted || declined || complete) {
            String reply = complete ? contract.completedReply()
                : declined ? contract.declinedReply() : contract.acceptedReply();
            g.fill(right - 330, y + 228, right - 14, y + 270, 0xFF24564F);
            g.fill(right - 18, y + 228, right - 14, y + 270, 0xFFB88952);
            g.drawString(font, "YOU", right - 314, y + 235, 0xFFE8C58A, false);
            g.drawWordWrap(font, Component.literal(reply), right - 314, y + 248, 280, 0xFFFFFFFF);
        } else {
            g.drawString(font, "YOUR RESPONSE", left + 14, y + 239, 0xFFB8C2B4, false);
            g.fill(left + 14, y + 258, left + 166, y + 284, 0xFF24564F);
            g.drawString(font, "ACCEPT OFFER", left + 29, y + 267, 0xFFFFFFFF, false);
            g.fill(left + 176, y + 258, left + 328, y + 284, 0xFF354238);
            g.drawString(font, "DECLINE", left + 218, y + 267, 0xFFECEDE5, false);
        }

        String status = complete ? "DEAL COMPLETED"
            : declined ? "OFFER DECLINED" : accepted ? "DELIVERY IN PROGRESS" : "AWAITING YOUR REPLY";
        g.drawString(font, status, left + 14, y + 309, complete ? 0xFF63D9A8 : 0xFF65D6C4, false);
        if (accepted && !complete) {
            int barX = left + 190, barY = y + 310, barW = 300;
            g.fill(barX, barY, barX + barW, barY + 7, 0xFF101812);
            int fill = contract.targetCount() <= 0 ? 0 : Math.min(barW,
                (int) (barW * (double) ClientProgressCache.contractProgress() / contract.targetCount()));
            if (fill > 0) g.fill(barX, barY, barX + fill, barY + 7, 0xFF49C7A5);
            g.drawString(font, ClientProgressCache.contractProgress() + "/" + contract.targetCount(),
                barX + barW + 10, barY - 3, 0xFFECEDE5, false);
            if (contract.requiredItemId() != null) {
                g.fill(right - 166, y + 330, right - 14, y + 354, 0xFF24564F);
                g.drawString(font, "SEND THE GOODS", right - 151, y + 337, 0xFFFFFFFF, false);
            }
        }
        g.drawString(font, "Optional trade • Your core civilisation progression is unaffected.",
            left + 14, y + 348, 0xFFB8C2B4, false);
    }

    private void section(GuiGraphics g, int x, int y, String title, String body) {
        g.drawString(font, title, x + 28, y + 119, 0xFFE8C58A, false);
        g.drawWordWrap(font, Component.literal(body), x + 28, y + 153, 690, 0xFFECEDE5);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float scale = uiScale();
        mouseX /= scale; mouseY /= scale;
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int virtualWidth = (int) (width / scale), virtualHeight = (int) (height / scale);
        int panelX = (virtualWidth - PANEL_WIDTH) / 2, panelY = (virtualHeight - PANEL_HEIGHT) / 2;
        if ("ADMIN CONFIG".equals(tab)) {
            if (!ClientProgressCache.canManageConfig()) return true;
            if (mouseX >= panelX + PANEL_WIDTH - 132 && mouseX <= panelX + PANEL_WIDTH - 42) {
                int row = (int)((mouseY - (panelY + 166)) / 34);
                if (row >= 0 && row < 6) {
                    String[] keys = {"coreProgression", "discovery", "dailyContracts", "manufacturing",
                        "totalWarAndDomination", "militaryIntegrations"};
                    boolean[] values = {ClientProgressCache.coreProgressionEnabled(),
                        ClientProgressCache.discoveryEnabled(), ClientProgressCache.dailyContractsEnabled(),
                        ClientProgressCache.manufacturingEnabled(), ClientProgressCache.totalWarEnabled(),
                        ClientProgressCache.militaryIntegrationsEnabled()};
                    PacketDistributor.sendToServer(new ConfigActionPayload(keys[row], !values[row]));
                    return true;
                }
            }
            return true;
        }
        if ("MESSAGES".equals(tab)) {
            if (!ClientProgressCache.contractAccepted() && !ClientProgressCache.contractDeclined()
                && !ClientProgressCache.contractComplete() && !ClientProgressCache.contractId().isBlank()) {
                if (mouseX >= panelX + 38 && mouseX <= panelX + 190
                    && mouseY >= panelY + 258 && mouseY <= panelY + 284) {
                    sendContractAction(ContractActionPayload.Action.ACCEPT); return true;
                }
                if (mouseX >= panelX + 200 && mouseX <= panelX + 352
                    && mouseY >= panelY + 258 && mouseY <= panelY + 284) {
                    sendContractAction(ContractActionPayload.Action.DECLINE); return true;
                }
            }
            DailyContract contract = DailyContractService.get(ClientProgressCache.contractId());
            if (ClientProgressCache.contractAccepted() && !ClientProgressCache.contractComplete()
                && contract != null && contract.requiredItemId() != null
                && mouseX >= panelX +  (PANEL_WIDTH - 190) && mouseX <= panelX + (PANEL_WIDTH - 38)
                && mouseY >= panelY + 330 && mouseY <= panelY + 354) {
                sendContractAction(ContractActionPayload.Action.DELIVER);
                return true;
            }
            return false;
        }
        if (!"OBJECTIVES".equals(tab) && !"ACTIVE QUESTS".equals(tab)) return false;
        if (selected != null && selected.skippable() && !ClientProgressCache.complete(selected.id())
            && selected.prerequisites().stream().allMatch(ClientProgressCache::complete)) {
            int detailLeft = panelX + 454;
            if (mouseX >= detailLeft + 14 && mouseX <= detailLeft + 324
                && mouseY >= panelY + 302 && mouseY <= panelY + 326) {
                issueCommand("gocreate skip " + selected.id());
                return true;
            }
        }
        if ("ACTIVE QUESTS".equals(tab)) return true;
        int x = panelX + 24, y = panelY;
        if (mouseY >= y + 130 && mouseY <= y + 151) {
            if (mouseX >= x && mouseX <= x + 90) { optionalObjectives = false; selected = null; scroll = 0; detailScroll = 0; return true; }
            if (mouseX >= x + 96 && mouseX <= x + 196) { optionalObjectives = true; selected = null; scroll = 0; detailScroll = 0; return true; }
        }
        int rowY = y + 160 - scroll;
        String lastChapter = "";
        for (ObjectiveDefinition objective : visibleObjectives()) {
            String chapter = chapterLabel(objective);
            if (!chapter.equals(lastChapter)) { lastChapter = chapter; rowY += 19; }
            if (mouseX >= x && mouseX <= x + 414 && mouseY >= rowY && mouseY <= rowY + 41) {
                selected = objective; detailScroll = 0; return true;
            }
            rowY += ROW_HEIGHT;
        }
        return false;
    }

    private void sendContractAction(ContractActionPayload.Action action) {
        PacketDistributor.sendToServer(new ContractActionPayload(action));
    }

    private void issueCommand(String command) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.sendCommand(command);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        float scale = uiScale();
        mouseX /= scale; mouseY /= scale; deltaY /= scale;
        int virtualWidth = (int) (width / scale), virtualHeight = (int) (height / scale);
        if ("ACTIVE QUESTS".equals(tab)) {
            int contentHeight = ObjectiveRegistry.all().stream()
                .filter(o -> o.category() != ObjectiveCategory.OPTIONAL)
                .filter(o -> ClientProgressCache.questAvailable(o.id()))
                .filter(o -> !ClientProgressCache.complete(o.id()))
                .filter(o -> o.prerequisites().stream().allMatch(ClientProgressCache::complete)).toList().size() * 47;
            if (ClientProgressCache.contractAccepted() && !ClientProgressCache.contractComplete()
                && DailyContractService.get(ClientProgressCache.contractId()) != null) contentHeight += 47;
            scroll = Math.max(0, Math.min(Math.max(0, contentHeight - 205), scroll - (int)(deltaY * 24)));
            return true;
        }
        if ("INDUSTRY".equals(tab) || "TECHNOLOGY".equals(tab) || "ACHIEVEMENTS".equals(tab)
            || "CIVILISATION".equals(tab) || "DISCOVERIES".equals(tab)) {
            int contentHeight = switch (tab) {
                case "INDUSTRY" -> 12 * 26;
                case "TECHNOLOGY" -> (int) ObjectiveRegistry.all().stream()
                    .filter(o -> o.category() != ObjectiveCategory.OPTIONAL && ClientProgressCache.questAvailable(o.id())).count() * 31;
                case "ACHIEVEMENTS" -> (int) ObjectiveRegistry.all().stream().filter(o -> ClientProgressCache.complete(o.id())).count() * 25;
                case "CIVILISATION" -> (int) ObjectiveRegistry.all().stream().filter(o -> o.category() != ObjectiveCategory.OPTIONAL).count() * 29 + 190;
                case "DISCOVERIES" -> ClientProgressCache.discoveryCount() * 16;
                default -> 0;
            };
            scroll = Math.max(0, Math.min(Math.max(0, contentHeight - 160), scroll - (int)(deltaY * 24)));
            return true;
        }
        if ("OBJECTIVES".equals(tab)) {
            int panelX = (virtualWidth - PANEL_WIDTH) / 2, panelY = (virtualHeight - PANEL_HEIGHT) / 2;
            int detailLeft = panelX + 454;
            var details = selected == null ? null : QuestContentRegistry.details(selected.id()).orElse(null);
            if (details != null && mouseX >= detailLeft && mouseX <= panelX + PANEL_WIDTH - 24
                && mouseY >= panelY + 225 && mouseY <= panelY + 301) {
                int contentHeight = 0;
                int index = 1;
                for (String step : details.steps()) {
                    contentHeight += font.split(Component.literal(index++ + ". " + step), 300).size() * 10 + 2;
                }
                int maxDetailScroll = Math.max(0, contentHeight - 76);
                detailScroll = Math.max(0, Math.min(maxDetailScroll, detailScroll - (int) (deltaY * 16)));
                return true;
            }
            int contentHeight = 0;
            String previousChapter = "";
            for (ObjectiveDefinition objective : visibleObjectives()) {
                String chapter = chapterLabel(objective);
                if (!chapter.equals(previousChapter)) {
                    previousChapter = chapter;
                    contentHeight += 19;
                }
                contentHeight += ROW_HEIGHT;
            }
            int maxScroll = Math.max(0, contentHeight - 205);
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (deltaY * 24)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public void onClose() {
        if (parentScreen != null) Minecraft.getInstance().setScreen(parentScreen);
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
