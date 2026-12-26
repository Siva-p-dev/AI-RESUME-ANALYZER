import { useEffect, useState } from 'react';
import { GitCompare, AlertTriangle, CheckCircle2 } from 'lucide-react';
import api from '../services/api';
import ScoreGauge from '../components/ScoreGauge';

export default function JobMatchingPage() {
  const [resumes, setResumes] = useState([]);
  const [resumeId, setResumeId] = useState('');
  const [jobTitle, setJobTitle] = useState('');
  const [jobDescription, setJobDescription] = useState('');
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([api.get('/resumes'), api.get('/matching/history')])
      .then(([r, h]) => {
        const list = r.data || [];
        setResumes(list);
        if (list.length > 0) setResumeId(String(list[0].id));
        setHistory(h.data || []);
      })
      .catch(() => {});
  }, []);

  const handleMatch = async (e) => {
    e.preventDefault();
    if (!resumeId) {
      setError('Please upload a resume first.');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const res = await api.post('/matching/analyze', {
        resumeId: Number(resumeId),
        jobTitle,
        jobDescription
      });
      setResult(res.data);
      setHistory((prev) => [res.data, ...prev]);
    } catch (err) {
      setError(err.response?.data?.message || 'Job matching failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.35rem' }}>Job Description Matcher</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem', fontSize: '0.92rem' }}>
        Compare your resume against any job description using TF-IDF, Cosine Similarity, Semantic Similarity, Skill, Education, Experience, and Mandatory Qualification checks.
      </p>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <form onSubmit={handleMatch}>
            <div className="form-group">
              <label className="form-label">Select Resume</label>
              <select className="form-control" value={resumeId} onChange={(e) => setResumeId(e.target.value)} required>
                <option value="">-- Choose a resume --</option>
                {resumes.map((r) => (
                  <option key={r.id} value={r.id}>{r.fileName} (v{r.versionNumber})</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Target Job Title</label>
              <input
                type="text"
                className="form-control"
                value={jobTitle}
                onChange={(e) => setJobTitle(e.target.value)}
                placeholder="e.g., Java Spring Boot Developer / Resident Physician"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Paste Job Description</label>
              <textarea
                className="form-control"
                rows={8}
                required
                value={jobDescription}
                onChange={(e) => setJobDescription(e.target.value)}
                placeholder="Paste the complete job description including mandatory qualifications and preferred skills..."
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              <GitCompare size={16} />
              {loading ? 'Comparing...' : 'Run Explainable Match'}
            </button>
          </form>
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Match Breakdown</h3>
          {result ? (
            <div>
              <ScoreGauge label="Overall Match Percentage" score={result.overallMatchPercentage} subtitle={result.jobTitle} />

              <div className={`alert ${result.mandatoryQualificationsMet ? 'alert-success' : 'alert-error'}`} style={{ marginTop: '1rem', display: 'flex', gap: '0.6rem', alignItems: 'center' }}>
                {result.mandatoryQualificationsMet ? <CheckCircle2 size={18} /> : <AlertTriangle size={18} />}
                <span>
                  {result.mandatoryQualificationsMet
                    ? 'Mandatory qualifications check passed.'
                    : `Missing mandatory qualification(s): ${(result.missingMandatoryQualifications || []).join(', ')}`}
                </span>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.6rem', fontSize: '0.88rem', marginBottom: '1rem' }}>
                <div>TF-IDF Similarity: <strong>{result.tfidfSimilarity}%</strong></div>
                <div>Cosine Similarity: <strong>{result.cosineSimilarity}%</strong></div>
                <div>Semantic Similarity: <strong>{result.semanticSimilarity}%</strong></div>
                <div>Skill Match: <strong>{result.skillMatchScore}%</strong></div>
                <div>Education Match: <strong>{result.educationMatchScore}%</strong></div>
                <div>Experience Match: <strong>{result.experienceMatchScore}%</strong></div>
              </div>

              <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginBottom: '0.8rem' }}>{result.explanation}</p>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem' }}>
                {(result.matchingSkills || []).map((s, i) => <span key={i} className="badge badge-green">{s}</span>)}
                {(result.missingPreferredSkills || []).map((s, i) => <span key={i} className="badge badge-amber">Missing: {s}</span>)}
              </div>
            </div>
          ) : (
            <p style={{ color: 'var(--text-muted)' }}>Paste a job description and click "Run Explainable Match" to see detailed similarity and qualification checks.</p>
          )}
        </div>
      </div>

      {history.length > 0 && (
        <div className="card">
          <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Recent Job Matches</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {history.slice(0, 6).map((m) => (
              <div key={m.id} onClick={() => setResult(m)} style={{ padding: '0.85rem', border: '1px solid var(--border)', borderRadius: '8px', cursor: 'pointer', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <strong>{m.jobTitle}</strong> · <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>{m.resumeName}</span>
                </div>
                <span className={`badge ${m.mandatoryQualificationsMet ? 'badge-blue' : 'badge-red'}`}>
                  {m.overallMatchPercentage}%
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
