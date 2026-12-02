import { useCallback, useEffect, useState } from "react";

import {
  relationshipService,
  type CreateRelationshipRequest,
  type RelationshipResponse,
  type UpdateRelationshipRequest,
} from "../services/relationshipService";

export function useRelationships() {
  const [relationships, setRelationships] = useState<RelationshipResponse[]>(
    [],
  );

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await relationshipService.getAll();
      setRelationships(data);
    } catch {
      setError("Unable to load relationships. Please try again.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    let isActive = true;

    async function loadRelationships() {
      try {
        const data = await relationshipService.getAll();

        if (isActive) {
          setRelationships(data);
          setError(null);
        }
      } catch {
        if (isActive) {
          setError("Unable to load relationships. Please try again.");
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }

    void loadRelationships();

    return () => {
      isActive = false;
    };
  }, []);

  const createRelationship = useCallback(
    async (
      request: CreateRelationshipRequest,
    ): Promise<RelationshipResponse> => {
      setSaving(true);
      setError(null);

      try {
        const created = await relationshipService.create(request);
        await refresh();

        return created;
      } catch (err) {
        setError("Unable to create relationship. Please try again.");
        throw err;
      } finally {
        setSaving(false);
      }
    },
    [refresh],
  );

  const updateRelationship = useCallback(
    async (
      relationshipId: string,
      request: UpdateRelationshipRequest,
    ): Promise<RelationshipResponse> => {
      setSaving(true);
      setError(null);

      try {
        const updated = await relationshipService.update(
          relationshipId,
          request,
        );

        await refresh();

        return updated;
      } catch (err) {
        setError("Unable to update relationship. Please try again.");
        throw err;
      } finally {
        setSaving(false);
      }
    },
    [refresh],
  );

  const deleteRelationship = useCallback(
    async (relationshipId: string): Promise<void> => {
      setSaving(true);
      setError(null);

      try {
        await relationshipService.delete(relationshipId);
        await refresh();
      } catch (err) {
        setError("Unable to delete relationship. Please try again.");
        throw err;
      } finally {
        setSaving(false);
      }
    },
    [refresh],
  );

  return {
    relationships,
    loading,
    saving,
    error,
    refresh,
    createRelationship,
    updateRelationship,
    deleteRelationship,
  };
}
