import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert, Briefcase } from 'lucide-react';
import api from '../services/api';

export default function JobRecommendationsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/recommendations/jobs')
      .then((res) => setJobs(res.data || []))
      .catch((err) => setError(err.response?.data?.message || 'No recommendations available yet.'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="card">Loading career recommendations...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800 }}>Universal Job Recommendations</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            Career paths tailored to your actual resume across any industry, with mandatory license &amp; qualification checks.
          </p>
        </div>
        <Link to="/skill-gaps" className="btn btn-secondary">View Skill Gap Analysis</Link>
      </div>

      {error && (
        <div className="card">
          <div className="alert alert-warning">{error}</div>
          <Link to="/upload-resume" className="btn btn-primary">Upload &amp; Analyze Resume</Link>
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
        {jobs.map((job) => (
          <div key={job.id} className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '0.75rem' }}>
              <div>
                <h3 style={{ fontSize: '1.18rem', fontWeight: 700, display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <Briefcase size={18} color="var(--primary)" /> {job.jobTitle}
                </h3>
                <span className="badge badge-blue" style={{ marginTop: '0.35rem' }}>{job.industry}</span>
              </div>
              {job.regulatedProfession && (
                <span className="badge badge-amber" style={{ display: 'inline-flex', gap: '0.35rem' }}>
                  <ShieldAlert size={14} /> Regulated Profession: {job.licenseStatus}
                </span>
              )}
            </div>

            <p style={{ fontSize: '0.93rem', color: 'var(--text-main)', marginBottom: '1rem' }}>
              <strong>Why it suits you:</strong> {job.matchReason}
            </p>

            <div className="grid-2" style={{ gap: '1rem' }}>
              <div>
                <div style={{ fontSize: '0.84rem', fontWeight: 700, marginBottom: '0.4rem' }}>Matching Skills</div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem' }}>
                  {(job.matchingSkills || []).map((s, i) => <span key={i} className="badge badge-green">{s}</span>)}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '0.84rem', fontWeight: 700, marginBottom: '0.4rem' }}>Missing Skills</div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem' }}>
                  {(job.missingSkills || []).map((s, i) => <span key={i} className="badge badge-red">{s}</span>)}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '0.84rem', fontWeight: 700, marginBottom: '0.4rem' }}>Required Qualifications</div>
                <ul style={{ paddingLeft: '1.1rem', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                  {(job.requiredQualifications || []).map((q, i) => <li key={i}>{q}</li>)}
                </ul>
              </div>

              <div>
                <div style={{ fontSize: '0.84rem', fontWeight: 700, marginBottom: '0.4rem' }}>Suggested Skills to Learn</div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem' }}>
                  {(job.suggestedSkills || []).map((s, i) => <span key={i} className="badge badge-blue">{s}</span>)}
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
