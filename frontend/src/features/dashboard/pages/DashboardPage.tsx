import { Link } from "react-router-dom";
import {
  Users,
  Network,
  Heart,
  UserPlus,
  GitBranch,
  CalendarHeart,
  ArrowRight,
  Sparkles,
} from "lucide-react";
import "./DashboardPage.css";

const dashboardStats = [
  {
    label: "Family Members",
    value: "—",
    description: "People in your family",
    icon: Users,
  },
  {
    label: "Relationships",
    value: "—",
    description: "Connections recorded",
    icon: Heart,
  },
  {
    label: "Family Tree",
    value: "—",
    description: "Your family generations",
    icon: Network,
  },
];

function DashboardPage() {
  return (
    <div className="dashboard-page">
      <section className="dashboard-welcome">
        <div className="welcome-content">
          <span className="welcome-eyebrow">
            <Sparkles size={15} />
            YOUR FAMILY SPACE
          </span>

          <h2>Every family has a story.</h2>

          <p>
            Bring your family together in one place. Preserve relationships,
            connect generations and keep your family history alive.
          </p>

          <Link to="/family-members" className="dashboard-primary-button">
            <UserPlus size={18} />
            Add Family Member
          </Link>
        </div>

        <div className="welcome-decoration" aria-hidden="true">
          <div className="welcome-icon-circle">
            <GitBranch size={54} strokeWidth={1.3} />
          </div>
        </div>
      </section>

      <section className="dashboard-section">
        <div className="dashboard-section-heading">
          <div>
            <h2>Your Family Overview</h2>
            <p>A quick look at your family connections.</p>
          </div>
        </div>

        <div className="dashboard-stats">
          {dashboardStats.map(stat => {
            const Icon = stat.icon;

            return (
              <article className="dashboard-stat-card" key={stat.label}>
                <div className="stat-card-top">
                  <span className="stat-icon">
                    <Icon size={21} />
                  </span>
                </div>

                <h3>{stat.value}</h3>
                <p className="stat-label">{stat.label}</p>
                <p className="stat-description">{stat.description}</p>
              </article>
            );
          })}
        </div>
      </section>

      <section className="dashboard-main-grid">
        <article className="dashboard-panel family-panel">
          <div className="panel-heading">
            <div>
              <h2>Your Family</h2>
              <p>Your family members and their stories.</p>
            </div>

            <Users size={21} />
          </div>

          <div className="dashboard-empty-state">
            <div className="empty-state-icon">
              <Users size={30} />
            </div>

            <h3>Your family story starts here</h3>

            <p>
              Add your first family member to begin building your family
              collection.
            </p>

            <Link to="/family-members" className="dashboard-text-link">
              Get started <ArrowRight size={16} />
            </Link>
          </div>
        </article>

        <article className="dashboard-panel quick-actions-panel">
          <div className="panel-heading">
            <div>
              <h2>Quick Actions</h2>
              <p>Pick up where your family story begins.</p>
            </div>

            <Sparkles size={21} />
          </div>

          <div className="quick-actions-list">
            <Link to="/family-members" className="quick-action-item">
              <span className="quick-action-icon">
                <UserPlus size={20} />
              </span>

              <span className="quick-action-text">
                <strong>Add Family Member</strong>
                <small>Add someone to your family.</small>
              </span>

              <ArrowRight size={17} />
            </Link>

            <Link to="/family-tree" className="quick-action-item">
              <span className="quick-action-icon">
                <Network size={20} />
              </span>

              <span className="quick-action-text">
                <strong>Explore Family Tree</strong>
                <small>See how generations connect.</small>
              </span>

              <ArrowRight size={17} />
            </Link>

            <Link to="/relationships" className="quick-action-item">
              <span className="quick-action-icon">
                <Heart size={20} />
              </span>

              <span className="quick-action-text">
                <strong>Manage Relationships</strong>
                <small>Connect family members.</small>
              </span>

              <ArrowRight size={17} />
            </Link>
          </div>
        </article>
      </section>

      <section className="dashboard-bottom-grid">
        <article className="dashboard-panel">
          <div className="panel-heading">
            <div>
              <h2>Upcoming Birthdays</h2>
              <p>Celebrate the special moments.</p>
            </div>

            <CalendarHeart size={21} />
          </div>

          <div className="dashboard-small-empty">
            Birthday information will appear here once family profiles are
            added.
          </div>
        </article>

        <article className="dashboard-panel">
          <div className="panel-heading">
            <div>
              <h2>Recently Added</h2>
              <p>Your latest family additions.</p>
            </div>

            <Users size={21} />
          </div>

          <div className="dashboard-small-empty">
            Your recently added family members will appear here.
          </div>
        </article>
      </section>
    </div>
  );
}

export default DashboardPage;
