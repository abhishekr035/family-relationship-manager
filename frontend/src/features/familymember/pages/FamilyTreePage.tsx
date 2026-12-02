import { useMemo, useState } from "react";
import { RefreshCw, Users, UserRound, Link2 } from "lucide-react";

import { useFamilyTree } from "../hooks/useFamilyTree";
import type { FamilyTreeMember, FamilyTreeResponse } from "../types/familyTree";
import ConnectFamilyMemberDialog from "../components/ConnectFamilyMemberDialog";

import "./FamilyTreePage.css";

interface GenerationMember {
  member: FamilyTreeMember;
  generation: number;
}

interface GenerationConnection {
  memberId: string;
  offset: number;
}

function getGenerationLabel(generation: number): string {
  if (generation === 0) return "Your generation";
  if (generation === -1) return "Parents' generation";
  if (generation === -2) return "Grandparents' generation";
  if (generation === 1) return "Children's generation";
  if (generation === 2) return "Grandchildren's generation";

  return generation < 0
    ? `${Math.abs(generation)} generations above you`
    : `${generation} generations below you`;
}

function calculateGenerations(tree: FamilyTreeResponse): {
  generations: GenerationMember[];
  unconnectedMembers: FamilyTreeMember[];
} {
  const generationById = new Map<string, number>();
  const connections = new Map<string, GenerationConnection[]>();

  const addConnection = (
    sourceId: string,
    targetId: string,
    offset: number,
  ) => {
    const existing = connections.get(sourceId) ?? [];
    existing.push({ memberId: targetId, offset });
    connections.set(sourceId, existing);
  };

  tree.relationships.forEach(relationship => {
    if (relationship.relationshipType === "PARENT_OF") {
      addConnection(
        relationship.sourceMemberId,
        relationship.targetMemberId,
        1,
      );

      addConnection(
        relationship.targetMemberId,
        relationship.sourceMemberId,
        -1,
      );
    } else {
      addConnection(
        relationship.sourceMemberId,
        relationship.targetMemberId,
        0,
      );

      addConnection(
        relationship.targetMemberId,
        relationship.sourceMemberId,
        0,
      );
    }
  });

  tree.marriages.forEach(marriage => {
    addConnection(marriage.partnerOneId, marriage.partnerTwoId, 0);
    addConnection(marriage.partnerTwoId, marriage.partnerOneId, 0);
  });

  const rootId =
    tree.rootMemberId ?? tree.members.find(member => member.self)?.id;

  if (rootId) {
    generationById.set(rootId, 0);

    const queue = [rootId];
    let currentIndex = 0;

    while (currentIndex < queue.length) {
      const currentId = queue[currentIndex];
      currentIndex += 1;

      const currentGeneration = generationById.get(currentId);

      if (currentGeneration === undefined) continue;

      const neighbours = connections.get(currentId) ?? [];

      neighbours.forEach(connection => {
        if (generationById.has(connection.memberId)) return;

        generationById.set(
          connection.memberId,
          currentGeneration + connection.offset,
        );

        queue.push(connection.memberId);
      });
    }
  }

  const generations: GenerationMember[] = [];
  const unconnectedMembers: FamilyTreeMember[] = [];

  tree.members.forEach(member => {
    const generation = generationById.get(member.id);

    if (generation === undefined) {
      unconnectedMembers.push(member);
    } else {
      generations.push({ member, generation });
    }
  });

  generations.sort((first, second) => {
    if (first.generation !== second.generation) {
      return first.generation - second.generation;
    }

    if (first.member.self) return -1;
    if (second.member.self) return 1;

    return first.member.fullName.localeCompare(second.member.fullName);
  });

  unconnectedMembers.sort((first, second) =>
    first.fullName.localeCompare(second.fullName),
  );

  return { generations, unconnectedMembers };
}

