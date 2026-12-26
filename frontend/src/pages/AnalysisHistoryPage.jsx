import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, Trash2, ArrowUpRight, ArrowDownRight } from 'lucide-react';
import api from '../services/api';
import { analyticsService } from '../services/analyticsService';
import AtsHistoryLineChart from '../components/charts/AtsHistoryLineChart';

export default function AnalysisHistoryPage() {
  const [history, setHistory] = useState([]);
  const [matches, setMatches] = useState([]);
  const [compareIds, setCompareIds] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadAll = async () => {
    setLoading(true);
    try {
      const [h, m] = await Promise.all([
        analyticsService.getAnalysisHistory(),
        analyticsService.getMatchingHistory()
      ]);
      setHistory(h || []);
      setMatches(m || []);
    } catch {
      setError('Failed to load analysis history.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleDelete = async (id) => {
    try {
      await api.delete(`/analysis/${id}`);
      setHistory((prev) => prev.filter((item) => item.id !== id));
      setCompareIds((prev) => prev.filter((cid) => cid !== id));
    } catch {
      setError('Could not delete report.');
    }
  };

  const toggleCompare = (id) => {
    setCompareIds((prev) => {
      if (prev.includes(id)) return prev.filter((x) => x !== id);
      if (prev.length >= 2) return [prev[1], id];
      return [...prev, id];
    });
  };

  const comparedReports = compareIds
    .map((id) => history.find((h) => h.id === id))
    .filter(Boolean);

  if (loading) return <div className="card">Loading analysis history...</div>;

  return (
    <div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.35rem' }}>Analysis &amp; Matching History</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem', fontSize: '0.92rem' }}>
        All reports are persisted in MySQL. Select any two analyses to compare score progression.
      </p>

      {error && <div className="alert alert-error">{error}</div>}

      <div style={{ marginBottom: '1.5rem' }}>
        <AtsHistoryLineChart history={history} />
      </div>

      {comparedReports.length === 2 && (
        <div className="card" style={{ marginBottom: '1.5rem', background: 'var(--primary-soft)', borderColor: 'var(--primary-border)' }}>
          <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem' }}>Score Comparison</h3>
          <div className="grid-2">
            <div>
              <strong>{comparedReports[0].resumeName}</strong> ({new Date(comparedReports[0].analyzedAt).toLocaleDateString()})
              <div>ATS: <strong>{comparedReports[0].atsScore}%</strong> · Quality: <strong>{comparedReports[0].qualityScore}%</strong></div>
            </div>
            <div>
              <strong>{comparedReports[1].resumeName}</strong> ({new Date(comparedReports[1].analyzedAt).toLocaleDateString()})
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                ATS: <strong>{comparedReports[1].atsScore}%</strong>
                {comparedReports[1].atsScore - comparedReports[0].atsScore >= 0 ? (
                  <span className="badge badge-green"><ArrowUpRight size={13} /> +{comparedReports[1].atsScore - comparedReports[0].atsScore}%</span>
                ) : (
                  <span className="badge badge-red"><ArrowDownRight size={13} /> {comparedReports[1].atsScore - comparedReports[0].atsScore}%</span>
                )}
                · Quality: <strong>{comparedReports[1].qualityScore}%</strong>
              </div>
            </div>
          </div>
        </div>
      )}

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Saved Resume Analyses</h3>
        {history.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>No saved analyses yet.</p>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
            {history.map((item) => (
              <div key={item.id} style={{ border: '1px solid var(--border)', borderRadius: '10px', padding: '1rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
                    <strong>{item.resumeName}</strong>
                    <span className="badge badge-blue">ATS: {item.atsScore}%</span>
                    <span className="badge badge-green">Quality: {item.qualityScore}%</span>
                    <span className="badge badge-amber">{item.detectedIndustry}</span>
                  </div>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: '0.35rem' }}>
                    Analyzed: {new Date(item.analyzedAt).toLocaleString()} · Jobs: {(item.recommendedJobTitles || []).slice(0, 3).join(', ') || 'None'}
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <button
                    type="button"
                    className={`btn ${compareIds.includes(item.id) ? 'btn-primary' : 'btn-secondary'}`}
                    onClick={() => toggleCompare(item.id)}
                  >
                    {compareIds.includes(item.id) ? 'Selected' : 'Compare'}
                  </button>
                  <Link to={`/analysis/${item.id}`} className="btn btn-secondary">
                    <Eye size={15} /> View
                  </Link>
                  <button type="button" className="btn btn-danger" onClick={() => handleDelete(item.id)}>
                    <Trash2 size={15} /> Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="card">
        <h3 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '1rem' }}>Job Description Match History</h3>
        {matches.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>No job matching reports yet.</p>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {matches.map((m) => (
              <div key={m.id} style={{ border: '1px solid var(--border)', borderRadius: '10px', padding: '0.9rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
                <div>
                  <strong>{m.jobTitle}</strong> · <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>{m.resumeName}</span>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    {new Date(m.matchedAt).toLocaleString()} · TF-IDF {m.tfidfSimilarity}% · Cosine {m.cosineSimilarity}% · Semantic {m.semanticSimilarity}%
                  </div>
                </div>
                <span className={`badge ${m.mandatoryQualificationsMet ? 'badge-blue' : 'badge-red'}`}>
                  Match: {m.overallMatchPercentage}%
                </span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
