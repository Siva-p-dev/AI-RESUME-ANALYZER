import {
  ResponsiveContainer,
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  Radar,
  Tooltip,
  Legend
} from 'recharts';
import { Radar as RadarIcon } from 'lucide-react';
import ChartCard from './ChartCard';

const PROFICIENCY_POINTS = {
  advanced: 92,
  expert: 95,
  proficient: 85,
  intermediate: 70,
  basic: 45,
  beginner: 40
};

function scoreFromSkills(skills, matcher) {
  const matched = skills.filter(matcher);
  if (!matched.length) return 0;
  const avg = matched.reduce((sum, s) => {
    const key = (s.proficiencyLevel || 'intermediate').toLowerCase();
    return sum + (PROFICIENCY_POINTS[key] || 65);
  }, 0) / matched.length;
  const coverageBonus = Math.min(10, matched.length * 2);
  return Math.min(100, Math.round(avg * 0.9 + coverageBonus));
}

export default function SkillsRadarChart({ analysis }) {
  const skills = analysis?.skills || [];
  const experience = analysis?.experience || [];
  const projects = analysis?.projects || [];
  const certifications = analysis?.certifications || [];
  const hasData = Boolean(analysis && (skills.length > 0 || experience.length > 0));

  const technical = scoreFromSkills(skills, (s) =>
    ['technical', 'core', 'tools', 'software'].includes((s.category || '').toLowerCase())
  );

  const communication = scoreFromSkills(skills, (s) => {
    const cat = (s.category || '').toLowerCase();
    const name = (s.skillName || '').toLowerCase();
    return cat.includes('soft') || name.includes('communicat') || name.includes('present') || name.includes('negotiat') || name.includes('stakeholder');
  });

  const problemSolving = Math.min(
    100,
    Math.round(
      (scoreFromSkills(skills, (s) => {
        const name = (s.skillName || '').toLowerCase();
        return name.includes('analys') || name.includes('problem') || name.includes('debug') || name.includes('design') || name.includes('diagnos');
      }) * 0.6) +
      Math.min(40, projects.length * 14)
    )
  );

  const leadership = Math.min(
    100,
    Math.round(
      (scoreFromSkills(skills, (s) => {
        const name = (s.skillName || '').toLowerCase();
        return name.includes('lead') || name.includes('manage') || name.includes('mentor') || name.includes('supervis');
      }) * 0.6) +
      Math.min(40, experience.length * 14)
    )
  );

  const domainKnowledge = Math.min(
    100,
    Math.round(
      (scoreFromSkills(skills, (s) =>
        ['domain', 'clinical', 'business', 'finance', 'engineering'].some((k) =>
          (s.category || '').toLowerCase().includes(k)
        )
      ) * 0.7) +
      Math.min(30, certifications.length * 15)
    )
  );

  const data = [
    { dimension: 'Technical Skills', score: technical },
    { dimension: 'Communication', score: communication },
    { dimension: 'Problem-Solving', score: problemSolving },
    { dimension: 'Leadership', score: leadership },
    { dimension: 'Domain Knowledge', score: domainKnowledge }
  ];

  return (
    <ChartCard
      title="Skills Analysis"
      subtitle="Computed from extracted skills, projects, experience & certifications"
      icon={RadarIcon}
      isEmpty={!hasData}
      emptyMessage="Analyze a resume to view your multi-dimensional skills profile."
    >
      <div style={{ width: '100%', height: 270 }}>
        <ResponsiveContainer width="100%" height="100%">
          <RadarChart cx="50%" cy="50%" outerRadius="72%" data={data}>
            <PolarGrid stroke="#E5E8EC" />
            <PolarAngleAxis dataKey="dimension" tick={{ fill: '#1F2933', fontSize: 11, fontWeight: 600 }} />
            <PolarRadiusAxis angle={90} domain={[0, 100]} tick={{ fill: '#616E7C', fontSize: 10 }} />
            <Radar
              name="Profile Strength"
              dataKey="score"
              stroke="#4F637A"
              fill="#4F637A"
              fillOpacity={0.28}
              strokeWidth={2}
            />
            <Tooltip
              formatter={(value) => [`${value}%`, 'Strength']}
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
            <Legend wrapperStyle={{ fontSize: '0.82rem' }} />
          </RadarChart>
        </ResponsiveContainer>
      </div>
    </ChartCard>
  );
}
