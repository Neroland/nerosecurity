package za.co.neroland.nerosecurity.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.link.LinkAlert;
import za.co.neroland.nerolandcore.map.MapAlert;
import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.event.SecurityEvent;
import za.co.neroland.nerosecurity.event.SecurityEventType;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.map.SecurityMapAlerts;

/**
 * Located alarm alerts: the pure rules of {@link SecurityMapAlerts}, and the pipeline raising them for exactly the
 * players its stored alert goes to, at the hub, with the stored alert's phrase and nothing about who caused it.
 */
class SecurityMapAlertsTest {

    private static final UUID OWNER = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
    private static final UUID OFFICER = UUID.fromString("00000000-0000-4000-8000-0000000000a2");
    private static final UUID MEMBER = UUID.fromString("00000000-0000-4000-8000-0000000000a3");
    private static final UUID INTRUDER = UUID.fromString("00000000-0000-4000-8000-0000000000a4");

    record Raised(UUID player, MapAlert alert) {
    }

    record Cleared(UUID player, String moduleId, String id) {
    }

    static final class Recording implements SecurityMapAlerts.Sink {
        final List<Raised> raised = new ArrayList<>();
        final List<Cleared> cleared = new ArrayList<>();

        @Override
        public void raise(UUID player, MapAlert alert) {
            raised.add(new Raised(player, alert));
        }

        @Override
        public void clear(UUID player, String moduleId, String id) {
            cleared.add(new Cleared(player, moduleId, id));
        }
    }

    final FakeLinkContext ctx = new FakeLinkContext();
    final Recording sink = new Recording();
    final Installation lab;
    final DevicePos laser;
    final SecurityLinkEvents.Pipeline pipeline;

    SecurityMapAlertsTest() {
        lab = ctx.install(OWNER, "Orbital Lab", 10);
        ctx.store.setMember(lab.id(), OFFICER, AccessLevel.OFFICER, 64);
        ctx.store.setMember(lab.id(), MEMBER, AccessLevel.MEMBER, 64);
        laser = ctx.link(lab, "laser_grid_node", 123, 70, -456);
        pipeline = new SecurityLinkEvents.Pipeline(ctx, sink, () -> 200);
    }

    private void event(SecurityEventType type, UUID actor) {
        pipeline.onEvent(SecurityEvent.of(type, lab.id(), type == SecurityEventType.LASER_TRIPPED ? laser : null,
                actor, ctx.now));
    }

    // --- pure rules -------------------------------------------------------------------------------

    @Test
    void onlyAlarmBreachesAndALockdownStartingAreLocated() {
        assertTrue(SecurityMapAlerts.located(PushKind.LASER_TRIPPED));
        assertTrue(SecurityMapAlerts.located(PushKind.MOTION_DETECTED));
        assertTrue(SecurityMapAlerts.located(PushKind.DOOR_FORCED));
        assertTrue(SecurityMapAlerts.located(PushKind.CHEST_FORCED));
        assertTrue(SecurityMapAlerts.located(PushKind.DEVICE_FORCED));
        assertTrue(SecurityMapAlerts.located(PushKind.FIELD_OVERLOADED));
        assertTrue(SecurityMapAlerts.located(PushKind.LOCKDOWN_ENTERED));
        for (PushKind kind : List.of(PushKind.POWER_LOST, PushKind.FIELD_COLLAPSED, PushKind.LOCKDOWN_EXITED,
                PushKind.LOCKDOWN_AUTO_RELEASED, PushKind.ADMIN_UNLOCK, PushKind.REPEATED_DENIED, PushKind.SUMMARY)) {
            assertFalse(SecurityMapAlerts.located(kind), kind.name());
        }
        assertFalse(SecurityMapAlerts.located(null));
    }

    @Test
    void silenceEndsBreachesAndALockdownEndingEndsTheLockdownAlert() {
        assertEquals(SecurityMapAlerts.breachKinds(), SecurityMapAlerts.clearedBy(SecurityEventType.ALARM_SILENCED));
        for (SecurityEventType end : List.of(SecurityEventType.LOCKDOWN_EXITED, SecurityEventType.LOCKDOWN_AUTO_RELEASED,
                SecurityEventType.ADMIN_UNLOCK)) {
            assertEquals(Set.of(PushKind.LOCKDOWN_ENTERED), SecurityMapAlerts.clearedBy(end), end.name());
        }
        assertTrue(SecurityMapAlerts.clearedBy(SecurityEventType.LASER_TRIPPED).isEmpty());
        assertTrue(SecurityMapAlerts.clearedBy(null).isEmpty());
    }

    @Test
    void idsAreValidAndOnePerInstallationAndKind() {
        for (PushKind kind : PushKind.values()) {
            String id = SecurityMapAlerts.alertId(lab.id(), kind);
            assertTrue(id.matches("[a-z0-9_.:/-]{1,64}"), id);
        }
        assertEquals(lab.id() + "/laser_tripped", SecurityMapAlerts.alertId(lab.id(), PushKind.LASER_TRIPPED));
    }

    @Test
    void timeToLiveFollowsTheAlarmWithAFloorAndLockdownUsesCoresLongest() {
        assertEquals(SecurityMapAlerts.MIN_BREACH_TTL_SECONDS, SecurityMapAlerts.ttlSeconds(PushKind.DOOR_FORCED, 200));
        assertEquals(60, SecurityMapAlerts.ttlSeconds(PushKind.DOOR_FORCED, 1200));
        assertEquals(61, SecurityMapAlerts.ttlSeconds(PushKind.DOOR_FORCED, 1201));
        assertEquals(MapAlert.MAX_TTL, SecurityMapAlerts.ttlSeconds(PushKind.DOOR_FORCED, Integer.MAX_VALUE - 19));
        assertEquals(MapAlert.MAX_TTL, SecurityMapAlerts.ttlSeconds(PushKind.LOCKDOWN_ENTERED, 0));
    }

