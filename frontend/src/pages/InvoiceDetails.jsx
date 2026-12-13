import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  FileText,
  CalendarDays,
  Building2,
  IndianRupee,
  CheckCircle,
  Clock,
  AlertTriangle,
  Download,
  LoaderCircle
} from "lucide-react";

import api from "../services/api";

function InvoiceDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [invoice, setInvoice] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchInvoice = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await api.get(`/invoices/${id}`);
        setInvoice(response.data);

      } catch (err) {
        setError(
          err.response?.data?.message ||
          "Unable to load invoice details."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchInvoice();
  }, [id]);

  const formatDate = (date) => {
    if (!date) return "-";

    return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "long",
      year: "numeric"
    });
  };

  const formatAmount = (amount) => {
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: invoice?.currency || "INR",
      minimumFractionDigits: 2
    }).format(amount || 0);
  };

  const getStatusClass = (status) => {
    switch (status) {
      case "APPROVED":
        return "status-approved";

      case "PENDING_REVIEW":
        return "status-pending";

      case "POTENTIAL_DUPLICATE":
        return "status-duplicate";

      case "REJECTED":
        return "status-rejected";

      default:
        return "";
    }
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case "APPROVED":
        return <CheckCircle size={17} />;

      case "POTENTIAL_DUPLICATE":
        return <AlertTriangle size={17} />;

      default:
        return <Clock size={17} />;
    }
  };

  if (loading) {
    return (
      <div className="invoice-detail-message">
        <LoaderCircle className="spin" size={25} />
        <p>Loading invoice details...</p>
      </div>
    );
  }

  if (error || !invoice) {
    return (
      <div className="invoice-detail-message error-message">
        {error || "Invoice not found."}

        <button onClick={() => navigate("/invoices")}>
          Back to Invoices
        </button>
      </div>
    );
  }

  return (
    <div className="invoice-details-page">

      <button
        className="back-button"
        onClick={() => navigate("/invoices")}
      >
        <ArrowLeft size={17} />
        Back to Invoices
      </button>

      <div className="detail-header">

        <div>
          <h1>Invoice Details</h1>
          <p>Complete information about this invoice.</p>
        </div>

        <span className={`status-badge ${getStatusClass(invoice.status)}`}>
          {getStatusIcon(invoice.status)}
          {invoice.status?.replaceAll("_", " ")}
        </span>

      </div>

      {/* INVOICE OVERVIEW */}

      <div className="detail-card">

        <div className="detail-card-heading">
          <FileText size={20} />
          <h2>Invoice Overview</h2>
        </div>

        <div className="detail-grid">

          <div>
            <span>Invoice Number</span>
            <strong>{invoice.invoiceNumber}</strong>
          </div>

          <div>
            <span>Vendor Name</span>
            <strong>{invoice.vendorName}</strong>
          </div>

          <div>
            <span>Invoice Date</span>
            <strong>{formatDate(invoice.invoiceDate)}</strong>
          </div>

          <div>
            <span>Due Date</span>
            <strong>{formatDate(invoice.dueDate)}</strong>
          </div>

          <div>
            <span>Currency</span>
            <strong>{invoice.currency}</strong>
          </div>

          <div>
            <span>Invoice ID</span>
            <strong>#{invoice.id}</strong>
          </div>

        </div>

      </div>

      {/* FINANCIAL SUMMARY */}

      <div className="detail-card">

        <div className="detail-card-heading">
          <IndianRupee size={20} />
          <h2>Financial Summary</h2>
        </div>

        <div className="financial-summary">

          <div>
            <span>Subtotal</span>
            <strong>{formatAmount(invoice.subtotal)}</strong>
          </div>

          <div>
            <span>Tax</span>
            <strong>{formatAmount(invoice.tax)}</strong>
          </div>

          <div className="grand-total">
            <span>Total Amount</span>
            <strong>{formatAmount(invoice.total)}</strong>
          </div>

        </div>

      </div>

      {/* INVOICE ITEMS */}

      <div className="detail-card">

        <div className="detail-card-heading">
          <FileText size={20} />
          <h2>Invoice Items</h2>
        </div>

        {invoice.items?.length > 0 ? (

          <div className="table-container">

            <table className="invoice-table">

              <thead>
                <tr>
                  <th>DESCRIPTION</th>
                  <th>QUANTITY</th>
                  <th>UNIT PRICE</th>
                  <th>TOTAL</th>
                </tr>
              </thead>

              <tbody>

                {invoice.items.map((item) => (

                  <tr key={item.id}>
                    <td>{item.description}</td>
                    <td>{item.quantity}</td>
                    <td>{formatAmount(item.unitPrice)}</td>
                    <td className="invoice-amount">
                      {formatAmount(item.total)}
                    </td>
                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        ) : (
          <p className="empty-items">No invoice items available.</p>
        )}

      </div>

      {/* DOCUMENT INFORMATION */}

      <div className="detail-card">

        <div className="detail-card-heading">
          <Building2 size={20} />
          <h2>Uploaded Document</h2>
        </div>

        <div className="document-info">

          <div className="document-icon">
            <FileText size={25} />
          </div>

          <div className="document-name">
            <strong>{invoice.originalFileName || "Original filename unavailable"}</strong>
            <span>PDF Invoice</span>
          </div>

          <span className="document-id">
            ID: {invoice.id}
          </span>

        </div>

        <div className="review-notice">
          {invoice.status === "POTENTIAL_DUPLICATE"
            ? "This invoice has been flagged as a potential duplicate and requires human review."
            : invoice.status === "PENDING_REVIEW"
            ? "This invoice is awaiting human verification."
            : invoice.status === "APPROVED"
            ? "This invoice has been approved."
            : "Review the invoice status before taking further action."}
        </div>

      </div>

    </div>
  );
}

export default InvoiceDetails;