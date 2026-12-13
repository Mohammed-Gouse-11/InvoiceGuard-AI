import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Copy,
  RefreshCw,
  Eye,
  AlertTriangle,
  CheckCircle,
  LoaderCircle
} from "lucide-react";

import api from "../services/api";

function DuplicateInvoices() {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [processingId, setProcessingId] = useState(null);

  const fetchInvoices = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/invoices");
      setInvoices(response.data);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load duplicate invoices."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInvoices();
  }, []);

  const duplicateInvoices = invoices.filter(
    (invoice) => invoice.status === "POTENTIAL_DUPLICATE"
  );

  const findMatchingInvoice = (duplicate) => {
    return invoices.find((invoice) => {
      if (invoice.id === duplicate.id) return false;

      const sameVendor =
        invoice.vendorName?.trim().toLowerCase() ===
        duplicate.vendorName?.trim().toLowerCase();

      const sameNumber =
        invoice.invoiceNumber?.trim().toLowerCase() ===
        duplicate.invoiceNumber?.trim().toLowerCase();

      return sameVendor && sameNumber;
    });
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

  const moveToReview = async (invoiceId) => {
    if (!window.confirm("Move this duplicate invoice into review?")) {
      return;
    }

    try {
      setProcessingId(invoiceId);

      await api.patch(`/invoices/${invoiceId}/status`, {
        status: "NEEDS_REVIEW"
      });

      await fetchInvoices();

    } catch (err) {
      alert(
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Unable to update invoice status."
      );
    } finally {
      setProcessingId(null);
    }
  };

  return (
    <div className="duplicate-page">

      <div className="duplicate-header">
        <div>
          <h1>Duplicate Invoices</h1>
          <p>
            Identify and review invoices that may have been uploaded more than once.
          </p>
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

      {/* SUMMARY */}

      <div className="duplicate-summary">

        <div className="duplicate-summary-card">
          <div className="duplicate-icon">
            <Copy size={23} />
          </div>

          <div>
            <span>Potential Duplicates</span>
            <strong>{duplicateInvoices.length}</strong>
          </div>
        </div>

        <div className="duplicate-summary-card">
          <div className="duplicate-icon warning-icon">
            <AlertTriangle size={23} />
          </div>

          <div>
            <span>Require Verification</span>
            <strong>{duplicateInvoices.length}</strong>
          </div>
        </div>

      </div>

      {/* DUPLICATE RECORDS */}

      <div className="duplicate-panel">

        <div className="duplicate-panel-heading">
          <div>
            <h2>Duplicate Detection Results</h2>
            <p>Compare matching invoice records before taking action.</p>
          </div>
        </div>

        {loading ? (

          <div className="duplicate-message">
            <LoaderCircle className="spin" size={25} />
            Loading duplicate invoices...
          </div>

        ) : error ? (

          <div className="duplicate-message error-message">
            {error}
          </div>

        ) : duplicateInvoices.length === 0 ? (

          <div className="duplicate-message">
            <CheckCircle size={35} />
            <h3>No Potential Duplicates Found</h3>
            <p>All currently flagged invoices have been reviewed.</p>
          </div>

        ) : (

          <div className="duplicate-list">

            {duplicateInvoices.map((duplicate) => {

              const matchingInvoice = findMatchingInvoice(duplicate);

              const isProcessing = processingId === duplicate.id;

              return (

                <div className="duplicate-card" key={duplicate.id}>

                  <div className="duplicate-card-header">

                    <div>
                      <span className="duplicate-label">
                        <AlertTriangle size={14} />
                        Potential Duplicate
                      </span>

                      <h3>{duplicate.invoiceNumber}</h3>

                      <p>{duplicate.vendorName}</p>
                    </div>

                    <Link
                      to={`/invoices/${duplicate.id}`}
                      className="view-button"
                      title="View duplicate invoice"
                    >
                      <Eye size={18} />
                    </Link>

                  </div>

                  <div className="duplicate-comparison">

                    <div className="comparison-box">

                      <span>FLAGGED INVOICE</span>

                      <strong>Invoice #{duplicate.id}</strong>

                      <p>
                        Date: {formatDate(duplicate.invoiceDate)}
                      </p>

                      <p>
                        Amount: {formatAmount(
                          duplicate.total,
                          duplicate.currency
                        )}
                      </p>

                      <span className="status-badge status-duplicate">
                        POTENTIAL DUPLICATE
                      </span>

                    </div>

                    <div className="comparison-divider">
                      <Copy size={20} />
                    </div>

                    <div className="comparison-box">

                      <span>MATCHING RECORD</span>

                      {matchingInvoice ? (

                        <>
                          <strong>Invoice #{matchingInvoice.id}</strong>

                          <p>
                            Date: {formatDate(matchingInvoice.invoiceDate)}
                          </p>

                          <p>
                            Amount: {formatAmount(
                              matchingInvoice.total,
                              matchingInvoice.currency
                            )}
                          </p>

                          <span className={`status-badge ${
                            matchingInvoice.status === "APPROVED"
                              ? "status-approved"
                              : "status-pending"
                          }`}>
                            {matchingInvoice.status.replaceAll("_", " ")}
                          </span>

                          <Link
                            to={`/invoices/${matchingInvoice.id}`}
                            className="matching-link"
                          >
                            View matching invoice
                          </Link>
                        </>

                      ) : (

                        <p>No matching record currently found.</p>

                      )}

                    </div>

                  </div>

                  <div className="duplicate-card-footer">

                    <p>
                      Both records are preserved for human verification.
                    </p>

                    <button
                      className="action-review"
                      disabled={isProcessing}
                      onClick={() => moveToReview(duplicate.id)}
                    >
                      {isProcessing ? "Updating..." : "Move to Review"}
                    </button>

                  </div>

                </div>

              );

            })}

          </div>

        )}

      </div>

    </div>
  );
}

export default DuplicateInvoices;