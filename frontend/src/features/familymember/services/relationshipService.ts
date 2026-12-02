import apiClient from "../../../services/api";
import type { ApiResponse } from "../../../types/api";
import type { ParentageType, RelationshipType } from "../types/familyTree";

const BASE_URL = "/relationships";

export interface CreateRelationshipRequest {
  sourceMemberId: string;
  targetMemberId: string;
  relationshipType: RelationshipType;
  parentageType: ParentageType | null;
}

export interface UpdateRelationshipRequest extends CreateRelationshipRequest {}

export interface RelationshipResponse {
  id: string;
  sourceMemberId: string;
  sourceMemberName: string;
  targetMemberId: string;
  targetMemberName: string;
  relationshipType: RelationshipType;
  parentageType: ParentageType | null;
  createdAt: string;
  updatedAt: string;
}

export const relationshipService = {
  async getAll(): Promise<RelationshipResponse[]> {
    const response =
      await apiClient.get<ApiResponse<RelationshipResponse[]>>(BASE_URL);

    return response.data.data;
  },

  async getById(relationshipId: string): Promise<RelationshipResponse> {
    const response = await apiClient.get<ApiResponse<RelationshipResponse>>(
      `${BASE_URL}/${relationshipId}`,
    );

    return response.data.data;
  },

  async create(
    request: CreateRelationshipRequest,
  ): Promise<RelationshipResponse> {
    const response = await apiClient.post<ApiResponse<RelationshipResponse>>(
      BASE_URL,
      request,
    );

    return response.data.data;
  },

  async update(
    relationshipId: string,
    request: UpdateRelationshipRequest,
  ): Promise<RelationshipResponse> {
    const response = await apiClient.put<ApiResponse<RelationshipResponse>>(
      `${BASE_URL}/${relationshipId}`,
      request,
    );

    return response.data.data;
  },

  async delete(relationshipId: string): Promise<void> {
    await apiClient.delete(`${BASE_URL}/${relationshipId}`);
  },
};
