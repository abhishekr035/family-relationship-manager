import apiClient from "../../../services/api";
import type { ApiResponse } from "../../../types/api";

import type {
  AddRelativeRequest,
  AddRelativeResponse,
} from "../types/relative";

const BASE_URL = "/family-members";

export const relativeService = {
  addRelative: async (
    memberId: string,
    request: AddRelativeRequest,
  ): Promise<AddRelativeResponse> => {
    const response = await apiClient.post<ApiResponse<AddRelativeResponse>>(
      `${BASE_URL}/${memberId}/relatives`,
      request,
    );

    return response.data.data;
  },
};

export default relativeService;
