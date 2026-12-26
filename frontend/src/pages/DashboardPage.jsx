import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FileText, TrendingUp, Briefcase, GraduationCap, Upload, GitCompare } from 'lucide-react';
import api from '../services/api';
import { analyticsService } from '../services/analyticsService';
import { useAuth } from '../context/AuthContext';
import AtsScoreChart from '../components/charts/AtsScoreChart';
import AtsHistoryLineChart from '../components/charts/AtsHistoryLineChart';
import JobMatchingBarChart from '../components/charts/JobMatchingBarChart';
import SkillGapDoughnutChart from '../components/charts/SkillGapDoughnutChart';

export default function DashboardPage() {
  const { user } = useAuth();
  const [resumes, setResumes] = useState([]);
  const [history, setHistory] = useState([]);
  const [latestAnalysis, setLatestAnalysis] = useState(null);
  const [roadmap, setRoadmap] = useState([]);
  const [matches, setMatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      api.get('/resumes').catch(() => ({ data: [] })),
      analyticsService.getAnalysisHistory().catch(() => []),
      api.get('/learning/roadmap').catch(() => ({ data: [] })),
      analyticsService.getMatchingHistory().catch(() => [])
    ])
      .then(async ([r, h, l, m]) => {
        setResumes(r.data || []);
        setHistory(h || []);
        setRoadmap(l.data || []);
        setMatches(m || []);
        if (h && h.length > 0) {
          const detail = await analyticsService.getAnalysisById(h[0].id).catch(() => null);
          setLatestAnalysis(detail);
        }
      })
      .catch(() => setError('Failed to load dashboard analytics.'))
      .finally(() => setLoading(false));
  }, []);

  const latest = history[0];
  const completedSkills = roadmap.filter((i) => i.status === 'COMPLETED').length;

  return (
    <div>
      <div style={{ marginBottom: '1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800 }}>Welcome back, {user?.fullName}</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            Track your resume quality, ATS-style estimates, career matches, and skill roadmap.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <Link to="/upload-resume" className="btn btn-primary">
            <Upload size={16} /> Upload Resume
          </Link>
          <Link to="/job-matcher" className="btn btn-secondary">
            <GitCompare size={16} /> Match a Job
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-4" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 600 }}>
            <span>Uploaded Resumes</span>
            <FileText size={18} color="var(--primary)" />
          </div>
          <div style={{ fontSize: '1.9rem', fontWeight: 800, marginTop: '0.5rem' }}>{resumes.length}</div>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 600 }}>
            <span>Latest ATS Estimate</span>
            <TrendingUp size={18} color="var(--success)" />
          </div>
          <div style={{ fontSize: '1.9rem', fontWeight: 800, marginTop: '0.5rem' }}>
            {latest ? `${latest.atsScore}%` : '—'}
          </div>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 600 }}>
            <span>Job Match Runs</span>
            <Briefcase size={18} color="var(--primary)" />
          </div>
          <div style={{ fontSize: '1.9rem', fontWeight: 800, marginTop: '0.5rem' }}>{matches.length}</div>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 600 }}>
            <span>Roadmap Progress</span>
            <GraduationCap size={18} color="var(--warning)" />
          </div>
          <div style={{ fontSize: '1.9rem', fontWeight: 800, marginTop: '0.5rem' }}>
            {completedSkills}/{roadmap.length}
          </div>
        </div>
      </div>

      {loading ? (
        <div className="card">Loading your analytics workspace...</div>
      ) : latest ? (
        <>
          <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
            <AtsScoreChart score={latest.atsScore} resumeName={latest.resumeName} />
            <AtsHistoryLineChart history={history} />
          </div>

          <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
            <JobMatchingBarChart recommendedJobs={latestAnalysis?.recommendedJobs || []} />
            <SkillGapDoughnutChart
              existingCount={latestAnalysis?.skills?.length || 0}
              missingCount={latestAnalysis?.skillGaps?.length || 0}
            />
          </div>

          <div className="card">
            <h3 style={{ fontSize: '1.08rem', fontWeight: 700, marginBottom: '0.75rem' }}>Quick Actions</h3>
            <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
              <Link to={`/analysis/${latest.id}`} className="btn btn-primary">View Full Report</Link>
              <Link to="/recommendations" className="btn btn-secondary">Explore Careers</Link>
              <Link to="/skill-gaps" className="btn btn-secondary">Skill Gaps</Link>
            </div>
          </div>
        </>
      ) : (
        <div className="card" style={{ textAlign: 'center', padding: '2.5rem' }}>
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>No Resume Analyzed Yet</h3>
          <p style={{ color: 'var(--text-muted)', marginBottom: '1.25rem' }}>
            Upload your PDF or DOCX resume to unlock AI analysis, career recommendations, and visual analytics.
          </p>
          <Link to="/upload-resume" className="btn btn-primary">Upload Your First Resume</Link>
        </div>
      )}
    </div>
  );
}
