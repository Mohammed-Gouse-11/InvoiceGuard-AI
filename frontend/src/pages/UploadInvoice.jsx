import { useState } from "react";
import {
  Upload,
  FileText,
  X,
  Sparkles,
  CheckCircle,
  AlertCircle,
  LoaderCircle
} from "lucide-react";

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

const UploadInvoice = () => {
  const [files, setFiles] = useState([]);
  const [isDragging, setIsDragging] = useState(false);
  const [isUploading, setIsUploading] = useState(false);
  const [results, setResults] = useState([]);

  const handleFiles = (selectedFiles) => {
    const pdfFiles = Array.from(selectedFiles).filter(
      (file) => file.type === "application/pdf" ||
        file.name.toLowerCase().endsWith(".pdf")
    );

    setFiles((previous) => {
      const combined = [...previous, ...pdfFiles];

      return combined.filter(
        (file, index, array) =>
          array.findIndex(
            (item) =>
              item.name === file.name &&
              item.size === file.size
          ) === index
      );
    });

    setResults([]);
  };

  const handleDrop = (event) => {
    event.preventDefault();
    setIsDragging(false);
    handleFiles(event.dataTransfer.files);
  };

  const removeFile = (index) => {
    setFiles((previous) =>
      previous.filter((_, fileIndex) => fileIndex !== index)
    );
  };

  const formatSize = (size) => {
    return (size / (1024 * 1024)).toFixed(2) + " MB";
  };

  const handleUpload = async () => {
    if (files.length === 0) {
      return;
    }

    setIsUploading(true);
    setResults([]);

    const formData = new FormData();

    if (files.length === 1) {
      formData.append("file", files[0]);
    } else {
      files.forEach((file) => {
        formData.append("files", file);
      });
    }

    try {
      const endpoint =
  files.length === 1
    ? `${API_BASE_URL}/invoices/upload-and-extract`
    : `${API_BASE_URL}/invoices/upload-multiple`;

      const response = await fetch(endpoint, {
        method: "POST",
        body: formData
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || data.error || "Invoice upload failed"
        );
      }

      const uploadResults =
        files.length === 1
          ? [{
              fileName: files[0].name,
              success: true,
              invoice: data,
              error: null
            }]
          : data;

      setResults(uploadResults);
      setFiles([]);

    } catch (error) {
      setResults([{
        fileName: "Upload request",
        success: false,
        error: error.message
      }]);

    } finally {
      setIsUploading(false);
    }
  };

  return (
    <div className="upload-page">

      <div className="upload-header">
        <div>
          <h1>Upload Invoices</h1>
          <p>
            Upload your PDF invoices and let AI extract
            the important information automatically.
          </p>
        </div>
      </div>

      <div className="upload-layout">

        <div className="upload-main">

          <div
            className={`drop-zone ${isDragging ? "dragging" : ""}`}
            onDragOver={(event) => {
              event.preventDefault();
              setIsDragging(true);
            }}
            onDragLeave={() => setIsDragging(false)}
            onDrop={handleDrop}
          >

            <div className="upload-icon">
              <Upload size={30} />
            </div>

            <h2>Drop your invoices here</h2>

            <p>or browse files from your computer</p>

            <label className="browse-button">
              Browse PDF Files
              <input
                type="file"
                accept=".pdf,application/pdf"
                multiple
                hidden
                onChange={(event) => {
                  handleFiles(event.target.files);
                  event.target.value = "";
                }}
              />
            </label>

            <span className="upload-limit">
              PDF files only · Maximum 10 MB per file
            </span>

          </div>

          {files.length > 0 && (

            <div className="selected-files">

              <div className="files-heading">
                <h3>Selected Files ({files.length})</h3>

                <button onClick={() => setFiles([])}>
                  Clear all
                </button>
              </div>

              {files.map((file, index) => (

                <div className="file-item" key={`${file.name}-${index}`}>

                  <div className="file-icon">
                    <FileText size={22} />
                  </div>

                  <div className="file-info">
                    <strong>{file.name}</strong>
                    <span>{formatSize(file.size)}</span>
                  </div>

                  <button
                    className="remove-file"
                    onClick={() => removeFile(index)}
                    disabled={isUploading}
                    title="Remove file"
                  >
                    <X size={18} />
                  </button>

                </div>

              ))}

              <button
                className="process-button"
                onClick={handleUpload}
                disabled={isUploading}
              >
                {isUploading ? (
                  <>
                    <LoaderCircle size={18} className="spin" />
                    Processing Invoices...
                  </>
                ) : (
                  <>
                    <Sparkles size={18} />
                    Upload & Extract with AI
                  </>
                )}
              </button>

            </div>

          )}

          {results.length > 0 && (

            <div className="upload-results">

              <h3>Processing Results</h3>

              {results.map((result, index) => (

                <div className="result-item" key={index}>

                  {result.success ? (
                    <CheckCircle className="result-success" size={21} />
                  ) : (
                    <AlertCircle className="result-error" size={21} />
                  )}

                  <div>
                    <strong>{result.fileName}</strong>

                    <p>
                      {result.success
                        ? `Invoice #${result.invoice?.invoiceNumber || "Processed"} · ${result.invoice?.status || "Saved"}`
                        : result.error}
                    </p>
                  </div>

                </div>

              ))}

            </div>

          )}

        </div>


        <div className="upload-sidebar">

          <div className="ai-card">

            <div className="ai-card-icon">
              <Sparkles size={23} />
            </div>

            <h3>AI-Powered Extraction</h3>

            <p>
              InvoiceGuard uses Google Gemini to
              automatically extract invoice information
              from your uploaded PDFs.
            </p>

            <div className="ai-feature">
              <CheckCircle size={16} />
              Vendor and invoice details
            </div>

            <div className="ai-feature">
              <CheckCircle size={16} />
              Invoice dates and amounts
            </div>

            <div className="ai-feature">
              <CheckCircle size={16} />
              Tax and currency information
            </div>

            <div className="ai-feature">
              <CheckCircle size={16} />
              Invoice line items
            </div>

          </div>

          <div className="upload-note">
            <AlertCircle size={19} />

            <div>
              <strong>Important</strong>
              <p>
                AI-extracted invoices are saved for
                human review. They are not automatically
                approved.
              </p>
            </div>

          </div>

        </div>

      </div>

    </div>
  );
};

export default UploadInvoice;