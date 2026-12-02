export type Gender = "MALE" | "FEMALE" | "OTHER" | "PREFER_NOT_TO_SAY";

export type LivingStatus = "ALIVE" | "DECEASED";

export type RelationshipType = "PARENT_OF" | "SIBLING_OF";

export type ParentageType = "BIOLOGICAL" | "ADOPTIVE";

export type MarriageStatus = "ACTIVE" | "DIVORCED" | "WIDOWED" | "ANNULLED";

export interface FamilyTreeMember {
  id: string;
  fullName: string;
  gender: Gender;
  dateOfBirth: string | null;
  livingStatus: LivingStatus;
  dateOfDeath: string | null;
  self: boolean;
}

export interface FamilyRelationshipEdge {
  id: string;
  sourceMemberId: string;
  targetMemberId: string;
  relationshipType: RelationshipType;
  parentageType: ParentageType | null;
}

export interface FamilyMarriageEdge {
  id: string;
  partnerOneId: string;
  partnerTwoId: string;
  marriageDate: string | null;
  endDate: string | null;
  marriageStatus: MarriageStatus;
}

export interface FamilyTreeResponse {
  rootMemberId: string;
  members: FamilyTreeMember[];
  relationships: FamilyRelationshipEdge[];
  marriages: FamilyMarriageEdge[];
}
