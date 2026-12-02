import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import { ArrowLeft, UserPlus } from "lucide-react";
import { familyMemberService } from "../services/familyMemberService";
import type {
  CreateFamilyMemberRequest,
  Gender,
  LivingStatus,
} from "../types/familyMember";
import "./AddFamilyMemberPage.css";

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

function AddFamilyMemberPage() {
  const navigate = useNavigate();
  const [today] = useState(() => new Date().toISOString().slice(0, 10));

  const [form, setForm] = useState<CreateFamilyMemberRequest>(initialForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const updateField = <K extends keyof CreateFamilyMemberRequest>(
    field: K,
    value: CreateFamilyMemberRequest[K],
  ) => {
    setForm(current => ({
      ...current,
      [field]: value,
    }));
  };

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);

    if (!form.fullName?.trim()) {
      setError("Please enter the family member's full name.");
      return;
    }

    if (!form.gender) {
      setError("Please select a gender.");
      return;
    }

    if (form.livingStatus === "DECEASED" && !form.dateOfDeath) {
      setError("Please enter the date of death.");
      return;
    }

    if (
      form.dateOfBirth &&
      form.dateOfDeath &&
      form.dateOfDeath < form.dateOfBirth
    ) {
      setError("Date of death cannot be before date of birth.");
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

    try {
      setSubmitting(true);

      await familyMemberService.create(request);

      navigate("/family-members", {
        replace: true,
        state: {
          message: "Family member added successfully.",
        },
      });
    } catch (submissionError) {
      if (axios.isAxiosError(submissionError)) {
        setError(
          submissionError.response?.data?.message ??
            "Unable to add family member. Please check your details and try again.",
        );
      } else {
        setError("Something went wrong. Please try again.");
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="add-member-page">
      <header className="add-member-header">
        <Link to="/family-members" className="dashboard-text-link">
          <ArrowLeft size={17} />
          Back to Family Members
        </Link>

        <h2>Add Family Member</h2>
        <p>
          Add someone's details and preserve their place in your family story.
        </p>
      </header>

      <form className="add-member-form" onSubmit={handleSubmit}>
        <section className="add-member-section">
          <div className="add-member-section-header">
            <h3>Basic Information</h3>
            <p>Start with the person's essential details.</p>
          </div>

          <div className="add-member-fields">
            <div className="add-member-field full-width">
              <label htmlFor="fullName">
                Full Name <span>*</span>
              </label>
              <input
                id="fullName"
                type="text"
                value={form.fullName}
                onChange={event => updateField("fullName", event.target.value)}
                placeholder="Enter full name"
                maxLength={150}
                required
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="dateOfBirth">Date of Birth</label>
              <input
                id="dateOfBirth"
                type="date"
                value={form.dateOfBirth ?? ""}
                max={today}
                onChange={event =>
                  updateField("dateOfBirth", event.target.value || null)
                }
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="gender">
                Gender <span>*</span>
              </label>
              <select
                id="gender"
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
              <label htmlFor="livingStatus">Living Status</label>
              <select
                id="livingStatus"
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
                <label htmlFor="dateOfDeath">
                  Date of Death <span>*</span>
                </label>
                <input
                  id="dateOfDeath"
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
              <label htmlFor="phoneNumber">Phone Number</label>
              <input
                id="phoneNumber"
                type="tel"
                value={form.phoneNumber ?? ""}
                onChange={event =>
                  updateField("phoneNumber", event.target.value)
                }
                placeholder="Enter phone number"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="email">Email Address</label>
              <input
                id="email"
                type="email"
                value={form.email ?? ""}
                onChange={event => updateField("email", event.target.value)}
                placeholder="Enter email address"
              />
            </div>

            <div className="add-member-field full-width">
              <label htmlFor="address">Current Address</label>
              <textarea
                id="address"
                value={form.address ?? ""}
                onChange={event => updateField("address", event.target.value)}
                placeholder="Enter current address"
                rows={3}
              />
            </div>
          </div>
        </section>

        <section className="add-member-section">
          <div className="add-member-section-header">
            <h3>Personal Details</h3>
            <p>Additional information to complete the profile.</p>
          </div>

          <div className="add-member-fields">
            <div className="add-member-field">
              <label htmlFor="placeOfBirth">Place of Birth</label>
              <input
                id="placeOfBirth"
                type="text"
                value={form.placeOfBirth ?? ""}
                onChange={event =>
                  updateField("placeOfBirth", event.target.value)
                }
                placeholder="Place of birth"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="nativePlace">Native Place</label>
              <input
                id="nativePlace"
                type="text"
                value={form.nativePlace ?? ""}
                onChange={event =>
                  updateField("nativePlace", event.target.value)
                }
                placeholder="Native place"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="occupation">Occupation</label>
              <input
                id="occupation"
                type="text"
                value={form.occupation ?? ""}
                onChange={event =>
                  updateField("occupation", event.target.value)
                }
                placeholder="Occupation"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="education">Education</label>
              <input
                id="education"
                type="text"
                value={form.education ?? ""}
                onChange={event => updateField("education", event.target.value)}
                placeholder="Education"
              />
            </div>

            <div className="add-member-field">
              <label htmlFor="bloodGroup">Blood Group</label>
              <select
                id="bloodGroup"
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
              <label htmlFor="notes">Notes</label>
              <textarea
                id="notes"
                value={form.notes ?? ""}
                onChange={event => updateField("notes", event.target.value)}
                placeholder="Add any additional information..."
                rows={4}
              />
            </div>
          </div>
        </section>

        {error && (
          <div className="add-member-form-error" role="alert">
            {error}
          </div>
        )}

        <div className="add-member-actions">
          <Link to="/family-members" className="add-member-cancel-button">
            Cancel
          </Link>

          <button
            type="submit"
            className="add-member-submit-button"
            disabled={submitting}
          >
            <UserPlus size={17} />
            {submitting ? "Saving..." : "Save Family Member"}
          </button>
        </div>
      </form>
    </div>
  );
}

export default AddFamilyMemberPage;
