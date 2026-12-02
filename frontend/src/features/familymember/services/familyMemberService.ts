import apiClient from "../../../services/api";
import type { ApiResponse } from "../../../types/api";
import type {
  FamilyMember,
  CreateFamilyMemberRequest,
  UpdateFamilyMemberRequest,
} from "../types/familyMember";

const BASE_URL = "/family-members";

export const familyMemberService = {
  async getAll(): Promise<FamilyMember[]> {
    const response = await apiClient.get<ApiResponse<FamilyMember[]>>(BASE_URL);

    return response.data.data;
  },

  async getById(memberId: string): Promise<FamilyMember> {
    const response = await apiClient.get<ApiResponse<FamilyMember>>(
      `${BASE_URL}/${memberId}`,
    );

    return response.data.data;
  },

  async getSelf(): Promise<FamilyMember> {
    const response = await apiClient.get<ApiResponse<FamilyMember>>(
      `${BASE_URL}/self`,
    );

    return response.data.data;
  },

  async create(request: CreateFamilyMemberRequest): Promise<FamilyMember> {
    const response = await apiClient.post<ApiResponse<FamilyMember>>(
      BASE_URL,
      request,
    );

    return response.data.data;
  },

  async createSelf(request: CreateFamilyMemberRequest): Promise<FamilyMember> {
    const response = await apiClient.post<ApiResponse<FamilyMember>>(
      `${BASE_URL}/self`,
      request,
    );

    return response.data.data;
  },

  async update(
    memberId: string,
    request: UpdateFamilyMemberRequest,
  ): Promise<FamilyMember> {
    const response = await apiClient.put<ApiResponse<FamilyMember>>(
      `${BASE_URL}/${memberId}`,
      request,
    );

    return response.data.data;
  },

  async delete(memberId: string): Promise<void> {
    await apiClient.delete(`${BASE_URL}/${memberId}`);
  },

  async restore(memberId: string): Promise<FamilyMember> {
    const response = await apiClient.post<ApiResponse<FamilyMember>>(
      `${BASE_URL}/${memberId}/restore`,
    );

    return response.data.data;
  },
};
