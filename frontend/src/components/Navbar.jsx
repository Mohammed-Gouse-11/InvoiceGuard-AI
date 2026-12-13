import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Search, Bell, HelpCircle } from "lucide-react";

const Navbar = () => {
  const [search, setSearch] = useState("");
  const navigate = useNavigate();

  const handleSearch = (e) => {
    e.preventDefault();

    const query = search.trim();

    if (!query) return;

    navigate(`/invoices?search=${encodeURIComponent(query)}`);
  };

  return (
    <header className="navbar">

      <div className="navbar-heading">
        <h2>Invoice Management</h2>
        <p>Manage and monitor your invoices in one place.</p>
      </div>

      <div className="navbar-actions">

        <form className="navbar-search" onSubmit={handleSearch}>
          <Search size={18} />

          <input
            type="text"
            placeholder="Search invoices..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </form>

        <button className="icon-button" title="Help">
          <HelpCircle size={20} />
        </button>

        <button
          className="icon-button notification-button"
          title="Notifications"
        >
          <Bell size={20} />
          <span className="notification-dot"></span>
        </button>

        <div className="profile">
          <div className="profile-avatar">IG</div>

          <div className="profile-info">
            <strong>Admin</strong>
            <span>Administrator</span>
          </div>
        </div>

      </div>
    </header>
  );
};

export default Navbar;