import { NavLink } from "react-router-dom";
import {
  LayoutDashboard,
  Upload,
  FileText,
  ClipboardCheck,
  Copy,
  Settings,
  ShieldCheck
} from "lucide-react";

const Sidebar = () => {
  return (
    <aside className="sidebar">

      <div className="sidebar-logo">
        <div className="logo-icon">
          <ShieldCheck size={25} />
        </div>
        <div>
          <h2>InvoiceGuard</h2>
          <span>SMART INVOICE MANAGEMENT</span>
        </div>
      </div>

      <div className="sidebar-section">
        <p className="menu-label">MAIN MENU</p>

        <nav>
          <NavLink to="/" end className="nav-item">
            <LayoutDashboard size={19} />
            <span>Dashboard</span>
          </NavLink>

          <NavLink to="/upload" className="nav-item">
            <Upload size={19} />
            <span>Upload Invoice</span>
          </NavLink>

          <NavLink to="/invoices" className="nav-item">
            <FileText size={19} />
            <span>All Invoices</span>
          </NavLink>

          <NavLink to="/review" className="nav-item">
            <ClipboardCheck size={19} />
            <span>Review Invoices</span>
          </NavLink>

          <NavLink to="/duplicates" className="nav-item">
            <Copy size={19} />
            <span>Duplicates</span>
          </NavLink>
        </nav>
      </div>

      <div className="sidebar-bottom">
        <NavLink to="/settings" className="nav-item">
          <Settings size={19} />
          <span>Settings</span>
        </NavLink>

        <div className="sidebar-footer">
          <div className="footer-icon">IG</div>
          <div>
            <strong>InvoiceGuard</strong>
            <span>AI Powered Platform</span>
          </div>
        </div>
      </div>

    </aside>
  );
};

export default Sidebar;