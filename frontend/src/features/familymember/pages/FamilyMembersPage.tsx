import { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { Search, Users, UserPlus, RefreshCw } from "lucide-react";
import { useFamilyMembers } from "../hooks/useFamilyMembers";
import "./FamilyMembersPage.css";

function FamilyMembersPage() {
  const { members, loading, error, refresh } = useFamilyMembers();
  const [searchTerm, setSearchTerm] = useState("");

  const filteredMembers = useMemo(() => {
    const normalizedSearch = searchTerm.trim().toLowerCase();

    if (!normalizedSearch) {
      return members;
    }

    return members.filter(member =>
      member.fullName.toLowerCase().includes(normalizedSearch),
    );
  }, [members, searchTerm]);

  return (
    <div className="family-members-page">
      <header className="family-members-header">
        <div>
          <h2>Family Members</h2>
          <p>Everyone who makes your family special.</p>
        </div>

        <Link to="/family-members/new" className="family-members-add-button">
          <UserPlus size={18} />
          Add Family Member
        </Link>
      </header>

      <section className="family-members-toolbar">
        <label className="family-members-search">
          <Search size={18} />
          <input
            type="search"
            placeholder="Search family members..."
            value={searchTerm}
            onChange={event => setSearchTerm(event.target.value)}
            aria-label="Search family members"
          />
        </label>

        <span className="family-members-count">
          {members.length} {members.length === 1 ? "member" : "members"}
        </span>
      </section>

      {loading ? (
        <div className="family-members-message" role="status">
          Loading family members...
        </div>
      ) : error ? (
        <div className="family-members-empty">
          <div className="family-members-empty-icon">
            <RefreshCw size={28} />
          </div>

          <h3>Couldn't load family members</h3>
          <p>{error}</p>

          <button
            type="button"
            className="family-members-add-button"
            onClick={() => void refresh()}
          >
            <RefreshCw size={17} />
            Try Again
          </button>
        </div>
      ) : filteredMembers.length === 0 ? (
        <div className="family-members-empty">
          <div className="family-members-empty-icon">
            <Users size={30} />
          </div>

          <h3>
            {searchTerm
              ? "No matching family members"
              : "Your family story starts here"}
          </h3>

          <p>
            {searchTerm
              ? "Try searching with a different name."
              : "Add your first family member to begin building your family collection."}
          </p>

          {!searchTerm && (
            <Link
              to="/family-members/new"
              className="family-members-add-button"
            >
              <UserPlus size={17} />
              Add Family Member
            </Link>
          )}
        </div>
      ) : (
        <section className="family-members-grid">
          {filteredMembers.map(member => (
            <article className="family-member-card" key={member.id}>
              <div className="family-member-card-top">
                <div className="family-member-avatar">
                  {member.fullName.charAt(0).toUpperCase()}
                </div>

                <div className="family-member-info">
                  <h3>{member.fullName}</h3>
                  <p>{member.self ? "You" : "Family member"}</p>
                </div>
              </div>

              <span className="family-member-badge">
                {member.livingStatus === "DECEASED" ? "Deceased" : "Living"}
              </span>
            </article>
          ))}
        </section>
      )}
    </div>
  );
}

export default FamilyMembersPage;
