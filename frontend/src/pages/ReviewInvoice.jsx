import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Eye,
  RefreshCw,
  CheckCircle,
  XCircle,
  Clock,
  AlertTriangle,
  ClipboardCheck,
  LoaderCircle
} from "lucide-react";

import api from "../services/api";

function ReviewInvoice() {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [processingId, setProcessingId] = useState(null);
  const [activeTab, setActiveTab] = useState("ALL");

  const fetchInvoices = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/invoices");
      setInvoices(response.data);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load invoices."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInvoices();
  }, []);

  const reviewInvoices = invoices.filter((invoice) =>
    ["PENDING_REVIEW", "NEEDS_REVIEW", "POTENTIAL_DUPLICATE"]
      .includes(invoice.status)
  );

  const filteredInvoices = reviewInvoices.filter((invoice) => {
    if (activeTab === "PENDING") {
      return invoice.status === "PENDING_REVIEW";
    }

    if (activeTab === "REVIEW") {
      return invoice.status === "NEEDS_REVIEW";
    }

    if (activeTab === "DUPLICATES") {
      return invoice.status === "POTENTIAL_DUPLICATE";
    }

    return true;
  });

  const updateStatus = async (invoiceId, newStatus) => {
    const messages = {
      NEEDS_REVIEW: "Move this invoice into review?",
      APPROVED: "Are you sure you want to approve this invoice?",
      REJECTED: "Are you sure you want to reject this invoice?",
      POTENTIAL_DUPLICATE: "Flag this invoice as a potential duplicate?"
    };

    if (!window.confirm(messages[newStatus])) {
      return;
    }

    try {
      setProcessingId(invoiceId);

      await api.patch(`/invoices/${invoiceId}/status`, {
        status: newStatus
      });

      await fetchInvoices();

    } catch (err) {
      alert(
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Unable to update invoice status. Please try again."
      );
    } finally {
      setProcessingId(null);
    }
  };

  const formatAmount = (amount, currency) => {
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: currency || "INR",
      maximumFractionDigits: 2
    }).format(amount || 0);
  };

  const formatDate = (date) => {
    if (!date) return "-";

    return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric"
    });
  };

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

  const pendingCount = invoices.filter(
    (invoice) => invoice.status === "PENDING_REVIEW"
  ).length;

  const reviewCount = invoices.filter(
    (invoice) => invoice.status === "NEEDS_REVIEW"
  ).length;

  const duplicateCount = invoices.filter(
    (invoice) => invoice.status === "POTENTIAL_DUPLICATE"
  ).length;

  return (
    <div className="review-page">

      <div className="review-header">
        <div>
          <h1>Review Invoices</h1>
          <p>Verify extracted invoice information before approval.</p>
        </div>

        <button
          className="refresh-button"
          onClick={fetchInvoices}
          disabled={loading}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {/* SUMMARY CARDS */}

      <div className="review-stats">

        <div className="review-stat-card">
          <Clock />
          <div>
            <span>Pending Review</span>
            <strong>{pendingCount}</strong>
          </div>
        </div>

        <div className="review-stat-card">
          <ClipboardCheck />
          <div>
            <span>Under Review</span>
            <strong>{reviewCount}</strong>
          </div>
        </div>

        <div className="review-stat-card">
          <AlertTriangle />
          <div>
            <span>Potential Duplicates</span>
            <strong>{duplicateCount}</strong>
          </div>
        </div>

      </div>

      {/* REVIEW TABLE */}

      <div className="review-panel">

        <div className="review-panel-heading">
          <div>
            <h2>Invoice Verification</h2>
            <p>Review and manage uploaded invoices.</p>
          </div>
        </div>

        <div className="review-tabs">

          <button
            className={activeTab === "ALL" ? "active" : ""}
            onClick={() => setActiveTab("ALL")}
          >
            All ({reviewInvoices.length})
          </button>

          <button
            className={activeTab === "PENDING" ? "active" : ""}
            onClick={() => setActiveTab("PENDING")}
          >
            Pending ({pendingCount})
          </button>

          <button
            className={activeTab === "REVIEW" ? "active" : ""}
            onClick={() => setActiveTab("REVIEW")}
          >
            Under Review ({reviewCount})
          </button>

          <button
            className={activeTab === "DUPLICATES" ? "active" : ""}
            onClick={() => setActiveTab("DUPLICATES")}
          >
            Duplicates ({duplicateCount})
          </button>

        </div>

        {loading ? (

          <div className="review-message">
            <LoaderCircle className="spin" size={25} />
            Loading invoices...
          </div>

        ) : error ? (

          <div className="review-message error-message">
            {error}
          </div>

        ) : filteredInvoices.length === 0 ? (

          <div className="review-message">
            <CheckCircle size={30} />
            <p>No invoices found in this category.</p>
          </div>

        ) : (

          <div className="table-container">

            <table className="invoice-table">

              <thead>
                <tr>
                  <th>INVOICE</th>
                  <th>VENDOR</th>
                  <th>DATE</th>
                  <th>AMOUNT</th>
                  <th>STATUS</th>
                  <th>ACTIONS</th>
                </tr>
              </thead>

              <tbody>

                {filteredInvoices.map((invoice) => {

                  const isProcessing =
                    processingId === invoice.id;

                  return (

                    <tr key={invoice.id}>

                      <td className="invoice-id">
                        {invoice.invoiceNumber}
                      </td>

                      <td className="vendor-name">
                        {invoice.vendorName}
                      </td>

                      <td>
                        {formatDate(invoice.invoiceDate)}
                      </td>

                      <td className="invoice-amount">
                        {formatAmount(
                          invoice.total,
                          invoice.currency
                        )}
                      </td>

                      <td>
                        <span className={`status-badge ${getStatusClass(invoice.status)}`}>
                          {invoice.status.replaceAll("_", " ")}
                        </span>
                      </td>

                      <td>

                        <div className="review-actions">

                          <Link
                            to={`/invoices/${invoice.id}`}
                            className="view-button"
                            title="View invoice"
                          >
                            <Eye size={17} />
                          </Link>

                          {invoice.status === "PENDING_REVIEW" && (

                            <button
                              className="action-review"
                              disabled={isProcessing}
                              onClick={() =>
                                updateStatus(invoice.id, "NEEDS_REVIEW")
                              }
                            >
                              {isProcessing ? "Updating..." : "Start Review"}
                            </button>

                          )}

                          {invoice.status === "POTENTIAL_DUPLICATE" && (

                            <button
                              className="action-review"
                              disabled={isProcessing}
                              onClick={() =>
                                updateStatus(invoice.id, "NEEDS_REVIEW")
                              }
                            >
                              {isProcessing ? "Updating..." : "Review"}
                            </button>

                          )}

                          {invoice.status === "NEEDS_REVIEW" && (

                            <>
                              <button
                                className="action-approve"
                                disabled={isProcessing}
                                onClick={() =>
                                  updateStatus(invoice.id, "APPROVED")
                                }
                                title="Approve invoice"
                              >
                                <CheckCircle size={15} />
                              </button>

                              <button
                                className="action-reject"
                                disabled={isProcessing}
                                onClick={() =>
                                  updateStatus(invoice.id, "REJECTED")
                                }
                                title="Reject invoice"
                              >
                                <XCircle size={15} />
                              </button>

                              <button
                                className="action-duplicate"
                                disabled={isProcessing}
                                onClick={() =>
                                  updateStatus(invoice.id, "POTENTIAL_DUPLICATE")
                                }
                                title="Flag as duplicate"
                              >
                                <AlertTriangle size={15} />
                              </button>
                            </>

                          )}

                        </div>

                      </td>

                    </tr>

                  );
                })}

              </tbody>

            </table>

          </div>

        )}

      </div>

    </div>
  );
}

export default ReviewInvoice;