    @Test
    void theAlertSitsOnTheHubWithTheStoredAlertsPhrase() {
        MapAlert alert = SecurityMapAlerts.alert(lab, PushKind.LASER_TRIPPED, 60);
        assertNotNull(alert);
        assertEquals(10, alert.x());
        assertEquals(64, alert.y());
        assertEquals(0, alert.z());
        assertEquals(FakeLinkContext.OVERWORLD, alert.dimension().identifier());
        assertEquals(LinkAlert.Severity.CRITICAL, alert.severity());
        assertEquals(SecurityMapAlerts.MODULE_ID, alert.moduleId());
        assertNotNull(alert.label());
        assertFalse(alert.label().literal());
        assertEquals(PushKind.LASER_TRIPPED.phraseKey(), alert.label().text());
        assertTrue(alert.label().args().isEmpty());
        assertNull(SecurityMapAlerts.alert(lab, PushKind.POWER_LOST, 60), "not a located kind");
    }

    // --- the pipeline -----------------------------------------------------------------------------

    @Test
    void aBreachGoesToTheStoredAlertsRecipientsOnly() {
        event(SecurityEventType.LASER_TRIPPED, INTRUDER);

        assertEquals(1, sink.raised.size(), "owners only while notify-officers is off");
        Raised raised = sink.raised.get(0);
        assertEquals(OWNER, raised.player());
        assertEquals(1, ctx.alerts(OWNER).size(), "the stored alert went to the same player");
        assertTrue(ctx.alerts(MEMBER).isEmpty());
        assertEquals(SecurityMapAlerts.alertId(lab.id(), PushKind.LASER_TRIPPED), raised.alert().id());
        assertEquals(10, raised.alert().x(), "at the hub, never the tripped beam");
        // The installation id is random and may contain the digits checked below, so it is masked first.
        String text = raised.alert().toString().replace(lab.id().toString(), "{installation}");
        assertFalse(text.contains(INTRUDER.toString()) || text.contains(OWNER.toString()));
        assertFalse(text.contains("123") || text.contains("-456"));
    }

    @Test
    void officersShareItWhenNotifyOfficersIsOnAndTheActorNeverGetsIt() {
        ctx.store.setNotifyOfficers(lab.id(), true);
        event(SecurityEventType.DOOR_FORCED, OFFICER);

        assertEquals(List.of(OWNER), sink.raised.stream().map(Raised::player).toList(),
                "the officer caused it, so only the owner is told");
        sink.raised.clear();
        ctx.now += 120_000L; // past the owner's notification window
        event(SecurityEventType.CHEST_FORCED, INTRUDER);
        assertEquals(Set.of(OWNER, OFFICER), Set.copyOf(sink.raised.stream().map(Raised::player).toList()));
        assertFalse(sink.raised.stream().anyMatch(r -> r.player().equals(MEMBER)));
    }

    @Test
    void silencingClearsEveryBreachAlertForTheRecipients() {
        event(SecurityEventType.LASER_TRIPPED, INTRUDER);
        event(SecurityEventType.ALARM_SILENCED, OWNER);

        assertTrue(sink.cleared.stream().anyMatch(c -> c.player().equals(OWNER)
                && c.id().equals(SecurityMapAlerts.alertId(lab.id(), PushKind.LASER_TRIPPED))));
        assertTrue(sink.cleared.stream().allMatch(c -> c.moduleId().equals(SecurityMapAlerts.MODULE_ID)));
        assertFalse(sink.cleared.stream().anyMatch(c -> c.id().endsWith("/lockdown_entered")));
    }

    @Test
    void aLockdownIsRaisedAndClearedWhenItEnds() {
        event(SecurityEventType.LOCKDOWN_ENTERED, null);
        assertEquals(1, sink.raised.size());
        assertEquals(LinkAlert.Severity.CRITICAL, sink.raised.get(0).alert().severity());
        assertEquals(MapAlert.MAX_TTL, sink.raised.get(0).alert().ttlSeconds());

        event(SecurityEventType.LOCKDOWN_EXITED, OWNER);
        assertEquals(1, sink.raised.size(), "the end of a lockdown is not itself located");
        assertTrue(sink.cleared.stream().anyMatch(c -> c.player().equals(OWNER)
                && c.id().equals(SecurityMapAlerts.alertId(lab.id(), PushKind.LOCKDOWN_ENTERED))));
    }

    @Test
    void warningsThatAreNotAlarmsAreNotLocated() {
        event(SecurityEventType.POWER_LOST, null);
        assertEquals(1, ctx.alerts(OWNER).size(), "the stored alert is unchanged");
        assertTrue(sink.raised.isEmpty());
    }

    @Test
    void noMapAlertWhileNotificationsAreOffButEndsStillClear() {
        ctx.settings = ctx.settings.withSwitches(true, false, true, true, true);
        event(SecurityEventType.LASER_TRIPPED, INTRUDER);
        assertTrue(sink.raised.isEmpty());
        event(SecurityEventType.ALARM_SILENCED, OWNER);
        assertFalse(sink.cleared.isEmpty());
    }
}
