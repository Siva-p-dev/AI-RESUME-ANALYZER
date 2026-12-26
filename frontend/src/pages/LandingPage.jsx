import { Link } from 'react-router-dom';
import { FileSearch, Briefcase, GitCompare, GraduationCap, ShieldCheck, ArrowRight } from 'lucide-react';

export default function LandingPage() {
  const features = [
    {
      icon: FileSearch,
      title: 'Gemini AI Resume Analysis',
      desc: 'Extract skills, education, experience, certifications, and receive ATS-style compatibility estimates with actionable improvements.'
    },
    {
      icon: Briefcase,
      title: 'Universal Industry Matching',
      desc: 'Supports IT, Medical & Healthcare, Finance, Engineering, Sales, Education, Hospitality, and regulated professions.'
    },
    {
      icon: GitCompare,
      title: 'Explainable Job Matcher',
      desc: 'Compare your resume against any job description using TF-IDF, Cosine Similarity, Semantic Similarity, and mandatory qualification checks.'
    },
    {
      icon: GraduationCap,
      title: 'Personalized Learning Roadmap',
      desc: 'Identify skill gaps, get sequenced learning recommendations, and persist your learning progress in MySQL.'
    }
  ];

  return (
    <div style={{ minHeight: '100vh', background: 'var(--background)' }}>
      <header
        style={{
          background: 'var(--surface)',
          borderBottom: '1px solid var(--border)',
          padding: '1rem 2rem',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div className="sidebar-brand-icon">CL</div>
          <span style={{ fontWeight: 800, fontSize: '1.15rem', color: 'var(--secondary)' }}>CareerLens AI</span>
        </div>
        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <Link to="/login" className="btn btn-secondary">Sign In</Link>
          <Link to="/register" className="btn btn-primary">Get Started</Link>
        </div>
      </header>

      <section
        style={{
          background: 'linear-gradient(135deg, #1F2730 0%, #374759 100%)',
          color: '#FFFFFF',
          padding: '4.5rem 2rem',
          textAlign: 'center'
        }}
      >
        <div style={{ maxWidth: '820px', margin: '0 auto' }}>
          <span className="badge" style={{ background: 'rgba(255,255,255,0.12)', color: '#E2E8F0', marginBottom: '1rem' }}>
            Multi-Industry AI Career Intelligence
          </span>
          <h1 style={{ fontSize: 'clamp(2rem, 4vw, 3rem)', fontWeight: 800, lineHeight: 1.15, marginBottom: '1.25rem' }}>
            AI-Based Resume Analyzer &amp; Universal Job Matcher
          </h1>
          <p style={{ fontSize: '1.1rem', color: '#CBD5E1', marginBottom: '2rem' }}>
            Upload your PDF or DOCX resume, uncover ATS-style compatibility insights, discover matching careers across any profession, and build a tracked learning roadmap.
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem', flexWrap: 'wrap' }}>
            <Link to="/register" className="btn btn-primary" style={{ padding: '0.85rem 1.6rem', fontSize: '1rem' }}>
              Analyze Your Resume <ArrowRight size={18} />
            </Link>
            <Link to="/login" className="btn btn-secondary" style={{ padding: '0.85rem 1.6rem', fontSize: '1rem' }}>
              Candidate Login
            </Link>
          </div>
        </div>
      </section>

      <section style={{ maxWidth: '1160px', margin: '0 auto', padding: '3.5rem 1.5rem' }}>
        <div className="grid-2">
          {features.map((f) => {
            const Icon = f.icon;
            return (
              <div key={f.title} className="card" style={{ display: 'flex', gap: '1rem', alignItems: 'flex-start' }}>
                <div
                  style={{
                    width: '44px',
                    height: '44px',
                    borderRadius: '10px',
                    background: 'var(--primary-soft)',
                    color: 'var(--primary)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0
                  }}
                >
                  <Icon size={22} />
                </div>
                <div>
                  <h3 style={{ fontSize: '1.08rem', fontWeight: 700, marginBottom: '0.4rem' }}>{f.title}</h3>
                  <p style={{ fontSize: '0.93rem', color: 'var(--text-muted)' }}>{f.desc}</p>
                </div>
              </div>
            );
          })}
        </div>

        <div className="card" style={{ marginTop: '2rem', display: 'flex', alignItems: 'center', gap: '1rem', background: 'var(--primary-soft)', borderColor: 'var(--primary-border)' }}>
          <ShieldCheck size={24} color="var(--primary)" />
          <p style={{ fontSize: '0.92rem', color: 'var(--text-main)' }}>
            <strong>Transparent &amp; Explainable:</strong> ATS scores are clearly presented as automated estimates, and regulated professions (e.g., Medical, Accounting, Engineering, Law) verify mandatory qualifications separately from keyword similarity.
          </p>
        </div>
      </section>
    </div>
  );
}
