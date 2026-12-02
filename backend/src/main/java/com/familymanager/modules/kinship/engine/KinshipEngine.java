
package com.familymanager.modules.kinship.engine;

import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.enums.KinshipType;
import com.familymanager.modules.kinship.rules.KinshipRules;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.enums.RelationshipType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class KinshipEngine {

    public List<KinshipResult> calculate(
            UUID selfId,
            List<FamilyMember> members,
            List<Relationship> relationships,
            List<Marriage> marriages
    ) {
        Map<UUID, FamilyMember> memberMap = new HashMap<>();

        for (FamilyMember member : members) {
            memberMap.put(member.getId(), member);
        }

        if (!memberMap.containsKey(selfId)) {
            throw new IllegalArgumentException(
                    "Self profile was not found in the family data."
            );
        }

        Map<UUID, Set<UUID>> parents = new HashMap<>();
        Map<UUID, Set<UUID>> children = new HashMap<>();
        Map<UUID, Set<UUID>> siblings = new HashMap<>();
        Map<UUID, Set<UUID>> spouses = new HashMap<>();

        buildFamilyRelationships(
                relationships,
                memberMap,
                parents,
                children,
                siblings
        );

        inferSiblingsFromSharedParents(children, siblings);

        buildActiveSpouseRelationships(
                marriages,
                memberMap,
                spouses
        );

        List<KinshipResult> results = new ArrayList<>();

        for (FamilyMember member : members) {

            UUID memberId = member.getId();
            Set<KinshipType> types = new LinkedHashSet<>();

            if (memberId.equals(selfId)) {
                types.add(KinshipType.SELF);
            } else {
                calculateDirectRelations(
                        member,
                        memberId,
                        selfId,
                        parents,
                        children,
                        siblings,
                        spouses,
                        types
                );

                calculateExtendedRelations(
                        member,
                        memberId,
                        selfId,
                        parents,
                        children,
                        siblings,
                        memberMap,
                        types
                );

                calculateInLawRelations(
                        memberId,
                        selfId,
                        parents,
                        siblings,
                        spouses,
                        memberMap,
                        types
                );

                calculateStepRelations(
                        member,
                        memberId,
                        selfId,
                        parents,
                        children,
                        siblings,
                        spouses,
                        types
                );
            }

            results.add(new KinshipResult(
                    memberId,
                    member.getFullName(),
                    List.copyOf(types)
            ));
        }

        return results;
    }

    private void buildFamilyRelationships(
            List<Relationship> relationships,
            Map<UUID, FamilyMember> memberMap,
            Map<UUID, Set<UUID>> parents,
            Map<UUID, Set<UUID>> children,
            Map<UUID, Set<UUID>> siblings
    ) {
        for (Relationship relationship : relationships) {

            UUID sourceId = relationship.getSourceMember().getId();
            UUID targetId = relationship.getTargetMember().getId();

            // Ignore relationships involving unavailable members.
            if (!memberMap.containsKey(sourceId)
                    || !memberMap.containsKey(targetId)) {
                continue;
            }

            if (relationship.getRelationshipType()
                    == RelationshipType.PARENT_OF) {

                parents.computeIfAbsent(targetId, key -> new HashSet<>())
                        .add(sourceId);

                children.computeIfAbsent(sourceId, key -> new HashSet<>())
                        .add(targetId);
            }

            if (relationship.getRelationshipType()
                    == RelationshipType.SIBLING_OF) {

                siblings.computeIfAbsent(sourceId, key -> new HashSet<>())
                        .add(targetId);

                siblings.computeIfAbsent(targetId, key -> new HashSet<>())
                        .add(sourceId);
            }
        }
    }

    private void inferSiblingsFromSharedParents(
            Map<UUID, Set<UUID>> children,
            Map<UUID, Set<UUID>> siblings
    ) {
        for (Set<UUID> childrenOfParent : children.values()) {

            List<UUID> childList = new ArrayList<>(childrenOfParent);

            for (int i = 0; i < childList.size(); i++) {
                for (int j = i + 1; j < childList.size(); j++) {

                    UUID first = childList.get(i);
                    UUID second = childList.get(j);

                    siblings.computeIfAbsent(first, key -> new HashSet<>())
                            .add(second);

                    siblings.computeIfAbsent(second, key -> new HashSet<>())
                            .add(first);
                }
            }
        }
    }

    private void buildActiveSpouseRelationships(
            List<Marriage> marriages,
            Map<UUID, FamilyMember> memberMap,
            Map<UUID, Set<UUID>> spouses
    ) {
        for (Marriage marriage : marriages) {

            // Historical marriages do not count as current spouses.
            if (marriage.getMarriageStatus() != MarriageStatus.ACTIVE) {
                continue;
            }

            UUID first = marriage.getPartnerOne().getId();
            UUID second = marriage.getPartnerTwo().getId();

            if (!memberMap.containsKey(first)
                    || !memberMap.containsKey(second)) {
                continue;
            }

            spouses.computeIfAbsent(first, key -> new HashSet<>())
                    .add(second);

            spouses.computeIfAbsent(second, key -> new HashSet<>())
                    .add(first);
        }
    }

    private void calculateDirectRelations(
            FamilyMember member,
            UUID memberId,
            UUID selfId,
            Map<UUID, Set<UUID>> parents,
            Map<UUID, Set<UUID>> children,
            Map<UUID, Set<UUID>> siblings,
            Map<UUID, Set<UUID>> spouses,
            Set<KinshipType> types
    ) {
        if (parents.getOrDefault(selfId, Set.of()).contains(memberId)) {
            add(types, KinshipRules.parentType(member.getGender()));
        }

        if (children.getOrDefault(selfId, Set.of()).contains(memberId)) {
            add(types, KinshipRules.childType(member.getGender()));
        }

        if (siblings.getOrDefault(selfId, Set.of()).contains(memberId)) {
            add(types, KinshipRules.siblingType(member.getGender()));
        }

        if (spouses.getOrDefault(selfId, Set.of()).contains(memberId)) {
            add(types, KinshipRules.spouseType(member.getGender()));
        }
    }

    private void calculateExtendedRelations(
            FamilyMember member,
            UUID memberId,
            UUID selfId,
            Map<UUID, Set<UUID>> parents,
            Map<UUID, Set<UUID>> children,
            Map<UUID, Set<UUID>> siblings,
            Map<UUID, FamilyMember> memberMap,
            Set<KinshipType> types
    ) {
        // Grandparents.
        for (UUID parentId : parents.getOrDefault(selfId, Set.of())) {

            for (UUID grandparentId :
                    parents.getOrDefault(parentId, Set.of())) {

                if (grandparentId.equals(memberId)) {
                    add(
                            types,
                            KinshipRules.grandparentType(member.getGender())
                    );
                }
            }
        }

        // Grandchildren.
        for (UUID childId : children.getOrDefault(selfId, Set.of())) {

            for (UUID grandchildId :
                    children.getOrDefault(childId, Set.of())) {

                if (grandchildId.equals(memberId)) {
                    add(
                            types,
                            KinshipRules.grandchildType(member.getGender())
                    );
                }
            }
        }

        // Maternal and paternal aunts and uncles.
        for (UUID parentId : parents.getOrDefault(selfId, Set.of())) {

            FamilyMember parent = memberMap.get(parentId);

            if (parent == null) {
                continue;
            }

            for (UUID parentSibling :
                    siblings.getOrDefault(parentId, Set.of())) {

                if (parentSibling.equals(memberId)) {
                    add(
                            types,
                            KinshipRules.auntOrUncleType(
                                    member.getGender(),
                                    parent.getGender()
                            )
                    );
                }
            }
        }

        // Nieces and nephews.
        for (UUID siblingId : siblings.getOrDefault(selfId, Set.of())) {

            for (UUID siblingChild :
                    children.getOrDefault(siblingId, Set.of())) {

                if (siblingChild.equals(memberId)) {
                    add(
                            types,
                            KinshipRules.nieceOrNephewType(
                                    member.getGender()
                            )
                    );
                }
            }
        }

        // Cousins.
        for (UUID parentId : parents.getOrDefault(selfId, Set.of())) {

            for (UUID parentSibling :
                    siblings.getOrDefault(parentId, Set.of())) {

                for (UUID cousin :
                        children.getOrDefault(parentSibling, Set.of())) {

                    if (cousin.equals(memberId)) {
                        add(types, KinshipType.COUSIN);
                    }
                }
            }
        }
    }

    private void calculateInLawRelations(
            UUID memberId,
            UUID selfId,
            Map<UUID, Set<UUID>> parents,
            Map<UUID, Set<UUID>> siblings,
            Map<UUID, Set<UUID>> spouses,
            Map<UUID, FamilyMember> memberMap,
            Set<KinshipType> types
    ) {
        FamilyMember member = memberMap.get(memberId);

        if (member == null) {
            return;
        }

        // Parents-in-law.
        for (UUID spouseId : spouses.getOrDefault(selfId, Set.of())) {

            if (parents.getOrDefault(spouseId, Set.of())
                    .contains(memberId)) {

                add(
                        types,
                        KinshipRules.parentInLawType(member.getGender())
                );
            }
        }

        // Siblings-in-law through Self's spouse.
        for (UUID spouseId : spouses.getOrDefault(selfId, Set.of())) {

            if (siblings.getOrDefault(spouseId, Set.of())
                    .contains(memberId)) {

                add(
                        types,
                        KinshipRules.siblingInLawType(member.getGender())
                );
            }
        }

        // Spouses of Self's siblings.
        for (UUID siblingId : siblings.getOrDefault(selfId, Set.of())) {

            if (spouses.getOrDefault(siblingId, Set.of())
                    .contains(memberId)) {

                add(
                        types,
                        KinshipRules.siblingInLawType(member.getGender())
                );
            }
        }
    }


    private void calculateStepRelations(
            FamilyMember member,
            UUID memberId,
            UUID selfId,
            Map<UUID, Set<UUID>> parents,
            Map<UUID, Set<UUID>> children,
            Map<UUID, Set<UUID>> siblings,
            Map<UUID, Set<UUID>> spouses,
            Set<KinshipType> types
    ) {
        // A current spouse of one of Self's parents is a step-parent,
        // unless that person is already recorded as Self's parent.
        for (UUID parentId : parents.getOrDefault(selfId, Set.of())) {
            for (UUID parentSpouseId : spouses.getOrDefault(parentId, Set.of())) {
                if (parentSpouseId.equals(memberId)
                        && !parents.getOrDefault(selfId, Set.of()).contains(memberId)) {
                    add(types, KinshipRules.stepParentType(member.getGender()));
                }
            }
        }

        // Children of Self's current spouse are stepchildren unless
        // they are already recorded as Self's own children.
        for (UUID spouseId : spouses.getOrDefault(selfId, Set.of())) {
            if (children.getOrDefault(spouseId, Set.of()).contains(memberId)
                    && !children.getOrDefault(selfId, Set.of()).contains(memberId)) {
                add(types, KinshipRules.stepChildType(member.getGender()));
            }
        }

        // Children of a parent's current spouse are stepsiblings,
        // unless they are already Self's siblings through a recorded
        // or inferred shared-parent relationship.
        for (UUID parentId : parents.getOrDefault(selfId, Set.of())) {
            for (UUID parentSpouseId : spouses.getOrDefault(parentId, Set.of())) {
                for (UUID stepSiblingId :
                        children.getOrDefault(parentSpouseId, Set.of())) {

                    if (stepSiblingId.equals(memberId)
                            && !siblings.getOrDefault(selfId, Set.of()).contains(memberId)) {
                        add(types, KinshipRules.stepSiblingType(member.getGender()));
                    }
                }
            }
        }
    }

    private void add(Set<KinshipType> types, KinshipType type) {
        if (type != null) {
            types.add(type);
        }
    }
}
