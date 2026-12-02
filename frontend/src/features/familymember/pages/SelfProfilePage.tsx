import { useState, type FormEvent } from "react";

import { CalendarDays, UserRound, UserRoundPlus, Pencil } from "lucide-react";

import { useSelfProfile } from "../hooks/useSelfProfile";
import type {
  CreateFamilyMemberRequest,
  Gender,
  LivingStatus,
} from "../types/familyMember";

import "./AddFamilyMemberPage.css";
import "./SelfProfilePage.css";

const initialForm: CreateFamilyMemberRequest = {
  fullName: "",
  dateOfBirth: null,
  gender: "PREFER_NOT_TO_SAY",
  address: null,
  phoneNumber: null,
  email: null,
  placeOfBirth: null,
  nativePlace: null,
  occupation: null,
  education: null,
  bloodGroup: null,
  livingStatus: "ALIVE",
  dateOfDeath: null,
  notes: null,
};

function formatDate(value: string | null): string {
  if (!value) return "Not provided";

  return new Date(`${value}T00:00:00`).toLocaleDateString("en-IN", {
    day: "2-digit",
    month: "long",
    year: "numeric",
  });
}

function ProfileDetail({
  label,
  value,
}: {
  label: string;
  value: string | null;
}) {
  return (
    <div className="self-profile-detail">
      <span>{label}</span>
      <strong>{value?.trim() || "Not provided"}</strong>
    </div>
  );
}

