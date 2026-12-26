import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

const STATUS_OPTIONS = [
  { value: 'NOT_STARTED', label: 'Not Started' },
  { value: 'LEARNING', label: 'Learning' },
  { value: 'COMPLETED', label: 'Completed' }
];

export default function LearningRoadmapPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/learning/roadmap')
      .then((res) => setItems(res.data || []))
      .catch(() => setError('Unable to load learning roadmap.'))
      .finally(() => setLoading(false));
  }, []);

  const handleStatusChange = async (skillId, newStatus) => {
    try {
      const res = await api.put(`/learning/progress/${skillId}`, { status: newStatus });
      setItems((prev) => prev.map((it) => (it.id === skillId ? res.data : it)));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update progress.');
    }
  };

  const completed = items.filter((i) => i.status === 'COMPLETED').length;
  const pct = items.length ? Math.round((completed / items.length) * 100) : 0;

  if (loading) return <div className="card">Loading learning roadmap...</div>;

  return (
    <div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.35rem' }}>Personalized Learning Roadmap</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem', fontSize: '0.92rem' }}>
        Sequenced skills to learn based on your resume analysis. Progress is saved in MySQL.
      </p>

      {error && <div className="alert alert-error">{error}</div>}

      {items.length === 0 ? (
        <div className="card">
          <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
            No roadmap generated yet. Analyze a resume first to generate your personalized sequence.
          </p>
          <Link to="/upload-resume" className="btn btn-primary">Upload &amp; Analyze Resume</Link>
        </div>
      ) : (
        <>
          <div className="card" style={{ marginBottom: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem', fontWeight: 600 }}>
              <span>Overall Roadmap Completion</span>
              <span>{completed} of {items.length} completed ({pct}%)</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${pct}%`, background: 'var(--primary)' }} />
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            {items.map((item) => (
              <div key={item.id} className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ flex: 1, minWidth: '240px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.35rem' }}>
                    <span className="badge badge-blue">Step {item.learningSequence}</span>
                    <strong style={{ fontSize: '1.05rem' }}>{item.skillName}</strong>
                    <span className={`badge ${item.priority === 'HIGH' ? 'badge-red' : item.priority === 'MEDIUM' ? 'badge-amber' : 'badge-green'}`}>
                      {item.priority}
                    </span>
                  </div>
                  <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginBottom: '0.35rem' }}>{item.reason}</p>
                  {item.resourceSuggestion && (
                    <div style={{ fontSize: '0.82rem', color: 'var(--primary)' }}>
                      Suggested focus: {item.resourceSuggestion} ({item.estimatedHours} hrs est.)
                    </div>
                  )}
                </div>

                <div>
                  <select
                    className="form-control"
                    value={item.status}
                    onChange={(e) => handleStatusChange(item.id, e.target.value)}
                    style={{ minWidth: '160px' }}
                  >
                    {STATUS_OPTIONS.map((opt) => (
                      <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                  </select>
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
