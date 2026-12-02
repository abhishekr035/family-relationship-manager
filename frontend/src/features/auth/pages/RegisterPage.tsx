import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import { ArrowRight, Heart, Lock, Mail } from "lucide-react";

import { useAuth } from "../context/useAuth";
import type { ApiErrorResponse } from "../../../types/api";

import "./AuthPages.css";

function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorResponse>(error)) {
    return (
      error.response?.data?.message ||
      "Unable to create your account. Please try again."
    );
  }

  return "Something went wrong. Please try again.";
}

export default function RegisterPage() {
  const navigate = useNavigate();
  const { register } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage("");

    const normalizedEmail = email.trim().toLowerCase();

    if (!normalizedEmail || !password || !confirmPassword) {
      setErrorMessage("Please complete all fields.");
      return;
    }

    if (password.length < 8 || password.length > 72) {
      setErrorMessage("Password must contain between 8 and 72 characters.");
      return;
    }

    if (password !== confirmPassword) {
      setErrorMessage("Passwords do not match.");
      return;
    }

    try {
      setIsSubmitting(true);

      await register({
        email: normalizedEmail,
        password,
      });

      navigate("/", { replace: true });
    } catch (error: unknown) {
      setErrorMessage(getErrorMessage(error));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-brand">
          <div className="auth-brand-icon">
            <Heart size={25} />
          </div>

          <span>Family Roots</span>
        </div>

        <div className="auth-heading">
          <p className="auth-eyebrow">START YOUR FAMILY STORY</p>
          <h1>Create your account.</h1>
          <p>
            Begin building a private space for your family history,
            relationships, and memories.
          </p>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          {errorMessage && (
            <div className="auth-error" role="alert">
              {errorMessage}
            </div>
          )}

          <div className="auth-field">
            <label htmlFor="register-email">Email address</label>

            <div className="auth-input-wrapper">
              <Mail size={18} aria-hidden="true" />

              <input
                id="register-email"
                type="email"
                autoComplete="email"
                placeholder="you@example.com"
                value={email}
                onChange={event => setEmail(event.target.value)}
                required
              />
            </div>
          </div>

          <div className="auth-field">
            <label htmlFor="register-password">Password</label>

            <div className="auth-input-wrapper">
              <Lock size={18} aria-hidden="true" />

              <input
                id="register-password"
                type={showPassword ? "text" : "password"}
                autoComplete="new-password"
                placeholder="At least 8 characters"
                value={password}
                onChange={event => setPassword(event.target.value)}
                minLength={8}
                maxLength={72}
                required
              />

              <button
                type="button"
                className="auth-password-toggle"
                onClick={() => setShowPassword(current => !current)}
                aria-label={showPassword ? "Hide password" : "Show password"}
              >
                {showPassword ? "Hide" : "Show"}
              </button>
            </div>

            <span className="auth-helper">
              Use between 8 and 72 characters.
            </span>
          </div>

          <div className="auth-field">
            <label htmlFor="confirm-password">Confirm password</label>

            <div className="auth-input-wrapper">
              <Lock size={18} aria-hidden="true" />

              <input
                id="confirm-password"
                type="password"
                autoComplete="new-password"
                placeholder="Enter your password again"
                value={confirmPassword}
                onChange={event => setConfirmPassword(event.target.value)}
                minLength={8}
                maxLength={72}
                required
              />
            </div>
          </div>

          <button type="submit" className="auth-submit" disabled={isSubmitting}>
            {isSubmitting ? "Creating account..." : "Create account"}
            {!isSubmitting && <ArrowRight size={18} />}
          </button>
        </form>

        <p className="auth-footer">
          Already have an account? <Link to="/login">Sign in</Link>
        </p>

        <div className="auth-note">
          One account. One private home for your family.
        </div>
      </section>
    </main>
  );
}
