import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

export default function SkillGapPage() {
  const [gaps, setGaps] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/recommendations/skills')
      .then((res) => setGaps(res.data || []))
      .catch((err) => setError(err.response?.data?.message || 'No skill gap analysis available yet.'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="card">Loading skill gap analysis...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800 }}>Skill Gap Analysis</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            Prioritized gaps between your current resume and target industry roles.
          </p>
        </div>
        <Link to="/learning-roadmap" className="btn btn-primary">Open Learning Roadmap</Link>
      </div>

      {error && (
        <div className="card">
          <div className="alert alert-warning">{error}</div>
          <Link to="/upload-resume" className="btn btn-primary">Upload &amp; Analyze Resume</Link>
        </div>
      )}

      <div className="grid-2">
        {gaps.map((g) => (
          <div key={g.id} className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.6rem' }}>
              <h3 style={{ fontSize: '1.08rem', fontWeight: 700 }}>{g.skillName}</h3>
              <span className={`badge ${g.priority === 'HIGH' ? 'badge-red' : g.priority === 'MEDIUM' ? 'badge-amber' : 'badge-blue'}`}>
                {g.priority} PRIORITY
              </span>
            </div>
            <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '0.6rem' }}>
              Current: <strong>{g.currentLevel}</strong> → Required: <strong>{g.requiredLevel}</strong>
            </div>
            <p style={{ fontSize: '0.91rem' }}>{g.reason}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
