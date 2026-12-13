import { useEffect, useState } from "react";
import {
  User,
  ShieldCheck,
  Server,
  Sparkles,
  CheckCircle,
  XCircle,
  Info
} from "lucide-react";

import api from "../services/api";

const Settings = () => {
  const [backendStatus, setBackendStatus] = useState("Checking...");

  useEffect(() => {
    const checkBackend = async () => {
      try {
        await api.get("/invoices");
        setBackendStatus("Connected");
      } catch (error) {
        console.error("Backend connection error:", error);
        setBackendStatus("Disconnected");
      }
    };

    checkBackend();
  }, []);

  return (
    <div className="settings-page">

      <div className="page-header">
        <div>
          <h1>Settings</h1>
          <p>Manage your InvoiceGuard application information.</p>
        </div>
      </div>

      {/* ADMIN PROFILE */}

      <div className="settings-card">
        <div className="settings-card-heading">
          <User size={21} />
          <h3>Administrator Profile</h3>
        </div>

        <div className="settings-info">
          <div>
            <span>Name</span>
            <strong>Admin</strong>
          </div>

          <div>
            <span>Role</span>
            <strong>Administrator</strong>
          </div>

          <div>
            <span>Platform</span>
            <strong>InvoiceGuard</strong>
          </div>
        </div>
      </div>

      {/* BACKEND CONNECTION */}

      <div className="settings-card">
        <div className="settings-card-heading">
          <Server size={21} />
          <h3>Backend Connection</h3>
        </div>

        <div className="connection-status">
          {backendStatus === "Connected" ? (
            <CheckCircle size={22} color="#16a34a" />
          ) : backendStatus === "Disconnected" ? (
            <XCircle size={22} color="#dc2626" />
          ) : (
            <Info size={22} color="#64748b" />
          )}

          <div>
            <strong>{backendStatus}</strong>
            <p>Spring Boot API — localhost:8080</p>
          </div>
        </div>
      </div>

      {/* AI CONFIGURATION */}

      <div className="settings-card">
        <div className="settings-card-heading">
          <Sparkles size={21} />
          <h3>AI Configuration</h3>
        </div>

        <div className="settings-info">
          <div>
            <span>AI Provider</span>
            <strong>Google Gemini</strong>
          </div>

          <div>
            <span>Model</span>
            <strong>gemini-3.5-flash-lite</strong>
          </div>

          <div>
            <span>API Key Security</span>
            <strong>Stored on Backend</strong>
          </div>
        </div>

        <p className="settings-note">
          AI invoice extraction is handled securely by the Spring Boot backend.
          API credentials are not exposed in the frontend.
        </p>
      </div>

      {/* APPLICATION INFORMATION */}

      <div className="settings-card">
        <div className="settings-card-heading">
          <ShieldCheck size={21} />
          <h3>Application Information</h3>
        </div>

        <div className="settings-info">
          <div>
            <span>Application</span>
            <strong>InvoiceGuard</strong>
          </div>

          <div>
            <span>Version</span>
            <strong>1.0.0</strong>
          </div>

          <div>
            <span>Technology</span>
            <strong>React + Spring Boot</strong>
          </div>

          <div>
            <span>Database</span>
            <strong>PostgreSQL</strong>
          </div>
        </div>
      </div>

    </div>
  );
};

export default Settings;