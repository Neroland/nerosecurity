package za.co.neroland.nerosecurity.installation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerosecurity.access.AccessAction;
import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.access.AccessQuery;
import za.co.neroland.nerosecurity.access.AccessResolver;
import za.co.neroland.nerosecurity.access.MembershipSource;

/**
 * The member edit rule. Together with the lockdown tests in the resolver test this is the proof that a
 * MEMBER can never lock out the OWNER: no path lowers an owner's level, no path removes an owner, and
 * lockdown never binds an owner.
 */
class InstallationServiceRulesTest {

    private static final AccessLevel PUBLIC = AccessLevel.PUBLIC;
    private static final AccessLevel MEMBER = AccessLevel.MEMBER;
    private static final AccessLevel OFFICER = AccessLevel.OFFICER;
    private static final AccessLevel OWNER = AccessLevel.OWNER;

    @Test
    void memberCannotReachTheEditPathAtAll() {
        UUID owner = UUID.randomUUID();
        UUID member = UUID.randomUUID();
        SecurityInstallations store = new SecurityInstallations();
        Installation installation = store.create(owner, "Test",
                new DevicePos(Identifier.fromNamespaceAndPath("minecraft", "overworld"), BlockPos.ZERO), 0L, 8)
                .installation();
        store.setMember(installation.id(), member, MEMBER, 64);
        AccessResolver resolver = new AccessResolver(() -> List.of(MembershipSource.INSTANCE), (s, a) -> false, () -> true);
        assertFalse(resolver.resolve(new AccessQuery(null, member, installation, AccessAction.EDIT_MEMBERS, null),
                AccessAction.EDIT_MEMBERS.defaultMinimum).allowed());
        // Even if a member reached the rule, it would refuse every real edit; the only pair it passes
        // is the no-op "non-member stays a non-member".
        for (AccessLevel current : AccessLevel.values()) {
            for (AccessLevel next : AccessLevel.values()) {
                boolean noOp = current == PUBLIC && next == PUBLIC;
                assertEquals(noOp, InstallationService.canEdit(MEMBER, current, next), current + " -> " + next);
            }
        }
    }

    @Test
    void officerManagesMemberRowsOnly() {
        assertTrue(InstallationService.canEdit(OFFICER, PUBLIC, MEMBER), "add a member");
        assertTrue(InstallationService.canEdit(OFFICER, MEMBER, PUBLIC), "remove a member");
        assertFalse(InstallationService.canEdit(OFFICER, PUBLIC, OFFICER), "cannot add an officer");
        assertFalse(InstallationService.canEdit(OFFICER, MEMBER, OFFICER), "cannot promote to officer");
        assertFalse(InstallationService.canEdit(OFFICER, OFFICER, PUBLIC), "cannot remove an officer");
        assertFalse(InstallationService.canEdit(OFFICER, OFFICER, MEMBER), "cannot demote an officer");
        assertFalse(InstallationService.canEdit(OFFICER, OWNER, PUBLIC), "cannot touch an owner");
    }

    @Test
    void ownerDoesEverythingButCreateOrTouchOwners() {
        assertTrue(InstallationService.canEdit(OWNER, PUBLIC, OFFICER));
        assertTrue(InstallationService.canEdit(OWNER, MEMBER, OFFICER));
        assertTrue(InstallationService.canEdit(OWNER, OFFICER, MEMBER));
        assertTrue(InstallationService.canEdit(OWNER, OFFICER, PUBLIC));
        assertFalse(InstallationService.canEdit(OWNER, MEMBER, OWNER), "owner-set edits are not a member edit");
        assertFalse(InstallationService.canEdit(OWNER, OWNER, MEMBER), "no edit lowers an owner");
        assertFalse(InstallationService.canEdit(OWNER, OWNER, PUBLIC), "no edit removes an owner");
    }

