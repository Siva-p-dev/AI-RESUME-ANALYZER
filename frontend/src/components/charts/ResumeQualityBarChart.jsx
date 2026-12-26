import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend
} from 'recharts';
import { BarChart3 } from 'lucide-react';
import ChartCard from './ChartCard';

export default function ResumeQualityBarChart({ analysis }) {
  const hasData = Boolean(analysis);

  const quality = analysis?.qualityScore ?? 0;
  const ats = analysis?.atsScore ?? 0;
  const missingKwCount = (analysis?.missingKeywords || []).length;
  const expCount = (analysis?.experience || []).length;
  const eduCount = (analysis?.education || []).length;
  const skillsCount = (analysis?.skills || []).length;
  const hasSummary = Boolean(analysis?.professionalSummary && analysis.professionalSummary.trim().length > 20);
  const hasFormatting = Boolean(analysis?.formattingAnalysis && analysis.formattingAnalysis.trim().length > 10);

  const formatting = hasFormatting ? Math.min(100, Math.round(quality * 0.95)) : 0;
  const readability = Math.min(100, Math.round((quality + ats) / 2));
  const keywordRelevance = Math.max(15, Math.min(100, Math.round(ats - missingKwCount * 3)));
  const experiencePresentation = expCount > 0 ? Math.min(100, Math.round(55 + Math.min(expCount, 3) * 15)) : 20;
  const completeness = Math.min(
    100,
    (hasSummary ? 25 : 0) +
      (skillsCount > 0 ? 25 : 0) +
      (eduCount > 0 ? 25 : 0) +
      (expCount > 0 ? 25 : 0)
  );

  const data = [
    { metric: 'Formatting', score: formatting },
    { metric: 'Readability', score: readability },
    { metric: 'Keywords', score: keywordRelevance },
    { metric: 'Experience', score: experiencePresentation },
    { metric: 'Completeness', score: completeness }
  ];

  return (
    <ChartCard
      title="Resume Quality Breakdown"
      subtitle="Derived from formatting, keyword density, experience & section completeness"
      icon={BarChart3}
      isEmpty={!hasData}
      emptyMessage="Analyze a resume to inspect section-by-section quality metrics."
    >
      <div style={{ width: '100%', height: 270 }}>
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={data} margin={{ top: 10, right: 12, left: -12, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E8EC" vertical={false} />
            <XAxis dataKey="metric" tick={{ fill: '#616E7C', fontSize: 11 }} />
            <YAxis domain={[0, 100]} tick={{ fill: '#616E7C', fontSize: 11 }} />
            <Tooltip
              formatter={(value) => [`${value}%`, 'Score']}
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
            <Legend wrapperStyle={{ fontSize: '0.82rem' }} />
            <Bar dataKey="score" name="Quality Score (%)" fill="#4F637A" radius={[6, 6, 0, 0]} barSize={32} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </ChartCard>
  );
}
