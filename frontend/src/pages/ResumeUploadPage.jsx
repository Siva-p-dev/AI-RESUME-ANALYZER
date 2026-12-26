import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Upload, Trash2, RefreshCw, Sparkles, Eye, FileUp, X } from 'lucide-react';
import api from '../services/api';

const ACCEPTED_EXTENSIONS = ['pdf', 'docx', 'png', 'jpg', 'jpeg', 'webp'];
const MAX_SIZE_BYTES = 10 * 1024 * 1024;

export default function ResumeUploadPage() {
  const navigate = useNavigate();
  const fileInputRef = useRef(null);
  const [resumes, setResumes] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [isDragging, setIsDragging] = useState(false);
  const [previewResume, setPreviewResume] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [analyzingId, setAnalyzingId] = useState(null);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadResumes = async () => {
    try {
      const res = await api.get('/resumes');
      setResumes(res.data || []);
    } catch {
      setError('Failed to load resumes');
    }
  };

  useEffect(() => {
    loadResumes();
  }, []);

  const validateAndSelectFile = (file) => {
    if (!file) return;
    setError('');
    const ext = file.name.split('.').pop()?.toLowerCase() || '';
    if (!ACCEPTED_EXTENSIONS.includes(ext)) {
      setError('Unsupported file format. Please upload PDF, DOCX, PNG, JPG, JPEG, or WEBP.');
      return;
    }
    if (file.size > MAX_SIZE_BYTES) {
      setError('File size must not exceed 10 MB.');
      return;
    }
    setSelectedFile(file);
  };

  const handleDragOver = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(true);
  };

  const handleDragLeave = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
    const droppedFile = e.dataTransfer?.files?.[0];
    validateAndSelectFile(droppedFile);
  };

  const handleUpload = async (e, existingResumeId = null) => {
    if (e) e.preventDefault();
    if (!selectedFile) {
      setError('Please select or drop a PDF, DOCX, or resume image file first.');
      return;
    }
    setError('');
    setMessage('');
    setUploading(true);
    const formData = new FormData();
    formData.append('file', selectedFile);
    if (existingResumeId) formData.append('resumeId', existingResumeId);

    try {
      const res = await api.post('/resumes/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setMessage(`Uploaded "${res.data.fileName}" (v${res.data.versionNumber}) and extracted text successfully.`);
      setSelectedFile(null);
      if (fileInputRef.current) fileInputRef.current.value = '';
      setPreviewResume(res.data);
      await loadResumes();
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed.');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id) => {
    setError('');
    try {
      await api.delete(`/resumes/${id}`);
      if (previewResume?.id === id) setPreviewResume(null);
      await loadResumes();
    } catch (err) {
      setError(err.response?.data?.message || 'Delete failed.');
    }
  };

  const handleAnalyze = async (id) => {
    setError('');
    setAnalyzingId(id);
    try {
      const res = await api.post(`/analysis/resume/${id}`);
      navigate(`/analysis/${res.data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'AI analysis failed.');
    } finally {
      setAnalyzingId(null);
    }
  };

  return (
    <div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.35rem' }}>Upload &amp; Manage Resumes</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem', fontSize: '0.92rem' }}>
        Drag &amp; drop or browse PDF, DOCX, or resume images (PNG, JPG, WEBP) up to 10 MB. Preview extracted text before running AI analysis.
      </p>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <form onSubmit={(e) => handleUpload(e)}>
          <div
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
            style={{
              border: `2px dashed ${isDragging ? 'var(--primary)' : 'var(--border)'}`,
              background: isDragging ? 'var(--primary-soft)' : 'var(--background)',
              borderRadius: '12px',
              padding: '2rem 1.25rem',
              textAlign: 'center',
              cursor: 'pointer',
              transition: 'border-color 0.2s ease, background 0.2s ease',
              marginBottom: '1rem'
            }}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept=".pdf,.docx,.png,.jpg,.jpeg,.webp"
              onChange={(e) => validateAndSelectFile(e.target.files?.[0] || null)}
              style={{ display: 'none' }}
            />
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '0.5rem' }}>
              <div
                style={{
                  width: '48px',
                  height: '48px',
                  borderRadius: '12px',
                  background: 'var(--primary-soft)',
                  color: 'var(--primary)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <FileUp size={24} />
              </div>
              <div style={{ fontWeight: 700, fontSize: '1rem', color: 'var(--text-main)' }}>
                {isDragging ? 'Drop your resume here' : 'Drag & drop your resume here, or click to browse'}
              </div>
              <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                Supports PDF, DOCX, PNG, JPG, JPEG, WEBP (Max 10 MB)
              </div>
            </div>
          </div>

          {selectedFile && (
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: '0.75rem',
                padding: '0.75rem 1rem',
                background: 'var(--primary-soft)',
                border: '1px solid var(--primary-border)',
                borderRadius: '10px',
                marginBottom: '1rem',
                flexWrap: 'wrap'
              }}
            >
              <div style={{ fontSize: '0.9rem' }}>
                <strong>Selected:</strong> {selectedFile.name}{' '}
                <span style={{ color: 'var(--text-muted)' }}>
                  ({(selectedFile.size / 1024).toFixed(1)} KB)
                </span>
              </div>
              <button
                type="button"
                className="btn btn-secondary"
                style={{ padding: '0.35rem 0.65rem', fontSize: '0.82rem' }}
                onClick={() => {
                  setSelectedFile(null);
                  if (fileInputRef.current) fileInputRef.current.value = '';
                }}
              >
                <X size={14} /> Clear
              </button>
            </div>
          )}

          <button type="submit" className="btn btn-primary" disabled={uploading || !selectedFile}>
            <Upload size={16} />
            {uploading ? 'Uploading & Extracting...' : 'Upload New Resume'}
          </button>
        </form>
      </div>

      <div className="grid-2">
        <div className="card">
          <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Your Resumes</h3>
          {resumes.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No resumes uploaded yet.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              {resumes.map((r) => (
                <div
                  key={r.id}
                  style={{
                    border: '1px solid var(--border)',
                    borderRadius: '10px',
                    padding: '1rem',
                    background: previewResume?.id === r.id ? 'var(--primary-soft)' : 'var(--background)'
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                    <strong style={{ fontSize: '0.96rem' }}>{r.fileName}</strong>
                    <span className="badge badge-blue">v{r.versionNumber} · {r.fileType}</span>
                  </div>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginBottom: '0.8rem' }}>
                    Size: {(r.fileSizeBytes / 1024).toFixed(1)} KB · Uploaded {new Date(r.uploadedAt).toLocaleString()}
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                    <button type="button" className="btn btn-primary" onClick={() => handleAnalyze(r.id)} disabled={analyzingId === r.id}>
                      <Sparkles size={15} />
                      {analyzingId === r.id ? 'Analyzing...' : 'Analyze with AI'}
                    </button>
                    <button type="button" className="btn btn-secondary" onClick={() => setPreviewResume(r)}>
                      <Eye size={15} /> Preview Text
                    </button>
                    {selectedFile && (
                      <button type="button" className="btn btn-secondary" onClick={() => handleUpload(null, r.id)}>
                        <RefreshCw size={15} /> Update Version
                      </button>
                    )}
                    <button type="button" className="btn btn-danger" onClick={() => handleDelete(r.id)}>
                      <Trash2 size={15} /> Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Extracted Text Preview</h3>
          {previewResume ? (
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '0.75rem' }}>
                Showing extracted text for <strong>{previewResume.fileName}</strong> (v{previewResume.versionNumber})
              </div>
              <pre
                style={{
                  whiteSpace: 'pre-wrap',
                  wordBreak: 'break-word',
                  background: 'var(--background)',
                  border: '1px solid var(--border)',
                  borderRadius: '8px',
                  padding: '1rem',
                  maxHeight: '460px',
                  overflowY: 'auto',
                  fontSize: '0.84rem',
                  lineHeight: 1.55
                }}
              >
                {previewResume.extractedText}
              </pre>
            </div>
          ) : (
            <p style={{ color: 'var(--text-muted)' }}>Select "Preview Text" on any uploaded resume to inspect extracted content.</p>
          )}
        </div>
      </div>
    </div>
  );
}
