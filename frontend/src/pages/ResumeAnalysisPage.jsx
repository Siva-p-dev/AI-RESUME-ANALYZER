import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { AlertCircle, CheckCircle2, XCircle, Award, Briefcase, GraduationCap } from 'lucide-react';
import { analyticsService } from '../services/analyticsService';
import AtsScoreChart from '../components/charts/AtsScoreChart';
import SkillsRadarChart from '../components/charts/SkillsRadarChart';
import ResumeQualityBarChart from '../components/charts/ResumeQualityBarChart';
import JobMatchingBarChart from '../components/charts/JobMatchingBarChart';
import SkillGapDoughnutChart from '../components/charts/SkillGapDoughnutChart';

export default function ResumeAnalysisPage() {
  const { analysisId } = useParams();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const data = analysisId
          ? await analyticsService.getAnalysisById(analysisId)
          : await analyticsService.getLatestAnalysis();
        if (!data) {
          setError('No resume analysis found yet. Upload and analyze a resume first.');
        } else {
          setAnalysis(data);
        }
      } catch (err) {
        setError(err.response?.data?.message || 'Unable to load analysis report.');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [analysisId]);

  if (loading) return <div className="card">Loading analysis report...</div>;
  if (error) {
    return (
      <div className="card">
        <div className="alert alert-warning">{error}</div>
        <Link to="/upload-resume" className="btn btn-primary">Upload a Resume</Link>
      </div>
    );
  }
  if (!analysis) return null;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.25rem' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800 }}>Resume Analysis Report</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            {analysis.resumeName} · Detected Industry: <strong>{analysis.detectedIndustry}</strong>
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <Link to="/recommendations" className="btn btn-primary">Job Recommendations</Link>
          <Link to="/learning-roadmap" className="btn btn-secondary">Learning Roadmap</Link>
        </div>
      </div>

      <div className="alert alert-info" style={{ display: 'flex', alignItems: 'center', gap: '0.7rem' }}>
        <AlertCircle size={18} style={{ flexShrink: 0 }} />
        <span>{analysis.atsDisclaimer}</span>
      </div>

      <div className="grid-3" style={{ marginBottom: '1.5rem' }}>
        <AtsScoreChart score={analysis.atsScore} resumeName={analysis.resumeName} />
        <SkillsRadarChart analysis={analysis} />
        <ResumeQualityBarChart analysis={analysis} />
      </div>

      <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
        <JobMatchingBarChart recommendedJobs={analysis.recommendedJobs || []} />
        <SkillGapDoughnutChart
          existingCount={(analysis.skills || []).length}
          missingCount={(analysis.skillGaps || []).length}
        />
      </div>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <h3 style={{ fontSize: '1.08rem', fontWeight: 700, marginBottom: '0.75rem' }}>Candidate Profile &amp; Summary</h3>
        <p style={{ fontSize: '0.92rem', marginBottom: '0.5rem' }}>
          <strong>Name:</strong> {analysis.candidateName} &nbsp;|&nbsp; <strong>Contact:</strong> {analysis.contactInfo || 'Not specified'}
        </p>
        <p style={{ fontSize: '0.93rem', color: 'var(--text-muted)', marginBottom: '0.75rem' }}>{analysis.professionalSummary}</p>
        <div style={{ padding: '0.85rem', background: 'var(--background)', borderRadius: '8px', fontSize: '0.9rem' }}>
          <strong>Formatting Analysis:</strong> {analysis.formattingAnalysis}
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem', color: 'var(--success)' }}>
            <CheckCircle2 size={18} /> Strengths
          </h3>
          <ul style={{ paddingLeft: '1.2rem', fontSize: '0.92rem' }}>
            {(analysis.strengths || []).map((s, i) => <li key={i} style={{ marginBottom: '0.4rem' }}>{s}</li>)}
          </ul>
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem', color: 'var(--danger)' }}>
            <XCircle size={18} /> Weaknesses
          </h3>
          <ul style={{ paddingLeft: '1.2rem', fontSize: '0.92rem' }}>
            {(analysis.weaknesses || []).map((w, i) => <li key={i} style={{ marginBottom: '0.4rem' }}>{w}</li>)}
          </ul>
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem' }}>Extracted Skills</h3>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.45rem' }}>
            {(analysis.skills || []).map((sk) => (
              <span key={sk.id} className="badge badge-blue">{sk.skillName}</span>
            ))}
          </div>
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem' }}>Missing Keywords</h3>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.45rem' }}>
            {(analysis.missingKeywords || []).map((kw, i) => (
              <span key={i} className="badge badge-amber">{kw}</span>
            ))}
          </div>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <h3 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.75rem' }}>Improvement Suggestions</h3>
        <ul style={{ paddingLeft: '1.2rem', fontSize: '0.92rem' }}>
          {(analysis.suggestions || []).map((s, i) => <li key={i} style={{ marginBottom: '0.4rem' }}>{s}</li>)}
        </ul>
      </div>

      <div className="grid-3">
        <div className="card">
          <h3 style={{ fontSize: '1.02rem', fontWeight: 700, marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <GraduationCap size={18} color="var(--primary)" /> Education
          </h3>
          {(analysis.education || []).map((e) => (
            <div key={e.id} style={{ marginBottom: '0.75rem', fontSize: '0.88rem' }}>
              <div style={{ fontWeight: 700 }}>{e.degree}</div>
              <div style={{ color: 'var(--text-muted)' }}>{e.institution} {e.graduationYear ? `(${e.graduationYear})` : ''}</div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.02rem', fontWeight: 700, marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <Briefcase size={18} color="var(--primary)" /> Experience
          </h3>
          {(analysis.experience || []).map((ex) => (
            <div key={ex.id} style={{ marginBottom: '0.75rem', fontSize: '0.88rem' }}>
              <div style={{ fontWeight: 700 }}>{ex.jobTitle}</div>
              <div style={{ color: 'var(--text-muted)' }}>{ex.company} · {ex.duration}</div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 style={{ fontSize: '1.02rem', fontWeight: 700, marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <Award size={18} color="var(--primary)" /> Certifications &amp; Licenses
          </h3>
          {(analysis.certifications || []).length === 0 ? (
            <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>None listed</p>
          ) : (
            (analysis.certifications || []).map((c) => (
              <div key={c.id} style={{ marginBottom: '0.75rem', fontSize: '0.88rem' }}>
                <div style={{ fontWeight: 700 }}>{c.certificationName} {c.isLicense && <span className="badge badge-green">License</span>}</div>
                <div style={{ color: 'var(--text-muted)' }}>{c.issuingOrganization}</div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
