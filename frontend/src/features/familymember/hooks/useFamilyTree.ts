import { useCallback, useEffect, useState } from "react";

import { familyTreeService } from "../services/familyTreeService";
import type { FamilyTreeResponse } from "../types/familyTree";

export function useFamilyTree() {
  const [familyTree, setFamilyTree] = useState<FamilyTreeResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await familyTreeService.getFamilyTree();
      setFamilyTree(data);
    } catch {
      setError("Unable to load your family tree. Please try again.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    let isActive = true;

    async function loadFamilyTree() {
      try {
        const data = await familyTreeService.getFamilyTree();

        if (isActive) {
          setFamilyTree(data);
          setError(null);
        }
      } catch {
        if (isActive) {
          setError("Unable to load your family tree. Please try again.");
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }

    void loadFamilyTree();

    return () => {
      isActive = false;
    };
  }, []);

  return {
    familyTree,
    members: familyTree?.members ?? [],
    relationships: familyTree?.relationships ?? [],
    marriages: familyTree?.marriages ?? [],
    rootMemberId: familyTree?.rootMemberId ?? null,
    loading,
    error,
    refresh,
  };
}
