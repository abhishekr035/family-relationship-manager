import { useState, type FormEvent } from "react";
import axios from "axios";
import { Link2, X } from "lucide-react";

import { relationshipService } from "../services/relationshipService";
import type {
  FamilyTreeMember,
  ParentageType,
  RelationshipType,
} from "../types/familyTree";

import "./ConnectFamilyMemberDialog.css";

interface ConnectFamilyMemberDialogProps {
  member: FamilyTreeMember;
  selfMember: FamilyTreeMember;
  onClose: () => void;
  onConnected: () => void;
}

type ConnectionOption = "PARENT_OF_ME" | "CHILD_OF_ME" | "SIBLING_OF_ME";

export default function ConnectFamilyMemberDialog({
  member,
  selfMember,
  onClose,
  onConnected,
}: ConnectFamilyMemberDialogProps) {
  const [connection, setConnection] =
    useState<ConnectionOption>("PARENT_OF_ME");

  const [parentageType, setParentageType] =
    useState<ParentageType>("BIOLOGICAL");

  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);

    if (member.id === selfMember.id) {
      setError("You cannot connect your profile to itself.");
      return;
    }

    let relationshipType: RelationshipType;
    let sourceMemberId: string;
    let targetMemberId: string;
    let selectedParentageType: ParentageType | null = null;

    if (connection === "PARENT_OF_ME") {
      relationshipType = "PARENT_OF";
      sourceMemberId = member.id;
      targetMemberId = selfMember.id;
      selectedParentageType = parentageType;
    } else if (connection === "CHILD_OF_ME") {
      relationshipType = "PARENT_OF";
      sourceMemberId = selfMember.id;
      targetMemberId = member.id;
      selectedParentageType = parentageType;
    } else {
      relationshipType = "SIBLING_OF";
      sourceMemberId = selfMember.id;
      targetMemberId = member.id;
    }

    try {
      setSaving(true);

      await relationshipService.create({
        sourceMemberId,
        targetMemberId,
        relationshipType,
        parentageType: selectedParentageType,
      });

      onConnected();
    } catch (submissionError) {
      if (axios.isAxiosError(submissionError)) {
        setError(
          submissionError.response?.data?.message ??
            "Unable to connect this family member. Please try again.",
        );
      } else {
        setError("Something went wrong. Please try again.");
      }
    } finally {
      setSaving(false);
    }
  };

  return (
    <div
      className="connect-member-overlay"
      onMouseDown={event => {
        if (event.target === event.currentTarget && !saving) {
          onClose();
        }
      }}
    >
      <section
        className="connect-member-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="connect-member-title"
      >
        <header className="connect-member-header">
          <div>
            <span className="connect-member-eyebrow">FAMILY CONNECTION</span>
            <h2 id="connect-member-title">Connect Family Member</h2>
            <p>Connect {member.fullName} to your family tree.</p>
          </div>

          <button
            type="button"
            className="connect-member-close"
            onClick={onClose}
            disabled={saving}
            aria-label="Close dialog"
          >
            <X size={20} />
          </button>
        </header>

        <form onSubmit={handleSubmit}>
          <div className="connect-member-person">
            <span>Selected family member</span>
            <strong>{member.fullName}</strong>
          </div>

          <div className="connect-member-field">
            <label htmlFor="connection-type">
              How is this person related to you?
            </label>

            <select
              id="connection-type"
              value={connection}
              onChange={event => {
                setConnection(event.target.value as ConnectionOption);
                setError(null);
              }}
              disabled={saving}
            >
              <option value="PARENT_OF_ME">Parent of me</option>
              <option value="CHILD_OF_ME">Child of me</option>
              <option value="SIBLING_OF_ME">Brother / Sister of me</option>
            </select>
          </div>

          {connection !== "SIBLING_OF_ME" && (
            <div className="connect-member-field">
              <label htmlFor="parentage-type">Parentage type</label>

              <select
                id="parentage-type"
                value={parentageType}
                onChange={event =>
                  setParentageType(event.target.value as ParentageType)
                }
                disabled={saving}
              >
                <option value="BIOLOGICAL">Biological</option>
                <option value="ADOPTIVE">Adoptive</option>
              </select>
            </div>
          )}

          <div className="connect-member-preview">
            <span>Relationship to be created</span>

            <strong>
              {connection === "PARENT_OF_ME"
                ? `${member.fullName} → ${selfMember.fullName}`
                : connection === "CHILD_OF_ME"
                  ? `${selfMember.fullName} → ${member.fullName}`
                  : `${selfMember.fullName} ↔ ${member.fullName}`}
            </strong>

            <p>
              {connection === "SIBLING_OF_ME"
                ? "Sibling relationship"
                : `${parentageType.toLowerCase()} parent-child relationship`}
            </p>
          </div>

          {error && (
            <div className="connect-member-error" role="alert">
              {error}
            </div>
          )}

          <footer className="connect-member-actions">
            <button
              type="button"
              className="connect-member-cancel"
              onClick={onClose}
              disabled={saving}
            >
              Cancel
            </button>

            <button
              type="submit"
              className="connect-member-submit"
              disabled={saving}
            >
              <Link2 size={16} />
              {saving ? "Connecting..." : "Connect Member"}
            </button>
          </footer>
        </form>
      </section>
    </div>
  );
}
