import { useCallback, useEffect, useState } from "react";

import { familyMemberService } from "../services/familyMemberService";
import type { FamilyMember } from "../types/familyMember";

export function useFamilyMembers() {
  const [members, setMembers] = useState<FamilyMember[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Fetch data without directly modifying React state.
  const fetchMembers = useCallback(async (): Promise<FamilyMember[]> => {
    return familyMemberService.getAll();
  }, []);

  // Initial data loading.
  useEffect(() => {
    let isActive = true;

    async function loadInitialMembers() {
      try {
        const data = await fetchMembers();

        if (isActive) {
          setMembers(data);
          setError(null);
        }
      } catch {
        if (isActive) {
          setError("Unable to load family members. Please try again.");
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }

    void loadInitialMembers();

    return () => {
      isActive = false;
    };
  }, [fetchMembers]);

  // Reload family members when requested.
  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchMembers();
      setMembers(data);
    } catch {
      setError("Unable to load family members. Please try again.");
    } finally {
      setLoading(false);
    }
  }, [fetchMembers]);

  return {
    members,
    loading,
    error,
    refresh,
  };
}
