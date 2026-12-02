import apiClient from "../../../services/api";
import type { ApiResponse } from "../../../types/api";
import type { FamilyTreeResponse } from "../types/familyTree";

const BASE_URL = "/family-tree";

export const familyTreeService = {
  async getFamilyTree(): Promise<FamilyTreeResponse> {
    const response =
      await apiClient.get<ApiResponse<FamilyTreeResponse>>(BASE_URL);

    return response.data.data;
  },
};