    @Test
    void noLevelCanLowerOrRemoveAnOwner() {
        for (AccessLevel actor : AccessLevel.values()) {
            for (AccessLevel next : AccessLevel.values()) {
                assertFalse(InstallationService.canEdit(actor, OWNER, next));
            }
        }
    }

    @Test
    void levelChangePayloadMayOnlyEditExistingMemberRows() {
        UUID owner = UUID.randomUUID();
        UUID member = UUID.randomUUID();
        SecurityInstallations store = new SecurityInstallations();
        Installation installation = store.create(owner, "Test",
                new DevicePos(Identifier.fromNamespaceAndPath("minecraft", "overworld"), BlockPos.ZERO), 0L, 8)
                .installation();
        store.setMember(installation.id(), member, MEMBER, 64);
        assertTrue(InstallationService.isExistingMemberRow(installation, member));
        assertFalse(InstallationService.isExistingMemberRow(installation, UUID.randomUUID()),
                "a client-chosen id that is not already a member is refused (no insertion by id)");
        assertFalse(InstallationService.isExistingMemberRow(installation, owner), "owners are not member rows");
        assertFalse(InstallationService.isExistingMemberRow(installation, null));
    }

    @Test
    void onlyBlockInteractionsCarryTheHubPositionForClaims() {
        SecurityInstallations store = new SecurityInstallations();
        Installation installation = store.create(UUID.randomUUID(), "Test",
                new DevicePos(Identifier.fromNamespaceAndPath("minecraft", "overworld"), BlockPos.ZERO), 0L, 8)
                .installation();
        assertEquals(installation.hubPos(), InstallationService.claimPosition(AccessAction.DISSOLVE, installation),
                "breaking the hub is a block interaction");
        assertEquals(installation.hubPos(), InstallationService.claimPosition(AccessAction.LINK_DEVICE, installation),
                "selecting the hub with the linking tool is a block interaction");
        for (AccessAction action : List.of(AccessAction.LOCKDOWN_TOGGLE, AccessAction.EDIT_MEMBERS,
                AccessAction.RENAME, AccessAction.SET_NOTIFY_OFFICERS)) {
            assertEquals(null, InstallationService.claimPosition(action, installation),
                    action + " is hub-level: no position, so a claim over the hub never blocks it");
        }
    }

    @Test
    void storeRefusesOwnerRowsAndSelfEditIsAServiceRule() {
        UUID owner = UUID.randomUUID();
        SecurityInstallations store = new SecurityInstallations();
        Installation installation = store.create(owner, "Test",
                new DevicePos(Identifier.fromNamespaceAndPath("minecraft", "overworld"), BlockPos.ZERO), 0L, 8)
                .installation();
        assertEquals(SecurityInstallations.MemberResult.IS_OWNER,
                store.setMember(installation.id(), owner, MEMBER, 64), "an owner never becomes a member row");
        assertEquals(SecurityInstallations.MemberResult.IS_OWNER,
                store.setMember(installation.id(), owner, PUBLIC, 64), "an owner cannot be removed as a member");
        assertTrue(installation.isOwner(owner));
    }

    @Test
    void linkingOnClaimedGroundNeedsLeaveToActThere() {
        assertFalse(InstallationService.claimRefuses(false, false), "unprotected ground: no claim rule");
        assertFalse(InstallationService.claimRefuses(false, true));
        assertFalse(InstallationService.claimRefuses(true, true), "the claim allows this player");
        assertTrue(InstallationService.claimRefuses(true, false), "someone else's claim refuses the link");
    }

    @Test
    void onlyTurretsCountTowardsTheTurretLimit() {
        List<Identifier> devices = List.of(id("bolt_turret"), id("suppressor"), id("security_camera"), id("alarm"));
        assertFalse(InstallationService.turretsFull(devices, 3));
        assertTrue(InstallationService.turretsFull(devices, 2));
        assertTrue(InstallationService.turretsFull(List.of(), 0), "a limit of 0 allows none");
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("nerosecurity", path);
    }
}
