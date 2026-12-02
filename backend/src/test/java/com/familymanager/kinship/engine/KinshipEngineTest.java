
package com.familymanager.kinship.engine;

import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.engine.KinshipEngine;
import com.familymanager.modules.kinship.enums.KinshipType;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.enums.RelationshipType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KinshipEngineTest {

    private KinshipEngine kinshipEngine;

    private final UUID selfId = UUID.randomUUID();
    private final UUID fatherId = UUID.randomUUID();
    private final UUID motherId = UUID.randomUUID();
    private final UUID siblingId = UUID.randomUUID();
    private final UUID stepMotherId = UUID.randomUUID();
    private final UUID stepChildId = UUID.randomUUID();
    private final UUID spouseId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        kinshipEngine = new KinshipEngine();
    }

    @Test
    void shouldIdentifySelf() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);

        List<KinshipResult> results = calculate(
                List.of(self),
                List.of(),
                List.of()
        );

        assertContains(results, selfId, KinshipType.SELF);
    }

    @Test
    void shouldIdentifyFatherAndMother() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember mother = member(motherId, "Mother", Gender.FEMALE);

        List<Relationship> relationships = List.of(
                parent(father, self),
                parent(mother, self)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, mother),
                relationships,
                List.of()
        );

        assertContains(results, fatherId, KinshipType.FATHER);
        assertContains(results, motherId, KinshipType.MOTHER);
    }

    @Test
    void shouldInferSiblingFromSharedParent() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember sibling = member(siblingId, "Sister", Gender.FEMALE);

        List<Relationship> relationships = List.of(
                parent(father, self),
                parent(father, sibling)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, sibling),
                relationships,
                List.of()
        );

        assertContains(results, siblingId, KinshipType.SISTER);
    }

    @Test
    void shouldIdentifyStepMotherThroughActiveMarriage() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember stepMother =
                member(stepMotherId, "Step Mother", Gender.FEMALE);

        List<Relationship> relationships = List.of(
                parent(father, self)
        );

        List<Marriage> marriages = List.of(
                marriage(father, stepMother, MarriageStatus.ACTIVE)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, stepMother),
                relationships,
                marriages
        );

        assertContains(results, stepMotherId, KinshipType.STEP_MOTHER);
    }

    @Test
    void shouldIdentifyStepSonThroughActiveMarriage() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember spouse = member(spouseId, "Spouse", Gender.FEMALE);
        FamilyMember child = member(stepChildId, "Step Son", Gender.MALE);

        List<Relationship> relationships = List.of(
                parent(spouse, child)
        );

        List<Marriage> marriages = List.of(
                marriage(self, spouse, MarriageStatus.ACTIVE)
        );

        List<KinshipResult> results = calculate(
                List.of(self, spouse, child),
                relationships,
                marriages
        );

        assertContains(results, child.getId(), KinshipType.STEP_SON);
    }

    @Test
    void shouldIdentifyStepSisterThroughParentsCurrentSpouse() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember stepMother =
                member(stepMotherId, "Step Mother", Gender.FEMALE);
        FamilyMember stepSister =
                member(siblingId, "Step Sister", Gender.FEMALE);

        List<Relationship> relationships = List.of(
                parent(father, self),
                parent(stepMother, stepSister)
        );

        List<Marriage> marriages = List.of(
                marriage(father, stepMother, MarriageStatus.ACTIVE)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, stepMother, stepSister),
                relationships,
                marriages
        );

        assertContains(results, siblingId, KinshipType.STEP_SISTER);
    }

    @Test
    void shouldNotClassifyBiologicalSiblingAsStepSibling() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember stepMother =
                member(stepMotherId, "Step Mother", Gender.FEMALE);
        FamilyMember sister = member(siblingId, "Sister", Gender.FEMALE);

        List<Relationship> relationships = List.of(
                parent(father, self),
                parent(father, sister),
                parent(stepMother, sister)
        );

        List<Marriage> marriages = List.of(
                marriage(father, stepMother, MarriageStatus.ACTIVE)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, stepMother, sister),
                relationships,
                marriages
        );

        assertContains(results, siblingId, KinshipType.SISTER);
        assertNotContains(results, siblingId, KinshipType.STEP_SISTER);
    }

    @Test
    void shouldNotCreateStepRelationshipsFromDivorcedMarriage() {
        FamilyMember self = member(selfId, "Self", Gender.MALE);
        FamilyMember father = member(fatherId, "Father", Gender.MALE);
        FamilyMember stepMother =
                member(stepMotherId, "Former Step Mother", Gender.FEMALE);
        FamilyMember stepChild =
                member(stepChildId, "Former Step Child", Gender.MALE);

        List<Relationship> relationships = List.of(
                parent(father, self),
                parent(stepMother, stepChild)
        );

        List<Marriage> marriages = List.of(
                marriage(father, stepMother, MarriageStatus.DIVORCED)
        );

        List<KinshipResult> results = calculate(
                List.of(self, father, stepMother, stepChild),
                relationships,
                marriages
        );

        assertNotContains(results, stepMotherId, KinshipType.STEP_MOTHER);
        assertNotContains(results, stepChildId, KinshipType.STEP_SON);
    }

    private List<KinshipResult> calculate(
            List<FamilyMember> members,
            List<Relationship> relationships,
            List<Marriage> marriages
    ) {
        return kinshipEngine.calculate(
                selfId,
                members,
                relationships,
                marriages
        );
    }

    private FamilyMember member(
            UUID id,
            String name,
            Gender gender
    ) {
        FamilyMember member = mock(FamilyMember.class);

        when(member.getId()).thenReturn(id);
        when(member.getFullName()).thenReturn(name);
        when(member.getGender()).thenReturn(gender);

        return member;
    }

    private Relationship parent(
            FamilyMember parent,
            FamilyMember child
    ) {
        Relationship relationship = mock(Relationship.class);

        when(relationship.getSourceMember()).thenReturn(parent);
        when(relationship.getTargetMember()).thenReturn(child);
        when(relationship.getRelationshipType())
                .thenReturn(RelationshipType.PARENT_OF);

        return relationship;
    }

    private Marriage marriage(
            FamilyMember first,
            FamilyMember second,
            MarriageStatus status
    ) {
        Marriage marriage = mock(Marriage.class);

        when(marriage.getPartnerOne()).thenReturn(first);
        when(marriage.getPartnerTwo()).thenReturn(second);
        when(marriage.getMarriageStatus()).thenReturn(status);

        return marriage;
    }

    private void assertContains(
            List<KinshipResult> results,
            UUID memberId,
            KinshipType expected
    ) {
        KinshipResult result = findResult(results, memberId);

        assertNotNull(result, "Member should exist in kinship results");
        assertTrue(
                result.relationships().contains(expected),
                "Expected relationship: " + expected
                        + ", actual: " + result.relationships()
        );
    }

    private void assertNotContains(
            List<KinshipResult> results,
            UUID memberId,
            KinshipType unexpected
    ) {
        KinshipResult result = findResult(results, memberId);

        assertNotNull(result, "Member should exist in kinship results");
        assertFalse(
                result.relationships().contains(unexpected),
                "Unexpected relationship found: " + unexpected
        );
    }

    private KinshipResult findResult(
            List<KinshipResult> results,
            UUID memberId
    ) {
        return results.stream()
                .filter(result -> result.memberId().equals(memberId))
                .findFirst()
                .orElse(null);
    }
}
