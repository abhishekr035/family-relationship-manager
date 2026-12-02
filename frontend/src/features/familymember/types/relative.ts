import type { CreateFamilyMemberRequest, FamilyMember } from "./familyMember";

import type { ParentageType, MarriageStatus } from "./familyTree";

export type RelativeType =
  | "FATHER"
  | "MOTHER"
  | "SON"
  | "DAUGHTER"
  | "BROTHER"
  | "SISTER"
  | "SPOUSE";

export interface AddRelativeRequest {
  relativeType: RelativeType;

  // Supply exactly one of these two fields.
  existingMemberId?: string;
  newMember?: CreateFamilyMemberRequest;

  // Required by the backend for parent-child relationships.
  parentageType?: ParentageType;

  // Used only when relativeType is SPOUSE.
  marriageDate?: string | null;
  marriageEndDate?: string | null;
  marriageStatus?: MarriageStatus;
  marriageNotes?: string | null;
}

export interface RelativeRelationshipResponse {
  id: string;
  sourceMemberId: string;
  sourceMemberName: string;
  targetMemberId: string;
  targetMemberName: string;
  relationshipType: "PARENT_OF" | "SIBLING_OF";
  parentageType: ParentageType | null;
  createdAt: string;
  updatedAt: string;
}

export interface RelativeMarriageResponse {
  id: string;
  partnerOneId: string;
  partnerOneName: string;
  partnerTwoId: string;
  partnerTwoName: string;
  marriageDate: string | null;
  endDate: string | null;
  marriageStatus: MarriageStatus;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AddRelativeResponse {
  selectedMemberId: string;
  relativeType: RelativeType;
  relative: FamilyMember;
  newlyCreated: boolean;
  relationship: RelativeRelationshipResponse | null;
  marriage: RelativeMarriageResponse | null;
}