export default function SelfProfilePage() {
  const {
    profile,
    loading,
    submitting,
    error,
    refresh,
    createProfile,
    updateProfile,
  } = useSelfProfile();

  const [form, setForm] = useState<CreateFamilyMemberRequest>(initialForm);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [today] = useState(() => new Date().toISOString().slice(0, 10));
  const [isEditing, setIsEditing] = useState(false);

  const updateField = <K extends keyof CreateFamilyMemberRequest>(
    field: K,
    value: CreateFamilyMemberRequest[K],
  ) => {
    setForm(current => ({
      ...current,
      [field]: value,
    }));
  };

  const handleEdit = () => {
    if (!profile) return;

    setForm({
      fullName: profile.fullName,
      dateOfBirth: profile.dateOfBirth,
      gender: profile.gender,
      address: profile.address,
      phoneNumber: profile.phoneNumber,
      email: profile.email,
      placeOfBirth: profile.placeOfBirth,
      nativePlace: profile.nativePlace,
      occupation: profile.occupation,
      education: profile.education,
      bloodGroup: profile.bloodGroup,
      livingStatus: profile.livingStatus,
      dateOfDeath: profile.dateOfDeath,
      notes: profile.notes,
    });

    setValidationError(null);
    setIsEditing(true);
  };

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setValidationError(null);

    if (!form.fullName.trim()) {
      setValidationError("Please enter your full name.");
      return;
    }

    if (
      form.dateOfBirth &&
      form.dateOfDeath &&
      form.dateOfDeath < form.dateOfBirth
    ) {
      setValidationError("Date of death cannot be before date of birth.");
      return;
    }

    if (form.livingStatus === "DECEASED" && !form.dateOfDeath) {
      setValidationError("Please enter the date of death.");
      return;
    }

    const request: CreateFamilyMemberRequest = {
      ...form,
      fullName: form.fullName.trim(),
      dateOfBirth: form.dateOfBirth || null,
      dateOfDeath:
        form.livingStatus === "DECEASED" ? form.dateOfDeath || null : null,
      address: form.address?.trim() || null,
      phoneNumber: form.phoneNumber?.trim() || null,
      email: form.email?.trim() || null,
      placeOfBirth: form.placeOfBirth?.trim() || null,
      nativePlace: form.nativePlace?.trim() || null,
      occupation: form.occupation?.trim() || null,
      education: form.education?.trim() || null,
      bloodGroup: form.bloodGroup?.trim() || null,
      notes: form.notes?.trim() || null,
    };

    if (profile) {
      const updated = await updateProfile(request);

      if (updated) {
        setIsEditing(false);
        setValidationError(null);
      }
    } else {
      await createProfile(request);
    }
  };

  if (loading) {
    return (
      <div className="self-profile-state" role="status">
        Loading your profile...
      </div>
    );
  }

  if (error && !profile) {
    return (
      <div className="self-profile-state">
        <p>{error}</p>

        <button
          type="button"
          className="self-profile-retry"
          onClick={() => void refresh()}
          disabled={loading}
        >
          Try Again
        </button>
      </div>
    );
  }

  if (profile && !isEditing) {
    return (
      <div className="self-profile-page">
        <header className="self-profile-header">
          <div>
            <span className="self-profile-eyebrow">YOUR INFORMATION</span>
            <h2>My Profile</h2>
            <p>Your personal details and your place in the family.</p>
          </div>
          <div className="self-profile-avatar">
            <UserRound size={34} />
          </div>
        </header>

        <section className="self-profile-card">
          <div className="self-profile-card-heading">
            <div className="self-profile-card-identity">
              <div className="self-profile-avatar small">
                <UserRound size={23} />
              </div>

              <div>
                <h3>{profile.fullName}</h3>
                <span className="self-profile-tag">Your profile</span>
              </div>
            </div>

            <button
              type="button"
              className="self-profile-edit-button"
              onClick={handleEdit}
            >
              <Pencil size={16} />
              Edit Profile
            </button>
          </div>

          <div className="self-profile-section">
            <h4>Basic Information</h4>
            <div className="self-profile-grid">
              <ProfileDetail label="Full Name" value={profile.fullName} />
              <ProfileDetail
                label="Date of Birth"
                value={formatDate(profile.dateOfBirth)}
              />
              <ProfileDetail
                label="Gender"
                value={profile.gender.replaceAll("_", " ")}
              />
              <ProfileDetail
                label="Living Status"
                value={profile.livingStatus}
              />
              {profile.livingStatus === "DECEASED" && (
                <ProfileDetail
                  label="Date of Death"
                  value={formatDate(profile.dateOfDeath)}
                />
              )}
            </div>
          </div>

          <div className="self-profile-section">
            <h4>Contact Information</h4>
            <div className="self-profile-grid">
              <ProfileDetail label="Phone Number" value={profile.phoneNumber} />
              <ProfileDetail label="Email Address" value={profile.email} />
              <ProfileDetail label="Address" value={profile.address} />
            </div>
          </div>

          <div className="self-profile-section">
            <h4>Personal Details</h4>
            <div className="self-profile-grid">
              <ProfileDetail
                label="Place of Birth"
                value={profile.placeOfBirth}
              />
              <ProfileDetail label="Native Place" value={profile.nativePlace} />
              <ProfileDetail label="Occupation" value={profile.occupation} />
              <ProfileDetail label="Education" value={profile.education} />
              <ProfileDetail label="Blood Group" value={profile.bloodGroup} />
              <ProfileDetail label="Notes" value={profile.notes} />
            </div>
          </div>

          <p className="self-profile-created">
            <CalendarDays size={15} />
            Profile created{" "}
            {new Date(profile.createdAt).toLocaleDateString("en-IN")}
          </p>
        </section>
      </div>
    );
  }

  return (
    <div className="add-member-page self-profile-page">
      <header className="add-member-header">
        <span className="self-profile-eyebrow">
          {profile
            ? "UPDATE YOUR INFORMATION"
            : "YOUR FAMILY STORY STARTS WITH YOU"}
        </span>
        <h2>{profile ? "Edit Your Profile" : "Create Your Profile"}</h2>
        <p>
          {profile
            ? "Update your personal information and save your changes."
            : "Add your details first. You can then start building your family tree around your profile."}
        </p>
      </header>

      <form className="add-member-form" onSubmit={handleSubmit}>
        <section className="add-member-section">
          <div className="add-member-section-header">
            <h3>Basic Information</h3>
            <p>Start with your essential details.</p>
          </div>

          <div className="add-member-fields">
            <div className="add-member-field full-width">
              <label htmlFor="self-fullName">
                Full Name <span>*</span>
              </label>
              <input
                id="self-fullName"
                type="text"
                value={form.fullName}
                onChange={event => updateField("fullName", event.target.value)}
                placeholder="Enter your full name"
                maxLength={200}
                required
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-dateOfBirth">Date of Birth</label>
              <input
                id="self-dateOfBirth"
                type="date"
                value={form.dateOfBirth ?? ""}
                max={today}
                onChange={event =>
                  updateField("dateOfBirth", event.target.value || null)
                }
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-gender">
                Gender <span>*</span>
              </label>
              <select
                id="self-gender"
                value={form.gender}
                onChange={event =>
                  updateField("gender", event.target.value as Gender)
                }
                required
              >
                <option value="PREFER_NOT_TO_SAY">Prefer not to say</option>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>

            <div className="add-member-field">
              <label htmlFor="self-livingStatus">Living Status</label>
              <select
                id="self-livingStatus"
                value={form.livingStatus}
                onChange={event => {
                  const status = event.target.value as LivingStatus;
                  setForm(current => ({
                    ...current,
                    livingStatus: status,
                    dateOfDeath:
                      status === "DECEASED" ? current.dateOfDeath : null,
                  }));
                }}
              >
                <option value="ALIVE">Living</option>
                <option value="DECEASED">Deceased</option>
              </select>
            </div>

            {form.livingStatus === "DECEASED" && (
              <div className="add-member-field">
                <label htmlFor="self-dateOfDeath">
                  Date of Death <span>*</span>
                </label>
                <input
                  id="self-dateOfDeath"
                  type="date"
                  value={form.dateOfDeath ?? ""}
                  min={form.dateOfBirth || undefined}
                  max={today}
                  onChange={event =>
                    updateField("dateOfDeath", event.target.value || null)
                  }
                  required
                />
              </div>
            )}
          </div>
        </section>

        <section className="add-member-section">
          <div className="add-member-section-header">
            <h3>Contact Information</h3>
            <p>Optional contact and location details.</p>
          </div>

          <div className="add-member-fields">
            <div className="add-member-field">
              <label htmlFor="self-phoneNumber">Phone Number</label>
              <input
                id="self-phoneNumber"
                type="tel"
                value={form.phoneNumber ?? ""}
                onChange={event =>
                  updateField("phoneNumber", event.target.value)
                }
                placeholder="Enter phone number"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-email">Email Address</label>
              <input
                id="self-email"
                type="email"
                value={form.email ?? ""}
                onChange={event => updateField("email", event.target.value)}
                placeholder="Enter email address"
              />
            </div>

            <div className="add-member-field full-width">
              <label htmlFor="self-address">Current Address</label>
              <textarea
                id="self-address"
                value={form.address ?? ""}
                onChange={event => updateField("address", event.target.value)}
                placeholder="Enter your current address"
                rows={3}
              />
            </div>
          </div>
        </section>

        <section className="add-member-section">
          <div className="add-member-section-header">
            <h3>Personal Details</h3>
            <p>Additional information for your family record.</p>
          </div>

          <div className="add-member-fields">
            <div className="add-member-field">
              <label htmlFor="self-placeOfBirth">Place of Birth</label>
              <input
                id="self-placeOfBirth"
                value={form.placeOfBirth ?? ""}
                onChange={event =>
                  updateField("placeOfBirth", event.target.value)
                }
                placeholder="Place of birth"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-nativePlace">Native Place</label>
              <input
                id="self-nativePlace"
                value={form.nativePlace ?? ""}
                onChange={event =>
                  updateField("nativePlace", event.target.value)
                }
                placeholder="Native place"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-occupation">Occupation</label>
              <input
                id="self-occupation"
                value={form.occupation ?? ""}
                onChange={event =>
                  updateField("occupation", event.target.value)
                }
                placeholder="Occupation"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-education">Education</label>
              <input
                id="self-education"
                value={form.education ?? ""}
                onChange={event => updateField("education", event.target.value)}
                placeholder="Education"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="self-bloodGroup">Blood Group</label>
              <select
                id="self-bloodGroup"
                value={form.bloodGroup ?? ""}
                onChange={event =>
                  updateField("bloodGroup", event.target.value || null)
                }
              >
                <option value="">Select blood group</option>
                {["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"].map(
                  group => (
                    <option key={group} value={group}>
                      {group}
                    </option>
                  ),
                )}
              </select>
            </div>

            <div className="add-member-field full-width">
              <label htmlFor="self-notes">Notes</label>
              <textarea
                id="self-notes"
                value={form.notes ?? ""}
                onChange={event => updateField("notes", event.target.value)}
                placeholder="Add any additional information..."
                rows={4}
              />
            </div>
          </div>
        </section>

        {(validationError || error) && (
          <div className="add-member-form-error" role="alert">
            {validationError || error}
          </div>
        )}

        <div className="add-member-actions">
          {profile && (
            <button
              type="button"
              className="self-profile-cancel-button"
              onClick={() => {
                setIsEditing(false);
                setValidationError(null);
              }}
              disabled={submitting}
            >
              Cancel
            </button>
          )}

          <button
            type="submit"
            className="add-member-submit-button"
            disabled={submitting}
          >
            <UserRoundPlus size={17} />
            {submitting
              ? profile
                ? "Updating Profile..."
                : "Saving Profile..."
              : profile
                ? "Save Changes"
                : "Save My Profile"}
          </button>
        </div>
      </form>
    </div>
  );
}
