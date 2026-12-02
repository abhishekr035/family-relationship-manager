import { useCallback, useEffect, useState } from "react";
import axios from "axios";

import { familyMemberService } from "../services/familyMemberService";
import type {
  CreateFamilyMemberRequest,
  FamilyMember,
  UpdateFamilyMemberRequest,
} from "../types/familyMember";

function getErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError<{ message?: string }>(error)) {
    return error.response?.data?.message ?? fallback;
  }

  return fallback;
}

export function useSelfProfile() {
  const [profile, setProfile] = useState<FamilyMember | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchProfile = useCallback(async (): Promise<FamilyMember | null> => {
    try {
      return await familyMemberService.getSelf();
    } catch (requestError) {
      if (
        axios.isAxiosError(requestError) &&
        requestError.response?.status === 404
      ) {
        return null;
      }

      throw requestError;
    }
  }, []);

  useEffect(() => {
    let isActive = true;

    async function loadInitialProfile() {
      try {
        const data = await fetchProfile();

        if (isActive) {
          setProfile(data);
          setError(null);
        }
      } catch (requestError) {
        if (isActive) {
          setError(
            getErrorMessage(
              requestError,
              "Unable to load your profile. Please try again.",
            ),
          );
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }

    void loadInitialProfile();

    return () => {
      isActive = false;
    };
  }, [fetchProfile]);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchProfile();
      setProfile(data);
    } catch (requestError) {
      setError(
        getErrorMessage(
          requestError,
          "Unable to load your profile. Please try again.",
        ),
      );
    } finally {
      setLoading(false);
    }
  }, [fetchProfile]);

  const createProfile = useCallback(
    async (request: CreateFamilyMemberRequest) => {
      setSubmitting(true);
      setError(null);

      try {
        const createdProfile = await familyMemberService.createSelf(request);

        setProfile(createdProfile);
      } catch (creationError) {
        if (
          axios.isAxiosError(creationError) &&
          creationError.response?.status === 409
        ) {
          try {
            const existingProfile = await familyMemberService.getSelf();

            setProfile(existingProfile);
            return;
          } catch {
            setError(
              "A profile already exists, but we couldn't retrieve it. Please refresh the page.",
            );
            return;
          }
        }

        setError(
          getErrorMessage(
            creationError,
            "Unable to create your profile. Please check your details and try again.",
          ),
        );
      } finally {
        setSubmitting(false);
      }
    },
    [],
  );

  const updateProfile = useCallback(
    async (request: UpdateFamilyMemberRequest): Promise<boolean> => {
      if (!profile) {
        setError("Your profile could not be found. Please refresh the page.");
        return false;
      }

      setSubmitting(true);
      setError(null);

      try {
        const updatedProfile = await familyMemberService.update(
          profile.id,
          request,
        );

        setProfile(updatedProfile);
        return true;
      } catch (updateError) {
        setError(
          getErrorMessage(
            updateError,
            "Unable to update your profile. Please check your details and try again.",
          ),
        );
        return false;
      } finally {
        setSubmitting(false);
      }
    },
    [profile],
  );

  return {
    profile,
    loading,
    submitting,
    error,
    refresh,
    createProfile,
    updateProfile,
  };
}
