export type Gender = "MALE" | "FEMALE" | "OTHER" | "PREFER_NOT_TO_SAY";

export type LivingStatus = "ALIVE" | "DECEASED";

export interface FamilyMember {
  id: string;
  self: boolean;
  fullName: string;
  dateOfBirth: string | null;
  gender: Gender;
  address: string | null;
  phoneNumber: string | null;
  email: string | null;
  placeOfBirth: string | null;
  nativePlace: string | null;
  occupation: string | null;
  education: string | null;
  bloodGroup: string | null;
  livingStatus: LivingStatus;
  dateOfDeath: string | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateFamilyMemberRequest {
  fullName: string;
  dateOfBirth?: string | null;
  gender: Gender;
  address?: string | null;
  phoneNumber?: string | null;
  email?: string | null;
  placeOfBirth?: string | null;
  nativePlace?: string | null;
  occupation?: string | null;
  education?: string | null;
  bloodGroup?: string | null;
  livingStatus?: LivingStatus;
  dateOfDeath?: string | null;
  notes?: string | null;
}

export type UpdateFamilyMemberRequest = Partial<CreateFamilyMemberRequest>;