function FamilyMemberCard({
  member,
  onConnect,
}: {
  member: FamilyTreeMember;
  onConnect?: () => void;
}) {
  return (
    <article className={`family-tree-member${member.self ? " is-self" : ""}`}>
      <div className="family-tree-member-avatar">
        <UserRound size={23} />
      </div>

      <h3>{member.fullName}</h3>

      <p>{member.self ? "You" : member.gender.replaceAll("_", " ")}</p>

      <span
        className={`family-tree-member-status${
          member.livingStatus === "DECEASED" ? " is-deceased" : ""
        }`}
      >
        {member.livingStatus === "DECEASED" ? "Deceased" : "Living"}
      </span>

      {onConnect && (
        <button
          type="button"
          className="family-tree-connect-button"
          onClick={onConnect}
        >
          <Link2 size={14} />
          Connect to tree
        </button>
      )}
    </article>
  );
}

export default function FamilyTreePage() {
  const { familyTree, members, loading, error, refresh } = useFamilyTree();

  const [selectedMember, setSelectedMember] = useState<FamilyTreeMember | null>(
    null,
  );

  const selfMember =
    members.find(member => member.self) ??
    members.find(member => member.id === familyTree?.rootMemberId) ??
    null;

  const { generations, unconnectedMembers } = useMemo(() => {
    if (!familyTree) {
      return {
        generations: [],
        unconnectedMembers: [],
      };
    }

    return calculateGenerations(familyTree);
  }, [familyTree]);

  const groupedGenerations = useMemo(() => {
    const groups = new Map<number, FamilyTreeMember[]>();

    generations.forEach(({ member, generation }) => {
      const group = groups.get(generation) ?? [];
      group.push(member);
      groups.set(generation, group);
    });

    return Array.from(groups.entries()).sort(
      ([first], [second]) => first - second,
    );
  }, [generations]);

  const handleConnected = () => {
    setSelectedMember(null);
    void refresh();
  };

  return (
    <div className="family-tree-page">
      <header className="family-tree-header">
        <div>
          <h2>Family Tree</h2>
          <p>Explore your family connections across generations.</p>
        </div>
      </header>

      <div className="family-tree-toolbar">
        <p>
          {members.length}{" "}
          {members.length === 1 ? "family member" : "family members"}
        </p>

        <p>Organised by family generation</p>
      </div>

      {loading ? (
        <div className="family-tree-state" role="status">
          <RefreshCw size={25} />
          <p>Loading your family tree...</p>
        </div>
      ) : error ? (
        <div className="family-tree-state" role="alert">
          <RefreshCw size={30} />
          <h3>Couldn't load your family tree</h3>
          <p>{error}</p>

          <button
            type="button"
            className="family-tree-retry"
            onClick={() => void refresh()}
          >
            Try Again
          </button>
        </div>
      ) : members.length === 0 ? (
        <div className="family-tree-state">
          <Users size={35} />
          <h3>Your family tree starts with you</h3>
          <p>
            Create your profile and add family relationships to see your family
            tree here.
          </p>
        </div>
      ) : (
        <>
          <section
            className="family-tree-canvas"
            aria-label="Family tree generations"
          >
            <div className="family-tree-content">
              {groupedGenerations.map(([generation, generationMembers]) => (
                <section
                  className="family-tree-generation-group"
                  key={generation}
                >
                  <h3 className="family-tree-generation-label">
                    {getGenerationLabel(generation)}
                  </h3>

                  <div className="family-tree-generation">
                    {generationMembers.map(member => (
                      <FamilyMemberCard key={member.id} member={member} />
                    ))}
                  </div>
                </section>
              ))}
            </div>
          </section>

          {unconnectedMembers.length > 0 && (
            <section className="family-tree-unconnected">
              <div>
                <h3>Other family members</h3>
                <p>
                  Connect existing members to include them in your family tree.
                </p>
              </div>

              <div className="family-tree-generation">
                {unconnectedMembers.map(member => (
                  <FamilyMemberCard
                    key={member.id}
                    member={member}
                    onConnect={
                      selfMember ? () => setSelectedMember(member) : undefined
                    }
                  />
                ))}
              </div>
            </section>
          )}
        </>
      )}

      {selectedMember && selfMember && (
        <ConnectFamilyMemberDialog
          member={selectedMember}
          selfMember={selfMember}
          onClose={() => setSelectedMember(null)}
          onConnected={handleConnected}
        />
      )}
    </div>
  );
}
