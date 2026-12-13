import { useEffect, useState } from "react";

import {
  FileText,
  Clock,
  CircleCheck,
  Copy,
  ArrowUpRight,
  Plus,
  Eye,
  TrendingUp,
  RefreshCw
} from "lucide-react";

import { Link } from "react-router-dom";
import api from "../services/api";

const Dashboard = () => {

  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchInvoices = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/invoices");

      if (!Array.isArray(response.data)) {
        throw new Error("Invalid invoice data received.");
      }

      setInvoices(response.data);

    } catch (err) {
      console.error("Dashboard loading error:", err);

      setError(
        err.response?.data?.message ||
        err.message ||
        "Unable to load dashboard data."
      );

    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInvoices();
  }, []);

  // Calculate live statistics

  const totalInvoices = invoices.length;

  const pendingInvoices = invoices.filter(
    invoice => invoice.status === "PENDING_REVIEW"
  ).length;

  const approvedInvoices = invoices.filter(
    invoice => invoice.status === "APPROVED"
  ).length;

  const duplicateInvoices = invoices.filter(
    invoice => invoice.status === "POTENTIAL_DUPLICATE"
  ).length;

  const stats = [
    {
      title: "Total Invoices",
      value: totalInvoices,
      description: "Total uploaded invoices",
      icon: FileText,
      color: "blue"
    },
    {
      title: "Pending Review",
      value: pendingInvoices,
      description: "Awaiting verification",
      icon: Clock,
      color: "orange"
    },
    {
      title: "Approved",
      value: approvedInvoices,
      description: "Successfully processed",
      icon: CircleCheck,
      color: "green"
    },
    {
      title: "Potential Duplicates",
      value: duplicateInvoices,
      description: "Require human review",
      icon: Copy,
      color: "red"
    }
  ];

  const getStatusClass = (status) => {
    switch (status) {
      case "APPROVED":
        return "status-approved";

      case "PENDING_REVIEW":
        return "status-pending";

      case "NEEDS_REVIEW":
        return "status-review";

      case "POTENTIAL_DUPLICATE":
        return "status-duplicate";

      case "REJECTED":
        return "status-rejected";

      default:
        return "";
    }
  };

  const formatStatus = (status) => {
    return status?.replaceAll("_", " ") || "UNKNOWN";
  };

  const formatDate = (date) => {
    if (!date) return "-";

    return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric"
    });
  };

  const formatAmount = (amount, currency) => {
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: currency || "INR",
      maximumFractionDigits: 2
    }).format(amount || 0);
  };

  // Latest invoices first

 const recentInvoices = [...invoices]
  .sort((a, b) => {
    const dateA = new Date(a.invoiceDate || 0).getTime();
    const dateB = new Date(b.invoiceDate || 0).getTime();

    return dateB - dateA || b.id - a.id;
  })
  .slice(0, 5);

  return (
    <div className="dashboard">

      {/* PAGE HEADER */}

      <div className="dashboard-header">

        <div>
          <h1>Dashboard Overview</h1>
          <p>
            Here's what's happening with your invoices today.
          </p>
        </div>

        <div style={{ display: "flex", gap: "12px" }}>

          <button
            className="refresh-button"
            onClick={fetchInvoices}
            disabled={loading}
          >
            <RefreshCw size={16} />
            {loading ? "Refreshing..." : "Refresh"}
          </button>

          <Link to="/upload" className="primary-button">
            <Plus size={18} />
            Upload Invoice
          </Link>

        </div>

      </div>


      {/* STATISTICS CARDS */}

      <div className="stats-grid">

        {stats.map((stat, index) => {

          const Icon = stat.icon;

          return (
            <div className="stat-card" key={index}>

              <div className="stat-card-top">

                <div className={`stat-icon ${stat.color}`}>
                  <Icon size={22} />
                </div>

                <span className="stat-change">
                  Live Data
                </span>

              </div>

              <h2>
                {loading ? "..." : error ? "—" : stat.value}
              </h2>

              <h4>{stat.title}</h4>

              <p>{stat.description}</p>

            </div>
          );
        })}

      </div>


      {/* ERROR MESSAGE */}

      {error && (
        <div className="invoice-message error-message">
          <p>{error}</p>

          <button onClick={fetchInvoices} disabled={loading}>
            Try Again
          </button>
        </div>
      )}


      {/* LOWER DASHBOARD */}

      <div className="dashboard-grid">

        {/* RECENT INVOICES */}

        <div className="dashboard-panel recent-panel">

          <div className="panel-header">

            <div>
              <h3>Recent Invoices</h3>
              <p>Overview of recently uploaded invoices</p>
            </div>

            <Link to="/invoices" className="view-all">
              View All <ArrowUpRight size={16} />
            </Link>

          </div>


          {loading ? (

            <div className="invoice-message">
              Loading recent invoices...
            </div>

          ) : !error && recentInvoices.length === 0 ? (

            <div className="invoice-message">
              No invoices uploaded yet.
            </div>

          ) : !error && (

            <div className="table-container">

              <table className="invoice-table">

                <thead>
                  <tr>
                    <th>INVOICE</th>
                    <th>VENDOR</th>
                    <th>DATE</th>
                    <th>AMOUNT</th>
                    <th>STATUS</th>
                    <th>ACTION</th>
                  </tr>
                </thead>

                <tbody>

                  {recentInvoices.map((invoice) => (

                    <tr key={invoice.id}>

                      <td className="invoice-id">
                        {invoice.invoiceNumber}
                      </td>

                      <td className="vendor-name">
                        {invoice.vendorName}
                      </td>

                      <td>{formatDate(invoice.invoiceDate)}</td>

                      <td className="invoice-amount">
                        {formatAmount(invoice.total, invoice.currency)}
                      </td>

                      <td>
                        <span className={`status-badge ${getStatusClass(invoice.status)}`}>
                          {formatStatus(invoice.status)}
                        </span>
                      </td>

                      <td>
                        <Link
                          to={`/invoices/${invoice.id}`}
                          className="view-button"
                          title="View invoice"
                        >
                          <Eye size={17} />
                        </Link>
                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

          )}

        </div>


        {/* QUICK ACTIONS */}

        <div className="dashboard-panel quick-panel">

          <div className="panel-header">
            <div>
              <h3>Quick Actions</h3>
              <p>Manage your workflow</p>
            </div>
          </div>

          <Link to="/upload" className="quick-action">
            <div className="quick-icon blue">
              <Plus size={21} />
            </div>

            <div>
              <h4>Upload Invoice</h4>
              <p>Upload and extract invoice data</p>
            </div>

            <ArrowUpRight size={17} />
          </Link>


          <Link to="/review" className="quick-action">
            <div className="quick-icon orange">
              <Clock size={21} />
            </div>

            <div>
              <h4>Review Invoices</h4>
              <p>Verify pending invoices</p>
            </div>

            <ArrowUpRight size={17} />
          </Link>


          <Link to="/duplicates" className="quick-action">
            <div className="quick-icon red">
              <Copy size={21} />
            </div>

            <div>
              <h4>Check Duplicates</h4>
              <p>Review potential duplicates</p>
            </div>

            <ArrowUpRight size={17} />
          </Link>


          <div className="dashboard-tip">
            <TrendingUp size={20} />

            <div>
              <strong>AI-Powered Processing</strong>
              <p>
                Gemini helps extract invoice information
                automatically, saving manual effort.
              </p>
            </div>

          </div>

        </div>

      </div>

    </div>
  );
};

export default Dashboard;