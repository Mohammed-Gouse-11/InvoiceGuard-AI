import { useEffect, useState } from "react";
import { Search, Eye, RefreshCw, FileText } from "lucide-react";
import { Link, useLocation } from "react-router-dom";
import api from "../services/api";

const InvoiceList = () => {
  const [invoices, setInvoices] = useState([]);
  const [search, setSearch] = useState("");
  const location = useLocation();
useEffect(() => {
  const params = new URLSearchParams(location.search);
  setSearch(params.get("search") || "");
}, [location.search]);
  const [status, setStatus] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchInvoices = async () => {
  try {
    setLoading(true);
    setError("");

    const response = await api.get("/invoices");

    if (!Array.isArray(response.data)) {
      throw new Error("Invalid invoice data received from server.");
    }

    setInvoices(response.data);

  } catch (err) {
    console.error("Invoice loading error:", err);

    setError(
      err.response?.data?.message ||
      err.message ||
      "Unable to load invoices. Please check the backend."
    );

  } finally {
    setLoading(false);
  }
};

  useEffect(() => {
    fetchInvoices();
  }, []);

  const filteredInvoices = invoices.filter((invoice) => {
  const query = search.trim().toLowerCase();

  const searchMatch =
    !query ||
    invoice.invoiceNumber?.toLowerCase().includes(query) ||
    invoice.vendorName?.toLowerCase().includes(query);

  const statusMatch =
    status === "ALL" || invoice.status === status;

  return searchMatch && statusMatch;
});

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
    }).format(amount);
  };

  const getStatusClass = (value) => {
    switch (value) {
      case "APPROVED":
        return "status-approved";

      case "PENDING_REVIEW":
        return "status-pending";

      case "POTENTIAL_DUPLICATE":
        return "status-duplicate";

      case "REJECTED":
        return "status-rejected";

      case "NEEDS_REVIEW":
        return "status-review";

      default:
        return "";
    }
  };

  const formatStatus = (value) => {
    return value?.replaceAll("_", " ") || "UNKNOWN";
  };

  return (
    <div className="invoice-list-page">

      <div className="invoice-list-header">
        <div>
          <h1>All Invoices</h1>
          <p>Manage, search and monitor all your invoices.</p>
        </div>

        <button
  className="refresh-button"
  onClick={fetchInvoices}
  disabled={loading}
>
  <RefreshCw size={16} />
  {loading ? "Refreshing..." : "Refresh"}
</button>
      </div>

      <div className="invoice-summary">
        <div>
          <FileText size={21} />
          <span>Total Invoices</span>
          <strong>{invoices.length}</strong>
        </div>

        <div>
          <Search size={21} />
          <span>Filtered Results</span>
          <strong>{filteredInvoices.length}</strong>
        </div>
      </div>

      <div className="invoice-list-panel">

        <div className="invoice-filters">

          <div className="invoice-search">
            <Search size={18} />

            <input
              type="text"
              placeholder="Search invoice number or vendor..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <select
            value={status}
            onChange={(e) => setStatus(e.target.value)}
          >
            <option value="ALL">All Statuses</option>
            <option value="PENDING_REVIEW">Pending Review</option>
            <option value="NEEDS_REVIEW">Needs Review</option>
            <option value="APPROVED">Approved</option>
            <option value="POTENTIAL_DUPLICATE">Potential Duplicate</option>
            <option value="REJECTED">Rejected</option>
          </select>

        </div>

        {loading ? (

  <div className="invoice-message">
    Loading invoices...
  </div>
        ) : error ? (

          <div className="invoice-message error-message">
            {error}
          </div>

        ) : filteredInvoices.length === 0 ? (

          <div className="invoice-message">
            No invoices found.
          </div>

        ) : (

          <div className="table-container">

            <table className="invoice-table">

              <thead>
                <tr>
                  <th>INVOICE NUMBER</th>
                  <th>VENDOR</th>
                  <th>INVOICE DATE</th>
                  <th>DUE DATE</th>
                  <th>AMOUNT</th>
                  <th>STATUS</th>
                  <th>ACTION</th>
                </tr>
              </thead>

              <tbody>

                {filteredInvoices.map((invoice) => (

                  <tr key={invoice.id}>

                    <td className="invoice-id">
                      {invoice.invoiceNumber}
                    </td>

                    <td className="vendor-name">
                      {invoice.vendorName}
                    </td>

                    <td>{formatDate(invoice.invoiceDate)}</td>

                    <td>{formatDate(invoice.dueDate)}</td>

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
                        <Eye size={18} />
                      </Link>
                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

      </div>

    </div>
  );
};

export default InvoiceList;